package com.mmdviewer.app.rendering

import com.mmdviewer.app.data.model.*
import com.mmdviewer.app.util.MathUtils
import javax.inject.Inject

/**
 * 动画引擎
 * 负责管理和更新 VMD 动作的播放
 */
class AnimationEngine @Inject constructor() {

    // 动画状态
    private var currentMotion: VmdMotion? = null
    private var currentModel: MmdModel? = null
    private var isPlaying = false
    private var isPaused = false
    private var isLooping = true
    
    // 时间管理
    private var currentTime = 0f // 当前时间（秒）
    private var startTime = 0L // 开始时间戳（毫秒）
    private var pauseTime = 0L // 暂停时间戳（毫秒）
    
    // 帧率
    private val frameRate = 30f // VMD 使用 30 FPS
    
    // 骨骼变换缓存
    private val boneTransforms = mutableMapOf<String, Transform>()
    
    /**
     * 开始播放动画
     * 
     * @param motion VMD 动作数据
     * @param model MMD 模型（用于骨骼匹配）
     */
    fun startAnimation(motion: VmdMotion, model: MmdModel) {
        currentMotion = motion
        currentModel = model
        currentTime = 0f
        startTime = System.currentTimeMillis()
        isPlaying = true
        isPaused = false
        
        // 初始化骨骼变换为初始姿态
        boneTransforms.clear()
        for (bone in model.bones) {
            boneTransforms[bone.name] = Transform(
                position = Vector3.ZERO,
                rotation = Quaternion.IDENTITY
            )
        }
    }

    /**
     * 暂停动画
     */
    fun pauseAnimation() {
        if (isPlaying && !isPaused) {
            isPaused = true
            pauseTime = System.currentTimeMillis()
        }
    }

    /**
     * 恢复动画
     */
    fun resumeAnimation() {
        if (isPlaying && isPaused) {
            val pauseDuration = System.currentTimeMillis() - pauseTime
            startTime += pauseDuration
            isPaused = false
        }
    }

    /**
     * 停止动画
     */
    fun stopAnimation() {
        isPlaying = false
        isPaused = false
        currentTime = 0f
        boneTransforms.clear()
    }

    /**
     * 更新动画
     * 计算当前帧的骨骼变换
     * 
     * @param deltaTime 距离上一帧的时间（秒）
     * @return 骨骼变换矩阵数组（用于着色器）
     */
    fun updateAnimation(deltaTime: Float): FloatArray {
        val motion = currentMotion
        val model = currentModel
        
        if (!isPlaying || isPaused || motion == null || model == null) {
            return generateBoneMatrices(model)
        }
        
        // 更新当前时间
        val elapsedTime = (System.currentTimeMillis() - startTime) / 1000f
        currentTime = elapsedTime
        
        // 检查是否播放完成
        if (currentTime >= motion.duration) {
            if (isLooping) {
                // 循环播放
                currentTime = 0f
                startTime = System.currentTimeMillis()
            } else {
                // 停止在最后一帧
                currentTime = motion.duration
                isPlaying = false
            }
        }
        
        // 更新所有骨骼的变换
        for (bone in model.bones) {
            val keyframes = motion.boneKeyframes[bone.name]
            if (keyframes != null && keyframes.isNotEmpty()) {
                val transform = interpolateBoneTransform(keyframes, currentTime)
                boneTransforms[bone.name] = transform
            }
        }
        
        // 生成骨骼矩阵
        return generateBoneMatrices(model)
    }

    /**
     * 插值计算骨骼变换
     * 根据当前时间在关键帧之间插值
     */
    private fun interpolateBoneTransform(
        keyframes: List<BoneKeyframe>,
        time: Float
    ): Transform {
        // 如果只有一个关键帧，直接返回
        if (keyframes.size == 1) {
            return Transform(
                position = keyframes[0].position,
                rotation = keyframes[0].rotation
            )
        }
        
        // 查找当前时间所在的关键帧区间
        var keyframe1: BoneKeyframe? = null
        var keyframe2: BoneKeyframe? = null
        
        for (i in 0 until keyframes.size - 1) {
            if (time >= keyframes[i].time && time <= keyframes[i + 1].time) {
                keyframe1 = keyframes[i]
                keyframe2 = keyframes[i + 1]
                break
            }
        }
        
        // 如果时间在第一个关键帧之前
        if (keyframe1 == null) {
            return Transform(
                position = keyframes[0].position,
                rotation = keyframes[0].rotation
            )
        }
        
        // 如果时间在最后一个关键帧之后
        if (keyframe2 == null) {
            return Transform(
                position = keyframes.last().position,
                rotation = keyframes.last().rotation
            )
        }
        
        // 计算插值参数 t (0.0 到 1.0)
        val t = (time - keyframe1.time) / (keyframe2.time - keyframe1.time)
        
        // 使用贝塞尔曲线插值
        val bezierT = MathUtils.evaluateBezier(
            t,
            keyframe1.interpolation.x1,
            keyframe1.interpolation.y1,
            keyframe1.interpolation.x2,
            keyframe1.interpolation.y2
        )
        
        // 插值位置（线性）
        val position = MathUtils.lerp(keyframe1.position, keyframe2.position, bezierT)
        
        // 插值旋转（球面线性插值）
        val rotation = MathUtils.slerp(keyframe1.rotation, keyframe2.rotation, bezierT)
        
        return Transform(position, rotation)
    }

    /**
     * 生成骨骼变换矩阵数组
     * 将骨骼变换转换为矩阵形式,用于着色器
     */
    private fun generateBoneMatrices(model: MmdModel?): FloatArray {
        val matrices = FloatArray(256 * 16) // 最多 256 个骨骼,每个 16 个浮点数
        
        if (model == null) {
            // 返回单位矩阵
            for (i in 0 until 256) {
                val offset = i * 16
                matrices[offset] = 1f      // m00
                matrices[offset + 5] = 1f  // m11
                matrices[offset + 10] = 1f // m22
                matrices[offset + 15] = 1f // m33
            }
            return matrices
        }
        
        // 为每个骨骼生成变换矩阵
        for ((index, bone) in model.bones.withIndex()) {
            if (index >= 256) break // 超过最大骨骼数
            
            val transform = boneTransforms[bone.name] ?: Transform(
                position = Vector3.ZERO,
                rotation = Quaternion.IDENTITY
            )
            
            // 构建变换矩阵
            val matrix = buildTransformMatrix(bone, transform)
            
            // 将矩阵数据复制到数组
            val offset = index * 16
            matrix.toArray(matrices, offset)
        }
        
        return matrices
    }

    /**
     * 构建变换矩阵
     * 从骨骼和变换数据构建 4x4 变换矩阵
     */
    private fun buildTransformMatrix(bone: Bone, transform: Transform): Matrix4 {
        // 平移到骨骼位置
        val translationMatrix = Matrix4.translation(bone.position)
        
        // 应用动画旋转
        val rotationMatrix = transform.rotation.toMatrix4()
        
        // 应用动画平移
        val animTranslationMatrix = Matrix4.translation(transform.position)
        
        // 组合变换：T * R * T_anim
        return translationMatrix * rotationMatrix * animTranslationMatrix
    }

    /**
     * 设置循环播放
     */
    fun setLooping(looping: Boolean) {
        isLooping = looping
    }

    /**
     * 获取当前播放状态
     */
    fun isPlaying(): Boolean = isPlaying && !isPaused

    /**
     * 获取当前时间
     */
    fun getCurrentTime(): Float = currentTime

    /**
     * 获取动画时长
     */
    fun getDuration(): Float = currentMotion?.duration ?: 0f

    /**
     * 变换数据结构
     * 包含位置和旋转
     */
    private data class Transform(
        val position: Vector3,
        val rotation: Quaternion
    )
}

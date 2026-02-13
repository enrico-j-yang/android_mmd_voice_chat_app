package com.mmdviewer.app.domain.usecase

import com.mmdviewer.app.data.model.MmdModel
import com.mmdviewer.app.data.model.VmdMotion
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.data.repository.VmdRepository
import com.mmdviewer.app.util.Logger
import com.mmdviewer.app.util.MmdError
import javax.inject.Inject

/**
 * 加载动作用例
 * 处理从 ZipContent 加载指定 VMD 动作的流程
 */
class LoadMotionUseCase @Inject constructor(
    private val vmdRepository: VmdRepository
) {
    /**
     * 执行加载动作操作
     * 
     * @param zipContent ZIP 文件内容
     * @param vmdFilePath VMD 文件路径
     * @param model 当前模型（可选，用于兼容性检查）
     * @return 加载的动作，如果失败返回 Result.failure
     */
    suspend operator fun invoke(
        zipContent: ZipContent,
        vmdFilePath: String,
        model: MmdModel? = null
    ): Result<VmdMotion> {
        return try {
            Logger.d(TAG, "开始加载动作：$vmdFilePath")
            
            // 1. 验证文件存在
            if (!zipContent.containsFile(vmdFilePath)) {
                Logger.e(TAG, "动作文件不存在：$vmdFilePath")
                return Result.failure(
                    MmdError.FileNotFound("动作文件不存在：$vmdFilePath")
                )
            }
            
            // 2. 获取动作数据
            val motionData = zipContent.getFile(vmdFilePath)
            if (motionData == null) {
                Logger.e(TAG, "无法读取动作文件：$vmdFilePath")
                return Result.failure(
                    MmdError.ParseError("无法读取动作文件：$vmdFilePath")
                )
            }
            
            Logger.d(TAG, "动作文件大小：${motionData.size / 1024}KB")
            
            // 3. 解析动作
            val motionResult = vmdRepository.parseMotion(motionData)
            if (motionResult.isFailure) {
                val error = motionResult.exceptionOrNull() ?: Exception("解析动作失败")
                Logger.e(TAG, "解析动作失败", error)
                return Result.failure(
                    MmdError.ParseError("解析动作失败：${error.message}")
                )
            }
            
            val motion = motionResult.getOrThrow()
            Logger.d(TAG, "动作解析成功：骨骼关键帧 ${motion.boneKeyframes.size}，时长 ${motion.duration}s")
            
            // 4. 验证动作与模型的兼容性（如果提供了模型）
            if (model != null) {
                val compatibility = checkCompatibility(motion, model)
                if (!compatibility.isCompatible) {
                    Logger.w(TAG, "动作与模型兼容性警告：${compatibility.message}")
                    // 兼容性问题只记录警告，不阻止加载
                }
            }
            
            Logger.d(TAG, "动作加载完成")
            Result.success(motion)
            
        } catch (e: MmdError) {
            Logger.e(TAG, "加载动作失败", e)
            Result.failure(e)
        } catch (e: Exception) {
            Logger.e(TAG, "加载动作时发生未知错误", e)
            Result.failure(
                MmdError.ParseError("加载动作时发生错误：${e.message}")
            )
        }
    }
    
    /**
     * 检查动作与模型的兼容性
     */
    private fun checkCompatibility(motion: VmdMotion, model: MmdModel): CompatibilityResult {
        val modelBoneNames = model.bones.map { it.name }.toSet()
        val motionBoneNames = motion.boneKeyframes.keys
        
        // 调试：打印前5个模型骨骼名称
        Logger.d(TAG, "模型骨骼示例（前5个）：${model.bones.take(5).map { it.name }}")
        
        // 调试：打印前5个动作骨骼名称
        Logger.d(TAG, "动作骨骼示例（前5个）：${motionBoneNames.take(5)}")
        
        // 计算匹配的骨骼数量
        val matchingBones = motionBoneNames.count { it in modelBoneNames }
        val totalMotionBones = motionBoneNames.size
        
        Logger.d(TAG, "骨骼匹配情况：$matchingBones/$totalMotionBones")
        
        return when {
            matchingBones == 0 -> {
                CompatibilityResult(
                    isCompatible = false,
                    message = "动作中的骨骼名称与模型完全不匹配"
                )
            }
            matchingBones < totalMotionBones * 0.5f -> {
                CompatibilityResult(
                    isCompatible = false,
                    message = "只有 $matchingBones/$totalMotionBones 个骨骼匹配"
                )
            }
            matchingBones < totalMotionBones -> {
                CompatibilityResult(
                    isCompatible = true,
                    message = "$matchingBones/$totalMotionBones 个骨骼匹配，部分动作可能无法显示"
                )
            }
            else -> {
                CompatibilityResult(
                    isCompatible = true,
                    message = "所有骨骼完全匹配"
                )
            }
        }
    }
    
    /**
     * 兼容性检查结果
     */
    private data class CompatibilityResult(
        val isCompatible: Boolean,
        val message: String
    )
    
    companion object {
        private const val TAG = "LoadMotionUseCase"
    }
}

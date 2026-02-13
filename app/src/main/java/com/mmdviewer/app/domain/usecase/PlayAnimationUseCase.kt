package com.mmdviewer.app.domain.usecase

import com.mmdviewer.app.data.model.MmdModel
import com.mmdviewer.app.data.model.VmdMotion
import com.mmdviewer.app.rendering.AnimationEngine
import javax.inject.Inject

/**
 * 播放动画用例
 * 处理动画播放控制逻辑
 */
class PlayAnimationUseCase @Inject constructor(
    private val animationEngine: AnimationEngine
) {
    /**
     * 开始播放动画
     * 
     * @param model MMD 模型
     * @param motion VMD 动作
     */
    fun play(model: MmdModel, motion: VmdMotion) {
        animationEngine.startAnimation(motion, model)
    }

    /**
     * 暂停动画
     */
    fun pause() {
        animationEngine.pauseAnimation()
    }

    /**
     * 恢复动画
     */
    fun resume() {
        animationEngine.resumeAnimation()
    }

    /**
     * 停止动画
     */
    fun stop() {
        animationEngine.stopAnimation()
    }

    /**
     * 设置循环播放
     * 
     * @param looping 是否循环播放
     */
    fun setLooping(looping: Boolean) {
        animationEngine.setLooping(looping)
    }

    /**
     * 获取播放状态
     * 
     * @return 是否正在播放
     */
    fun isPlaying(): Boolean {
        return animationEngine.isPlaying()
    }

    /**
     * 获取当前播放时间
     * 
     * @return 当前时间（秒）
     */
    fun getCurrentTime(): Float {
        return animationEngine.getCurrentTime()
    }

    /**
     * 获取动画总时长
     * 
     * @return 总时长（秒）
     */
    fun getDuration(): Float {
        return animationEngine.getDuration()
    }

    /**
     * 更新动画（每帧调用）
     * 
     * @param deltaTime 距离上一帧的时间（秒）
     * @return 骨骼变换矩阵数组
     */
    fun update(deltaTime: Float): FloatArray {
        return animationEngine.updateAnimation(deltaTime)
    }
}

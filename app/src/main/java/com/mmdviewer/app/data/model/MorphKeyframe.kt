package com.mmdviewer.app.data.model

/**
 * 表情关键帧数据结构
 * 定义表情变形在特定帧的权重
 *
 * @property frameNumber 帧号（VMD 使用 30 FPS）
 * @property weight 表情权重（0.0 到 1.0）
 */
data class MorphKeyframe(
    val frameNumber: Int,
    val weight: Float
) {
    /**
     * 获取关键帧时间（秒）
     */
    val time: Float
        get() = frameNumber / 30f
}

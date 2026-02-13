package com.mmdviewer.app.data.model

/**
 * 骨骼关键帧数据结构
 * 定义骨骼在特定帧的位置和旋转
 *
 * @property frameNumber 帧号（VMD 使用 30 FPS）
 * @property position 骨骼位置偏移
 * @property rotation 骨骼旋转（四元数）
 * @property interpolation 插值曲线参数
 */
data class BoneKeyframe(
    val frameNumber: Int,
    val position: Vector3,
    val rotation: Quaternion,
    val interpolation: Interpolation
) {
    /**
     * 获取关键帧时间（秒）
     */
    val time: Float
        get() = frameNumber / 30f
}

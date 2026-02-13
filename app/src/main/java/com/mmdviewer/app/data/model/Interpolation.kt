package com.mmdviewer.app.data.model

/**
 * 插值曲线参数
 * 定义贝塞尔曲线的控制点，用于关键帧之间的平滑插值
 *
 * VMD 使用三次贝塞尔曲线进行插值：
 * P(t) = (1-t)³P0 + 3(1-t)²t*P1 + 3(1-t)t²P2 + t³P3
 * 其中 P0 = (0, 0), P3 = (1, 1)
 *
 * @property x1 第一个控制点的 x 坐标（0-127 映射到 0.0-1.0）
 * @property y1 第一个控制点的 y 坐标（0-127 映射到 0.0-1.0）
 * @property x2 第二个控制点的 x 坐标（0-127 映射到 0.0-1.0）
 * @property y2 第二个控制点的 y 坐标（0-127 映射到 0.0-1.0）
 */
data class Interpolation(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float
) {
    companion object {
        /**
         * 线性插值（默认）
         */
        val LINEAR = Interpolation(0.5f, 0.5f, 0.5f, 0.5f)
    }
}

package com.mmdviewer.app.util

import com.mmdviewer.app.data.model.Quaternion
import com.mmdviewer.app.data.model.Vector3
import kotlin.math.pow

/**
 * 数学工具类
 * 提供插值和其他数学辅助函数
 */
object MathUtils {
    
    /**
     * 线性插值（Linear Interpolation）
     * @param a 起始值
     * @param b 结束值
     * @param t 插值参数（0.0 到 1.0）
     * @return 插值结果
     */
    fun lerp(a: Float, b: Float, t: Float): Float {
        return a + (b - a) * t
    }

    /**
     * Vector3 线性插值
     * @param a 起始向量
     * @param b 结束向量
     * @param t 插值参数（0.0 到 1.0）
     * @return 插值结果
     */
    fun lerp(a: Vector3, b: Vector3, t: Float): Vector3 {
        return Vector3(
            lerp(a.x, b.x, t),
            lerp(a.y, b.y, t),
            lerp(a.z, b.z, t)
        )
    }

    /**
     * 球面线性插值（Spherical Linear Interpolation）
     * 用于四元数旋转插值
     * @param q1 起始四元数
     * @param q2 结束四元数
     * @param t 插值参数（0.0 到 1.0）
     * @return 插值结果
     */
    fun slerp(q1: Quaternion, q2: Quaternion, t: Float): Quaternion {
        return Quaternion.slerp(q1, q2, t)
    }

    /**
     * 三次贝塞尔曲线插值
     * 用于 VMD 动作的平滑插值
     * 
     * 贝塞尔曲线公式：
     * B(t) = (1-t)³P0 + 3(1-t)²t*P1 + 3(1-t)t²P2 + t³P3
     * 其中 P0 = (0, 0), P3 = (1, 1)
     * 
     * @param t 输入参数（0.0 到 1.0）
     * @param x1 第一个控制点的 x 坐标
     * @param y1 第一个控制点的 y 坐标
     * @param x2 第二个控制点的 x 坐标
     * @param y2 第二个控制点的 y 坐标
     * @return 插值后的 y 值
     */
    fun evaluateBezier(t: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        // 使用牛顿迭代法求解 t 对应的贝塞尔曲线参数
        var u = t
        for (i in 0 until 8) {
            val x = cubicBezier(u, 0f, x1, x2, 1f)
            val dx = x - t
            if (kotlin.math.abs(dx) < 0.001f) break
            
            val derivative = cubicBezierDerivative(u, 0f, x1, x2, 1f)
            if (kotlin.math.abs(derivative) < 0.000001f) break
            
            u -= dx / derivative
        }
        
        // 计算对应的 y 值
        return cubicBezier(u, 0f, y1, y2, 1f)
    }

    /**
     * 三次贝塞尔曲线计算
     * @param t 参数（0.0 到 1.0）
     * @param p0 起点
     * @param p1 第一个控制点
     * @param p2 第二个控制点
     * @param p3 终点
     * @return 曲线上的点
     */
    private fun cubicBezier(t: Float, p0: Float, p1: Float, p2: Float, p3: Float): Float {
        val oneMinusT = 1f - t
        val oneMinusT2 = oneMinusT * oneMinusT
        val oneMinusT3 = oneMinusT2 * oneMinusT
        val t2 = t * t
        val t3 = t2 * t
        
        return oneMinusT3 * p0 +
               3f * oneMinusT2 * t * p1 +
               3f * oneMinusT * t2 * p2 +
               t3 * p3
    }

    /**
     * 三次贝塞尔曲线导数
     * @param t 参数（0.0 到 1.0）
     * @param p0 起点
     * @param p1 第一个控制点
     * @param p2 第二个控制点
     * @param p3 终点
     * @return 曲线在 t 处的导数
     */
    private fun cubicBezierDerivative(t: Float, p0: Float, p1: Float, p2: Float, p3: Float): Float {
        val oneMinusT = 1f - t
        val oneMinusT2 = oneMinusT * oneMinusT
        val t2 = t * t
        
        return 3f * oneMinusT2 * (p1 - p0) +
               6f * oneMinusT * t * (p2 - p1) +
               3f * t2 * (p3 - p2)
    }

    /**
     * 将值限制在指定范围内
     * @param value 输入值
     * @param min 最小值
     * @param max 最大值
     * @return 限制后的值
     */
    fun clamp(value: Float, min: Float, max: Float): Float {
        return when {
            value < min -> min
            value > max -> max
            else -> value
        }
    }

    /**
     * 将值限制在指定范围内
     * @param value 输入值
     * @param min 最小值
     * @param max 最大值
     * @return 限制后的值
     */
    fun clamp(value: Int, min: Int, max: Int): Int {
        return when {
            value < min -> min
            value > max -> max
            else -> value
        }
    }

    /**
     * 平滑步进函数
     * @param edge0 下边界
     * @param edge1 上边界
     * @param x 输入值
     * @return 平滑插值结果（0.0 到 1.0）
     */
    fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = clamp((x - edge0) / (edge1 - edge0), 0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /**
     * 角度转弧度
     */
    fun toRadians(degrees: Float): Float = degrees * (Math.PI.toFloat() / 180f)

    /**
     * 弧度转角度
     */
    fun toDegrees(radians: Float): Float = radians * (180f / Math.PI.toFloat())

    /**
     * 检查浮点数是否接近零
     */
    fun isNearZero(value: Float, epsilon: Float = 0.00001f): Boolean {
        return kotlin.math.abs(value) < epsilon
    }

    /**
     * 检查两个浮点数是否近似相等
     */
    fun isNearEqual(a: Float, b: Float, epsilon: Float = 0.00001f): Boolean {
        return kotlin.math.abs(a - b) < epsilon
    }
}

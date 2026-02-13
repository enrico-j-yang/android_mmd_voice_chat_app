package com.mmdviewer.app.data.model

import kotlin.math.acos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 四元数
 * 用于表示三维旋转，避免万向锁问题
 *
 * @property x X 分量
 * @property y Y 分量
 * @property z Z 分量
 * @property w W 分量（标量部分）
 */
data class Quaternion(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val w: Float = 1f
) {
    /**
     * 四元数长度
     */
    fun length(): Float = sqrt(x * x + y * y + z * z + w * w)

    /**
     * 四元数长度的平方
     */
    fun lengthSquared(): Float = x * x + y * y + z * z + w * w

    /**
     * 归一化四元数
     */
    fun normalize(): Quaternion {
        val len = length()
        return if (len > 0f) {
            Quaternion(x / len, y / len, z / len, w / len)
        } else {
            IDENTITY
        }
    }

    /**
     * 四元数共轭
     */
    fun conjugate(): Quaternion = Quaternion(-x, -y, -z, w)

    /**
     * 四元数乘法
     */
    operator fun times(other: Quaternion): Quaternion = Quaternion(
        w * other.x + x * other.w + y * other.z - z * other.y,
        w * other.y - x * other.z + y * other.w + z * other.x,
        w * other.z + x * other.y - y * other.x + z * other.w,
        w * other.w - x * other.x - y * other.y - z * other.z
    )

    /**
     * 旋转向量
     */
    fun rotate(v: Vector3): Vector3 {
        val qv = Quaternion(v.x, v.y, v.z, 0f)
        val result = this * qv * conjugate()
        return Vector3(result.x, result.y, result.z)
    }

    /**
     * 点积
     */
    fun dot(other: Quaternion): Float = x * other.x + y * other.y + z * other.z + w * other.w

    /**
     * 转换为旋转矩阵（4x4）
     */
    fun toMatrix4(): Matrix4 {
        val xx = x * x
        val yy = y * y
        val zz = z * z
        val xy = x * y
        val xz = x * z
        val yz = y * z
        val wx = w * x
        val wy = w * y
        val wz = w * z

        return Matrix4(
            floatArrayOf(
                1f - 2f * (yy + zz), 2f * (xy - wz), 2f * (xz + wy), 0f,
                2f * (xy + wz), 1f - 2f * (xx + zz), 2f * (yz - wx), 0f,
                2f * (xz - wy), 2f * (yz + wx), 1f - 2f * (xx + yy), 0f,
                0f, 0f, 0f, 1f
            )
        )
    }

    companion object {
        /**
         * 单位四元数（无旋转）
         */
        val IDENTITY = Quaternion(0f, 0f, 0f, 1f)

        /**
         * 从轴角创建四元数
         * @param axis 旋转轴（归一化）
         * @param angle 旋转角度（弧度）
         */
        fun fromAxisAngle(axis: Vector3, angle: Float): Quaternion {
            val halfAngle = angle * 0.5f
            val s = sin(halfAngle)
            return Quaternion(
                axis.x * s,
                axis.y * s,
                axis.z * s,
                kotlin.math.cos(halfAngle)
            )
        }

        /**
         * 球面线性插值（Slerp）
         * @param q1 起始四元数
         * @param q2 结束四元数
         * @param t 插值参数（0.0 到 1.0）
         */
        fun slerp(q1: Quaternion, q2: Quaternion, t: Float): Quaternion {
            var dot = q1.dot(q2)
            
            // 确保使用最短路径
            val q2Adjusted = if (dot < 0f) {
                dot = -dot
                Quaternion(-q2.x, -q2.y, -q2.z, -q2.w)
            } else {
                q2
            }

            // 如果四元数非常接近，使用线性插值
            if (dot > 0.9995f) {
                return Quaternion(
                    q1.x + t * (q2Adjusted.x - q1.x),
                    q1.y + t * (q2Adjusted.y - q1.y),
                    q1.z + t * (q2Adjusted.z - q1.z),
                    q1.w + t * (q2Adjusted.w - q1.w)
                ).normalize()
            }

            // 球面线性插值
            val theta = acos(dot)
            val sinTheta = sin(theta)
            val w1 = sin((1f - t) * theta) / sinTheta
            val w2 = sin(t * theta) / sinTheta

            return Quaternion(
                q1.x * w1 + q2Adjusted.x * w2,
                q1.y * w1 + q2Adjusted.y * w2,
                q1.z * w1 + q2Adjusted.z * w2,
                q1.w * w1 + q2Adjusted.w * w2
            )
        }
    }
}

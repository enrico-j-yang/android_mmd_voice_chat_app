package com.mmdviewer.app.data.model

import kotlin.math.sqrt

/**
 * 四维向量
 * 通常用于表示颜色（RGBA）或齐次坐标
 *
 * @property x X 分量（或 R）
 * @property y Y 分量（或 G）
 * @property z Z 分量（或 B）
 * @property w W 分量（或 A）
 */
data class Vector4(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val w: Float = 0f
) {
    /**
     * 向量长度
     */
    fun length(): Float = sqrt(x * x + y * y + z * z + w * w)

    /**
     * 向量长度的平方
     */
    fun lengthSquared(): Float = x * x + y * y + z * z + w * w

    /**
     * 归一化向量
     */
    fun normalize(): Vector4 {
        val len = length()
        return if (len > 0f) Vector4(x / len, y / len, z / len, w / len) else this
    }

    /**
     * 向量加法
     */
    operator fun plus(other: Vector4): Vector4 = 
        Vector4(x + other.x, y + other.y, z + other.z, w + other.w)

    /**
     * 向量减法
     */
    operator fun minus(other: Vector4): Vector4 = 
        Vector4(x - other.x, y - other.y, z - other.z, w - other.w)

    /**
     * 标量乘法
     */
    operator fun times(scalar: Float): Vector4 = 
        Vector4(x * scalar, y * scalar, z * scalar, w * scalar)

    /**
     * 标量除法
     */
    operator fun div(scalar: Float): Vector4 = 
        Vector4(x / scalar, y / scalar, z / scalar, w / scalar)

    /**
     * 点积
     */
    fun dot(other: Vector4): Float = x * other.x + y * other.y + z * other.z + w * other.w

    /**
     * 转换为 Vector3（忽略 w 分量）
     */
    fun toVector3(): Vector3 = Vector3(x, y, z)

    companion object {
        val ZERO = Vector4(0f, 0f, 0f, 0f)
        val ONE = Vector4(1f, 1f, 1f, 1f)
        
        // 常用颜色
        val WHITE = Vector4(1f, 1f, 1f, 1f)
        val BLACK = Vector4(0f, 0f, 0f, 1f)
        val RED = Vector4(1f, 0f, 0f, 1f)
        val GREEN = Vector4(0f, 1f, 0f, 1f)
        val BLUE = Vector4(0f, 0f, 1f, 1f)
    }
}

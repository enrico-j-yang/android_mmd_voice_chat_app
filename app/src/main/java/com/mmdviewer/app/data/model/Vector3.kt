package com.mmdviewer.app.data.model

import kotlin.math.sqrt

/**
 * 三维向量
 *
 * @property x X 分量
 * @property y Y 分量
 * @property z Z 分量
 */
data class Vector3(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    /**
     * 向量长度
     */
    fun length(): Float = sqrt(x * x + y * y + z * z)

    /**
     * 向量长度的平方
     */
    fun lengthSquared(): Float = x * x + y * y + z * z

    /**
     * 归一化向量
     */
    fun normalize(): Vector3 {
        val len = length()
        return if (len > 0f) Vector3(x / len, y / len, z / len) else this
    }

    /**
     * 向量加法
     */
    operator fun plus(other: Vector3): Vector3 = Vector3(x + other.x, y + other.y, z + other.z)

    /**
     * 向量减法
     */
    operator fun minus(other: Vector3): Vector3 = Vector3(x - other.x, y - other.y, z - other.z)

    /**
     * 标量乘法
     */
    operator fun times(scalar: Float): Vector3 = Vector3(x * scalar, y * scalar, z * scalar)

    /**
     * 标量除法
     */
    operator fun div(scalar: Float): Vector3 = Vector3(x / scalar, y / scalar, z / scalar)

    /**
     * 取反
     */
    operator fun unaryMinus(): Vector3 = Vector3(-x, -y, -z)

    /**
     * 点积
     */
    fun dot(other: Vector3): Float = x * other.x + y * other.y + z * other.z

    /**
     * 叉积
     */
    fun cross(other: Vector3): Vector3 = Vector3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    companion object {
        val ZERO = Vector3(0f, 0f, 0f)
        val ONE = Vector3(1f, 1f, 1f)
        val UNIT_X = Vector3(1f, 0f, 0f)
        val UNIT_Y = Vector3(0f, 1f, 0f)
        val UNIT_Z = Vector3(0f, 0f, 1f)
    }
}

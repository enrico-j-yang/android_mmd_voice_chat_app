package com.mmdviewer.app.data.model

import kotlin.math.sqrt

/**
 * 二维向量
 *
 * @property x X 分量
 * @property y Y 分量
 */
data class Vector2(
    val x: Float = 0f,
    val y: Float = 0f
) {
    /**
     * 向量长度
     */
    fun length(): Float = sqrt(x * x + y * y)

    /**
     * 向量长度的平方
     */
    fun lengthSquared(): Float = x * x + y * y

    /**
     * 归一化向量
     */
    fun normalize(): Vector2 {
        val len = length()
        return if (len > 0f) Vector2(x / len, y / len) else this
    }

    /**
     * 向量加法
     */
    operator fun plus(other: Vector2): Vector2 = Vector2(x + other.x, y + other.y)

    /**
     * 向量减法
     */
    operator fun minus(other: Vector2): Vector2 = Vector2(x - other.x, y - other.y)

    /**
     * 标量乘法
     */
    operator fun times(scalar: Float): Vector2 = Vector2(x * scalar, y * scalar)

    /**
     * 标量除法
     */
    operator fun div(scalar: Float): Vector2 = Vector2(x / scalar, y / scalar)

    /**
     * 点积
     */
    fun dot(other: Vector2): Float = x * other.x + y * other.y

    companion object {
        val ZERO = Vector2(0f, 0f)
        val ONE = Vector2(1f, 1f)
        val UNIT_X = Vector2(1f, 0f)
        val UNIT_Y = Vector2(0f, 1f)
    }
}

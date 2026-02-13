package com.mmdviewer.app.data.model

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * 4x4 矩阵
 * 用于表示三维变换（平移、旋转、缩放、投影等）
 * 矩阵以列主序存储，与 OpenGL 兼容
 *
 * @property m 矩阵元素数组（16 个元素，列主序）
 */
data class Matrix4(
    val m: FloatArray = FloatArray(16)
) {
    init {
        if (m.size != 16) {
            throw IllegalArgumentException("Matrix4 requires exactly 16 elements")
        }
    }

    /**
     * 获取矩阵元素
     * @param row 行索引（0-3）
     * @param col 列索引（0-3）
     */
    operator fun get(row: Int, col: Int): Float = m[col * 4 + row]

    /**
     * 设置矩阵元素
     * @param row 行索引（0-3）
     * @param col 列索引（0-3）
     * @param value 值
     */
    operator fun set(row: Int, col: Int, value: Float) {
        m[col * 4 + row] = value
    }

    /**
     * 矩阵乘法
     */
    operator fun times(other: Matrix4): Matrix4 {
        val result = FloatArray(16)
        for (i in 0..3) {
            for (j in 0..3) {
                var sum = 0f
                for (k in 0..3) {
                    sum += this[i, k] * other[k, j]
                }
                result[j * 4 + i] = sum
            }
        }
        return Matrix4(result)
    }

    /**
     * 矩阵向量乘法
     */
    operator fun times(v: Vector4): Vector4 {
        return Vector4(
            m[0] * v.x + m[4] * v.y + m[8] * v.z + m[12] * v.w,
            m[1] * v.x + m[5] * v.y + m[9] * v.z + m[13] * v.w,
            m[2] * v.x + m[6] * v.y + m[10] * v.z + m[14] * v.w,
            m[3] * v.x + m[7] * v.y + m[11] * v.z + m[15] * v.w
        )
    }

    /**
     * 转置矩阵
     */
    fun transpose(): Matrix4 {
        val result = FloatArray(16)
        for (i in 0..3) {
            for (j in 0..3) {
                result[i * 4 + j] = this[i, j]
            }
        }
        return Matrix4(result)
    }

    /**
     * 复制矩阵数据到数组
     */
    fun toArray(): FloatArray = m.copyOf()
    
    /**
     * 复制矩阵数据到指定数组的指定位置
     * @param dest 目标数组
     * @param offset 目标数组的起始偏移量
     */
    fun toArray(dest: FloatArray, offset: Int) {
        System.arraycopy(m, 0, dest, offset, 16)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Matrix4
        return m.contentEquals(other.m)
    }

    override fun hashCode(): Int = m.contentHashCode()

    companion object {
        /**
         * 单位矩阵
         */
        fun identity(): Matrix4 = Matrix4(
            floatArrayOf(
                1f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, 1f, 0f,
                0f, 0f, 0f, 1f
            )
        )

        /**
         * 平移矩阵
         */
        fun translation(x: Float, y: Float, z: Float): Matrix4 = Matrix4(
            floatArrayOf(
                1f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f,
                0f, 0f, 1f, 0f,
                x, y, z, 1f
            )
        )

        /**
         * 平移矩阵
         */
        fun translation(v: Vector3): Matrix4 = translation(v.x, v.y, v.z)

        /**
         * 缩放矩阵
         */
        fun scale(x: Float, y: Float, z: Float): Matrix4 = Matrix4(
            floatArrayOf(
                x, 0f, 0f, 0f,
                0f, y, 0f, 0f,
                0f, 0f, z, 0f,
                0f, 0f, 0f, 1f
            )
        )

        /**
         * 缩放矩阵
         */
        fun scale(s: Float): Matrix4 = scale(s, s, s)

        /**
         * 绕 X 轴旋转矩阵
         * @param angle 旋转角度（弧度）
         */
        fun rotationX(angle: Float): Matrix4 {
            val c = cos(angle)
            val s = sin(angle)
            return Matrix4(
                floatArrayOf(
                    1f, 0f, 0f, 0f,
                    0f, c, s, 0f,
                    0f, -s, c, 0f,
                    0f, 0f, 0f, 1f
                )
            )
        }

        /**
         * 绕 Y 轴旋转矩阵
         * @param angle 旋转角度（弧度）
         */
        fun rotationY(angle: Float): Matrix4 {
            val c = cos(angle)
            val s = sin(angle)
            return Matrix4(
                floatArrayOf(
                    c, 0f, -s, 0f,
                    0f, 1f, 0f, 0f,
                    s, 0f, c, 0f,
                    0f, 0f, 0f, 1f
                )
            )
        }

        /**
         * 绕 Z 轴旋转矩阵
         * @param angle 旋转角度（弧度）
         */
        fun rotationZ(angle: Float): Matrix4 {
            val c = cos(angle)
            val s = sin(angle)
            return Matrix4(
                floatArrayOf(
                    c, s, 0f, 0f,
                    -s, c, 0f, 0f,
                    0f, 0f, 1f, 0f,
                    0f, 0f, 0f, 1f
                )
            )
        }

        /**
         * 视图矩阵（Look At）
         * @param eye 相机位置
         * @param target 目标位置
         * @param up 上方向
         */
        fun lookAt(eye: Vector3, target: Vector3, up: Vector3): Matrix4 {
            val zAxis = (eye - target).normalize()
            val xAxis = up.cross(zAxis).normalize()
            val yAxis = zAxis.cross(xAxis)

            return Matrix4(
                floatArrayOf(
                    xAxis.x, yAxis.x, zAxis.x, 0f,
                    xAxis.y, yAxis.y, zAxis.y, 0f,
                    xAxis.z, yAxis.z, zAxis.z, 0f,
                    -xAxis.dot(eye), -yAxis.dot(eye), -zAxis.dot(eye), 1f
                )
            )
        }

        /**
         * 透视投影矩阵
         * @param fov 视野角度（弧度）
         * @param aspect 宽高比
         * @param near 近裁剪面距离
         * @param far 远裁剪面距离
         */
        fun perspective(fov: Float, aspect: Float, near: Float, far: Float): Matrix4 {
            val f = 1f / tan(fov * 0.5f)
            val rangeInv = 1f / (near - far)

            return Matrix4(
                floatArrayOf(
                    f / aspect, 0f, 0f, 0f,
                    0f, f, 0f, 0f,
                    0f, 0f, (near + far) * rangeInv, -1f,
                    0f, 0f, near * far * rangeInv * 2f, 0f
                )
            )
        }

        /**
         * 正交投影矩阵
         * @param left 左边界
         * @param right 右边界
         * @param bottom 下边界
         * @param top 上边界
         * @param near 近裁剪面距离
         * @param far 远裁剪面距离
         */
        fun orthographic(
            left: Float,
            right: Float,
            bottom: Float,
            top: Float,
            near: Float,
            far: Float
        ): Matrix4 {
            val width = right - left
            val height = top - bottom
            val depth = far - near

            return Matrix4(
                floatArrayOf(
                    2f / width, 0f, 0f, 0f,
                    0f, 2f / height, 0f, 0f,
                    0f, 0f, -2f / depth, 0f,
                    -(right + left) / width, -(top + bottom) / height, -(far + near) / depth, 1f
                )
            )
        }
    }
}

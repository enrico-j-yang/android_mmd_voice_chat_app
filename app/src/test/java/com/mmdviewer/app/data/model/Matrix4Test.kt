package com.mmdviewer.app.data.model

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

/**
 * Matrix4 单元测试
 */
class Matrix4Test {

    private val epsilon = 0.0001f

    @Test
    fun `identity matrix creates correct values`() {
        val identity = Matrix4.identity()
        
        // 对角线应该是 1
        assertEquals(1f, identity[0, 0], epsilon)
        assertEquals(1f, identity[1, 1], epsilon)
        assertEquals(1f, identity[2, 2], epsilon)
        assertEquals(1f, identity[3, 3], epsilon)
        
        // 其他元素应该是 0
        assertEquals(0f, identity[0, 1], epsilon)
        assertEquals(0f, identity[0, 2], epsilon)
        assertEquals(0f, identity[1, 0], epsilon)
    }

    @Test
    fun `matrix multiplication works correctly`() {
        val m1 = Matrix4.translation(1f, 2f, 3f)
        val m2 = Matrix4.scale(2f, 2f, 2f)
        val result = m1 * m2
        
        assertNotNull(result)
        // 验证结果矩阵的某些元素
        assertEquals(2f, result[0, 0], epsilon)
        assertEquals(2f, result[1, 1], epsilon)
        assertEquals(2f, result[2, 2], epsilon)
    }

    @Test
    fun `identity matrix multiplication returns same matrix`() {
        val m = Matrix4.translation(5f, 10f, 15f)
        val identity = Matrix4.identity()
        val result = m * identity
        
        for (i in 0..3) {
            for (j in 0..3) {
                assertEquals(m[i, j], result[i, j], epsilon)
            }
        }
    }

    @Test
    fun `translation matrix creates correct values`() {
        val translation = Matrix4.translation(5f, 10f, 15f)
        
        assertEquals(5f, translation[3, 0], epsilon)
        assertEquals(10f, translation[3, 1], epsilon)
        assertEquals(15f, translation[3, 2], epsilon)
        assertEquals(1f, translation[3, 3], epsilon)
    }

    @Test
    fun `scale matrix creates correct values`() {
        val scale = Matrix4.scale(2f, 3f, 4f)
        
        assertEquals(2f, scale[0, 0], epsilon)
        assertEquals(3f, scale[1, 1], epsilon)
        assertEquals(4f, scale[2, 2], epsilon)
        assertEquals(1f, scale[3, 3], epsilon)
    }

    @Test
    fun `rotation X matrix rotates correctly`() {
        val angle = PI.toFloat() / 2f // 90 度
        val rotation = Matrix4.rotationX(angle)
        
        // 旋转 90 度后，Y 轴应该指向 Z 轴方向
        val v = Vector4(0f, 1f, 0f, 1f)
        val result = rotation * v
        
        assertEquals(0f, result.x, epsilon)
        assertEquals(0f, result.y, epsilon)
        assertEquals(1f, result.z, epsilon)
    }

    @Test
    fun `transpose matrix works correctly`() {
        val m = Matrix4(
            floatArrayOf(
                1f, 2f, 3f, 4f,
                5f, 6f, 7f, 8f,
                9f, 10f, 11f, 12f,
                13f, 14f, 15f, 16f
            )
        )
        val transposed = m.transpose()
        
        for (i in 0..3) {
            for (j in 0..3) {
                assertEquals(m[i, j], transposed[j, i], epsilon)
            }
        }
    }

    @Test
    fun `matrix vector multiplication works correctly`() {
        val translation = Matrix4.translation(10f, 20f, 30f)
        val v = Vector4(1f, 2f, 3f, 1f)
        val result = translation * v
        
        assertEquals(11f, result.x, epsilon)
        assertEquals(22f, result.y, epsilon)
        assertEquals(33f, result.z, epsilon)
        assertEquals(1f, result.w, epsilon)
    }

    @Test
    fun `perspective matrix creates valid projection`() {
        val fov = PI.toFloat() / 4f // 45 度
        val aspect = 16f / 9f
        val near = 0.1f
        val far = 100f
        
        val perspective = Matrix4.perspective(fov, aspect, near, far)
        
        assertNotNull(perspective)
        // 验证投影矩阵的某些关键元素不为零
        assertTrue(abs(perspective[0, 0]) > epsilon)
        assertTrue(abs(perspective[1, 1]) > epsilon)
    }

    @Test
    fun `lookAt matrix creates valid view matrix`() {
        val eye = Vector3(0f, 0f, 10f)
        val target = Vector3(0f, 0f, 0f)
        val up = Vector3(0f, 1f, 0f)
        
        val lookAt = Matrix4.lookAt(eye, target, up)
        
        assertNotNull(lookAt)
        // 验证视图矩阵的某些关键元素
        assertTrue(abs(lookAt[0, 0]) > epsilon)
        assertTrue(abs(lookAt[1, 1]) > epsilon)
    }
}

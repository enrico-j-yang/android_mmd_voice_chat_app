package com.mmdviewer.app.data.model

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs

/**
 * Quaternion 单元测试
 */
class QuaternionTest {

    private val epsilon = 0.0001f

    @Test
    fun `identity quaternion has correct values`() {
        val identity = Quaternion.IDENTITY
        
        assertEquals(0f, identity.x, epsilon)
        assertEquals(0f, identity.y, epsilon)
        assertEquals(0f, identity.z, epsilon)
        assertEquals(1f, identity.w, epsilon)
    }

    @Test
    fun `quaternion length calculation is correct`() {
        val q = Quaternion(1f, 0f, 0f, 0f)
        assertEquals(1f, q.length(), epsilon)
        
        val q2 = Quaternion(1f, 1f, 1f, 1f)
        assertEquals(2f, q2.length(), epsilon)
    }

    @Test
    fun `quaternion normalization works correctly`() {
        val q = Quaternion(1f, 2f, 3f, 4f)
        val normalized = q.normalize()
        
        assertEquals(1f, normalized.length(), epsilon)
    }

    @Test
    fun `quaternion conjugate works correctly`() {
        val q = Quaternion(1f, 2f, 3f, 4f)
        val conjugate = q.conjugate()
        
        assertEquals(-q.x, conjugate.x, epsilon)
        assertEquals(-q.y, conjugate.y, epsilon)
        assertEquals(-q.z, conjugate.z, epsilon)
        assertEquals(q.w, conjugate.w, epsilon)
    }

    @Test
    fun `quaternion multiplication works correctly`() {
        val q1 = Quaternion.IDENTITY
        val q2 = Quaternion(1f, 0f, 0f, 0f)
        val result = q1 * q2
        
        assertEquals(q2.x, result.x, epsilon)
        assertEquals(q2.y, result.y, epsilon)
        assertEquals(q2.z, result.z, epsilon)
        assertEquals(q2.w, result.w, epsilon)
    }

    @Test
    fun `fromAxisAngle creates correct rotation`() {
        val axis = Vector3.UNIT_Z
        val angle = PI.toFloat() / 2f // 90 度
        val q = Quaternion.fromAxisAngle(axis, angle)
        
        assertNotNull(q)
        assertEquals(1f, q.length(), epsilon)
    }

    @Test
    fun `quaternion rotates vector correctly`() {
        // 绕 Z 轴旋转 90 度
        val axis = Vector3.UNIT_Z
        val angle = PI.toFloat() / 2f
        val q = Quaternion.fromAxisAngle(axis, angle)
        
        // 旋转 X 轴单位向量
        val v = Vector3.UNIT_X
        val rotated = q.rotate(v)
        
        // 应该得到 Y 轴单位向量
        assertEquals(0f, rotated.x, epsilon)
        assertEquals(1f, rotated.y, epsilon)
        assertEquals(0f, rotated.z, epsilon)
    }

    @Test
    fun `slerp interpolates correctly`() {
        val q1 = Quaternion.IDENTITY
        val q2 = Quaternion.fromAxisAngle(Vector3.UNIT_Z, PI.toFloat() / 2f)
        
        // 插值到中间
        val mid = Quaternion.slerp(q1, q2, 0.5f)
        assertNotNull(mid)
        assertEquals(1f, mid.length(), epsilon)
        
        // 插值到起点
        val start = Quaternion.slerp(q1, q2, 0f)
        assertEquals(q1.x, start.x, epsilon)
        assertEquals(q1.y, start.y, epsilon)
        assertEquals(q1.z, start.z, epsilon)
        assertEquals(q1.w, start.w, epsilon)
        
        // 插值到终点
        val end = Quaternion.slerp(q1, q2, 1f)
        assertEquals(q2.x, end.x, epsilon)
        assertEquals(q2.y, end.y, epsilon)
        assertEquals(q2.z, end.z, epsilon)
        assertEquals(q2.w, end.w, epsilon)
    }

    @Test
    fun `quaternion dot product works correctly`() {
        val q1 = Quaternion(1f, 0f, 0f, 0f)
        val q2 = Quaternion(0f, 1f, 0f, 0f)
        
        assertEquals(0f, q1.dot(q2), epsilon)
        
        val q3 = Quaternion(1f, 0f, 0f, 0f)
        assertEquals(1f, q1.dot(q3), epsilon)
    }

    @Test
    fun `toMatrix4 creates valid rotation matrix`() {
        val q = Quaternion.fromAxisAngle(Vector3.UNIT_Y, PI.toFloat() / 4f)
        val matrix = q.toMatrix4()
        
        assertNotNull(matrix)
        // 验证矩阵的某些属性
        assertTrue(abs(matrix[0, 0]) > epsilon)
        assertTrue(abs(matrix[1, 1]) > epsilon)
    }
}

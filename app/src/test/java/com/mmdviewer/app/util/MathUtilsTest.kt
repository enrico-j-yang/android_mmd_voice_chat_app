package com.mmdviewer.app.util

import com.mmdviewer.app.data.model.Quaternion
import com.mmdviewer.app.data.model.Vector3
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI

/**
 * MathUtils 单元测试
 */
class MathUtilsTest {

    private val epsilon = 0.0001f

    @Test
    fun `lerp interpolates correctly between floats`() {
        assertEquals(0f, MathUtils.lerp(0f, 10f, 0f), epsilon)
        assertEquals(5f, MathUtils.lerp(0f, 10f, 0.5f), epsilon)
        assertEquals(10f, MathUtils.lerp(0f, 10f, 1f), epsilon)
    }

    @Test
    fun `lerp interpolates correctly between vectors`() {
        val v1 = Vector3(0f, 0f, 0f)
        val v2 = Vector3(10f, 20f, 30f)
        
        val mid = MathUtils.lerp(v1, v2, 0.5f)
        assertEquals(5f, mid.x, epsilon)
        assertEquals(10f, mid.y, epsilon)
        assertEquals(15f, mid.z, epsilon)
    }

    @Test
    fun `slerp interpolates quaternions correctly`() {
        val q1 = Quaternion.IDENTITY
        val q2 = Quaternion.fromAxisAngle(Vector3.UNIT_Z, PI.toFloat() / 2f)
        
        val mid = MathUtils.slerp(q1, q2, 0.5f)
        assertNotNull(mid)
        assertEquals(1f, mid.length(), epsilon)
    }

    @Test
    fun `evaluateBezier returns correct values at endpoints`() {
        val x1 = 0.25f
        val y1 = 0.25f
        val x2 = 0.75f
        val y2 = 0.75f
        
        // 在起点
        val start = MathUtils.evaluateBezier(0f, x1, y1, x2, y2)
        assertEquals(0f, start, epsilon)
        
        // 在终点
        val end = MathUtils.evaluateBezier(1f, x1, y1, x2, y2)
        assertEquals(1f, end, epsilon)
    }

    @Test
    fun `evaluateBezier handles linear interpolation`() {
        // 线性插值的控制点
        val x1 = 0.5f
        val y1 = 0.5f
        val x2 = 0.5f
        val y2 = 0.5f
        
        val mid = MathUtils.evaluateBezier(0.5f, x1, y1, x2, y2)
        // 线性插值应该接近 0.5
        assertTrue(mid > 0.4f && mid < 0.6f)
    }

    @Test
    fun `clamp restricts float values correctly`() {
        assertEquals(0f, MathUtils.clamp(-5f, 0f, 10f), epsilon)
        assertEquals(5f, MathUtils.clamp(5f, 0f, 10f), epsilon)
        assertEquals(10f, MathUtils.clamp(15f, 0f, 10f), epsilon)
    }

    @Test
    fun `clamp restricts int values correctly`() {
        assertEquals(0, MathUtils.clamp(-5, 0, 10))
        assertEquals(5, MathUtils.clamp(5, 0, 10))
        assertEquals(10, MathUtils.clamp(15, 0, 10))
    }

    @Test
    fun `smoothstep produces smooth interpolation`() {
        val result0 = MathUtils.smoothstep(0f, 1f, 0f)
        val result05 = MathUtils.smoothstep(0f, 1f, 0.5f)
        val result1 = MathUtils.smoothstep(0f, 1f, 1f)
        
        assertEquals(0f, result0, epsilon)
        assertEquals(0.5f, result05, epsilon)
        assertEquals(1f, result1, epsilon)
    }

    @Test
    fun `toRadians converts correctly`() {
        assertEquals(0f, MathUtils.toRadians(0f), epsilon)
        assertEquals(PI.toFloat(), MathUtils.toRadians(180f), epsilon)
        assertEquals(PI.toFloat() / 2f, MathUtils.toRadians(90f), epsilon)
    }

    @Test
    fun `toDegrees converts correctly`() {
        assertEquals(0f, MathUtils.toDegrees(0f), epsilon)
        assertEquals(180f, MathUtils.toDegrees(PI.toFloat()), epsilon)
        assertEquals(90f, MathUtils.toDegrees(PI.toFloat() / 2f), epsilon)
    }

    @Test
    fun `isNearZero detects near-zero values`() {
        assertTrue(MathUtils.isNearZero(0f))
        assertTrue(MathUtils.isNearZero(0.00001f))
        assertFalse(MathUtils.isNearZero(0.1f))
    }

    @Test
    fun `isNearEqual detects nearly equal values`() {
        assertTrue(MathUtils.isNearEqual(1f, 1f))
        assertTrue(MathUtils.isNearEqual(1f, 1.00001f))
        assertFalse(MathUtils.isNearEqual(1f, 1.1f))
    }
}

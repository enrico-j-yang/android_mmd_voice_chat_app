package com.mmdviewer.app.rendering

import com.mmdviewer.app.data.model.Matrix4
import com.mmdviewer.app.data.model.Vector2
import com.mmdviewer.app.data.model.Vector3
import kotlin.math.cos
import kotlin.math.sin

/**
 * 相机控制器
 * 管理相机的位置、旋转和投影
 */
class CameraController {

    // 相机参数
    var rotation: Vector2 = Vector2(0f, 0f) // X 和 Y 轴旋转（度）
    var distance: Float = 10f // 相机到目标的距离
    var translation: Vector2 = Vector2(0f, 0f) // X 和 Y 平移
    
    // 目标点（相机看向的位置）
    var target: Vector3 = Vector3.ZERO
    
    // 投影参数
    private var fov: Float = 45f // 视野角度（度）
    private var aspect: Float = 1f // 宽高比
    private var near: Float = 0.1f // 近裁剪面
    private var far: Float = 100f // 远裁剪面
    
    // 距离限制
    private val minDistance = 0.5f
    private val maxDistance = 50f
    
    companion object {
        private const val DEG_TO_RAD = Math.PI.toFloat() / 180f
    }

    /**
     * 获取视图矩阵
     * 根据相机参数计算 Look At 矩阵
     */
    fun getViewMatrix(): Matrix4 {
        // 限制距离
        distance = distance.coerceIn(minDistance, maxDistance)
        
        // 计算相机位置
        val rotX = rotation.x * DEG_TO_RAD
        val rotY = rotation.y * DEG_TO_RAD
        
        // 球面坐标转换为笛卡尔坐标
        val x = distance * cos(rotX) * sin(rotY)
        val y = distance * sin(rotX)
        val z = distance * cos(rotX) * cos(rotY)
        
        // 应用平移
        val eye = Vector3(
            x + translation.x + target.x,
            y + translation.y + target.y,
            z + target.z
        )
        
        // 计算目标位置（应用平移）
        val lookAt = Vector3(
            translation.x + target.x,
            translation.y + target.y,
            target.z
        )
        
        // 上方向
        val up = Vector3(0f, 1f, 0f)
        
        return Matrix4.lookAt(eye, lookAt, up)
    }

    /**
     * 获取投影矩阵
     * 
     * @param aspect 宽高比
     * @return 透视投影矩阵
     */
    fun getProjectionMatrix(aspect: Float): Matrix4 {
        this.aspect = aspect
        return Matrix4.perspective(
            fov * DEG_TO_RAD,
            aspect,
            near,
            far
        )
    }

    /**
     * 旋转相机
     * 
     * @param deltaX X 轴旋转增量（度）
     * @param deltaY Y 轴旋转增量（度）
     */
    fun rotate(deltaX: Float, deltaY: Float) {
        rotation = Vector2(
            rotation.x + deltaX,
            rotation.y + deltaY
        )
        
        // 限制 X 轴旋转（避免翻转）
        rotation = Vector2(
            rotation.x.coerceIn(-89f, 89f),
            rotation.y
        )
    }

    /**
     * 缩放相机（调整距离）
     * 
     * @param factor 缩放因子（> 1 放大，< 1 缩小）
     */
    fun zoom(factor: Float) {
        distance *= factor
        distance = distance.coerceIn(minDistance, maxDistance)
    }

    /**
     * 平移相机
     * 
     * @param deltaX X 轴平移增量
     * @param deltaY Y 轴平移增量
     */
    fun translate(deltaX: Float, deltaY: Float) {
        translation = Vector2(
            translation.x + deltaX,
            translation.y + deltaY
        )
    }

    /**
     * 重置相机到默认位置
     */
    fun reset() {
        rotation = Vector2(0f, 0f)
        distance = 10f
        translation = Vector2(0f, 0f)
        target = Vector3.ZERO
    }

    /**
     * 设置视野角度
     * 
     * @param fov 视野角度（度）
     */
    fun setFieldOfView(fov: Float) {
        this.fov = fov.coerceIn(10f, 120f)
    }

    /**
     * 设置裁剪面距离
     * 
     * @param near 近裁剪面距离
     * @param far 远裁剪面距离
     */
    fun setClipPlanes(near: Float, far: Float) {
        this.near = near
        this.far = far
    }

    /**
     * 设置距离限制
     * 
     * @param min 最小距离
     * @param max 最大距离
     */
    fun setDistanceLimits(min: Float, max: Float) {
        // 这里可以添加自定义距离限制的逻辑
        // 当前使用类的常量
    }
}

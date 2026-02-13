package com.mmdviewer.app.ui.view

import android.content.Context
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import com.mmdviewer.app.rendering.MmdRenderer

/**
 * MMD GLSurfaceView
 * 
 * 自定义 GLSurfaceView，用于渲染 MMD 模型和处理触摸手势。
 * 
 * 职责：
 * - 初始化 OpenGL ES 3.0 上下文
 * - 设置 MmdRenderer
 * - 处理触摸手势（旋转、缩放、平移）
 * - 管理渲染循环
 */
class MmdGLSurfaceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : GLSurfaceView(context, attrs) {

    private val mmdRenderer: MmdRenderer
    
    // 触摸手势检测
    private val scaleGestureDetector: ScaleGestureDetector
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var activePointerId = INVALID_POINTER_ID
    
    // 手势状态
    private var isScaling = false
    
    // 相机参数（与 MmdRenderer 的初始值保持一致）
    private var cameraRotationX = 10f  // 向下倾斜10度
    private var cameraRotationY = 180f  // 旋转180度,从正面看
    private var cameraDistance = 35f  // 增加相机距离,看到完整模型
    private var cameraTranslationX = 0f
    private var cameraTranslationY = 8f  // 向上移动,居中显示
    
    init {
        // 设置 OpenGL ES 3.0 上下文
        setEGLContextClientVersion(3)
        
        // 创建渲染器
        mmdRenderer = MmdRenderer()
        setRenderer(mmdRenderer)
        
        // 设置渲染模式为连续渲染
        renderMode = RENDERMODE_CONTINUOUSLY
        
        // 初始化缩放手势检测器
        scaleGestureDetector = ScaleGestureDetector(context, ScaleListener())
    }
    
    /**
     * 处理触摸事件
     */
    override fun onTouchEvent(event: MotionEvent): Boolean {
        // 先让缩放手势检测器处理事件
        scaleGestureDetector.onTouchEvent(event)
        
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // 单指按下
                lastTouchX = event.x
                lastTouchY = event.y
                activePointerId = event.getPointerId(0)
            }
            
            MotionEvent.ACTION_POINTER_DOWN -> {
                // 第二个手指按下
                if (event.pointerCount == 2) {
                    // 记录双指中点位置
                    lastTouchX = (event.getX(0) + event.getX(1)) / 2f
                    lastTouchY = (event.getY(0) + event.getY(1)) / 2f
                }
            }
            
            MotionEvent.ACTION_MOVE -> {
                if (!isScaling && event.pointerCount == 1) {
                    // 单指拖动 - 平移相机
                    val pointerIndex = event.findPointerIndex(activePointerId)
                    if (pointerIndex >= 0) {
                        val x = event.getX(pointerIndex)
                        val y = event.getY(pointerIndex)
                        
                        val dx = x - lastTouchX
                        val dy = y - lastTouchY
                        
                        // 平移相机（根据屏幕移动方向）
                        cameraTranslationX += dx * TRANSLATION_SENSITIVITY
                        cameraTranslationY -= dy * TRANSLATION_SENSITIVITY
                        mmdRenderer.updateCamera(
                            cameraDistance,
                            cameraRotationX,
                            cameraRotationY,
                            cameraTranslationX,
                            cameraTranslationY
                        )
                        
                        lastTouchX = x
                        lastTouchY = y
                    }
                }
            }
            
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activePointerId = INVALID_POINTER_ID
            }
            
            MotionEvent.ACTION_POINTER_UP -> {
                // 某个手指抬起
                val pointerIndex = event.actionIndex
                val pointerId = event.getPointerId(pointerIndex)
                
                if (pointerId == activePointerId) {
                    // 如果抬起的是主手指，切换到另一个手指
                    val newPointerIndex = if (pointerIndex == 0) 1 else 0
                    lastTouchX = event.getX(newPointerIndex)
                    lastTouchY = event.getY(newPointerIndex)
                    activePointerId = event.getPointerId(newPointerIndex)
                }
            }
        }
        
        return true
    }
    
    /**
     * 缩放手势监听器
     */
    private inner class ScaleListener : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            isScaling = true
            return true
        }
        
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            // 缩放相机距离
            val scaleFactor = detector.scaleFactor
            cameraDistance /= scaleFactor
            // 限制距离范围
            cameraDistance = cameraDistance.coerceIn(MIN_DISTANCE, MAX_DISTANCE)
            mmdRenderer.updateCamera(
                cameraDistance,
                cameraRotationX,
                cameraRotationY,
                cameraTranslationX,
                cameraTranslationY
            )
            return true
        }
        
        override fun onScaleEnd(detector: ScaleGestureDetector) {
            isScaling = false
        }
    }
    
    /**
     * 获取渲染器
     */
    fun getRenderer(): MmdRenderer = mmdRenderer
    
    /**
     * 重置相机到初始位置
     */
    fun resetCamera() {
        cameraRotationX = 10f
        cameraRotationY = 180f
        cameraDistance = 35f
        cameraTranslationX = 0f
        cameraTranslationY = 8f
        mmdRenderer.updateCamera(
            cameraDistance,
            cameraRotationX,
            cameraRotationY,
            cameraTranslationX,
            cameraTranslationY
        )
    }
    
    companion object {
        private const val INVALID_POINTER_ID = -1
        
        // 灵敏度常量
        private const val ROTATION_SENSITIVITY = 0.3f
        private const val TRANSLATION_SENSITIVITY = 0.01f
        
        // 距离限制
        private const val MIN_DISTANCE = 0.5f
        private const val MAX_DISTANCE = 50f
    }
}

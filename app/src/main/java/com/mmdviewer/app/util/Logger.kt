package com.mmdviewer.app.util

import android.util.Log

/**
 * 日志工具类
 * 
 * 提供统一的日志记录接口，支持不同级别的日志输出。
 * 包含性能监控和错误详细日志功能。
 */
object Logger {
    
    private const val TAG = "MmdViewer"
    
    // 日志级别控制（可在 BuildConfig 中配置）
    private var isDebugEnabled = true
    private var isPerformanceLoggingEnabled = true
    
    /**
     * 设置是否启用调试日志
     */
    fun setDebugEnabled(enabled: Boolean) {
        isDebugEnabled = enabled
    }
    
    /**
     * 设置是否启用性能日志
     */
    fun setPerformanceLoggingEnabled(enabled: Boolean) {
        isPerformanceLoggingEnabled = enabled
    }
    
    /**
     * 调试日志
     * 
     * @param tag 标签
     * @param message 消息
     */
    fun d(tag: String, message: String) {
        if (isDebugEnabled) {
            Log.d("$TAG:$tag", message)
        }
    }
    
    /**
     * 信息日志
     * 
     * @param tag 标签
     * @param message 消息
     */
    fun i(tag: String, message: String) {
        Log.i("$TAG:$tag", message)
    }
    
    /**
     * 警告日志
     * 
     * @param tag 标签
     * @param message 消息
     */
    fun w(tag: String, message: String) {
        Log.w("$TAG:$tag", message)
    }
    
    /**
     * 警告日志（带异常）
     * 
     * @param tag 标签
     * @param message 消息
     * @param throwable 异常
     */
    fun w(tag: String, message: String, throwable: Throwable) {
        Log.w("$TAG:$tag", message, throwable)
    }
    
    /**
     * 错误日志
     * 
     * @param tag 标签
     * @param message 消息
     */
    fun e(tag: String, message: String) {
        Log.e("$TAG:$tag", message)
    }
    
    /**
     * 错误日志（带异常）
     * 
     * @param tag 标签
     * @param message 消息
     * @param throwable 异常
     */
    fun e(tag: String, message: String, throwable: Throwable) {
        Log.e("$TAG:$tag", message, throwable)
    }
    
    /**
     * 记录 MmdError
     * 
     * @param tag 标签
     * @param error MmdError 实例
     */
    fun logError(tag: String, error: MmdError) {
        val detailedMessage = ErrorHandler.getDetailedMessage(error)
        e(tag, detailedMessage)
        
        // 如果有原因，也记录原因
        error.cause?.let { cause ->
            e(tag, "错误原因", cause)
        }
    }
    
    /**
     * 性能监控 - 开始计时
     * 
     * @param tag 标签
     * @param operation 操作名称
     * @return 开始时间戳
     */
    fun startPerformanceLog(tag: String, operation: String): Long {
        if (isPerformanceLoggingEnabled) {
            d(tag, "[$operation] 开始")
        }
        return System.currentTimeMillis()
    }
    
    /**
     * 性能监控 - 结束计时
     * 
     * @param tag 标签
     * @param operation 操作名称
     * @param startTime 开始时间戳
     */
    fun endPerformanceLog(tag: String, operation: String, startTime: Long) {
        if (isPerformanceLoggingEnabled) {
            val duration = System.currentTimeMillis() - startTime
            i(tag, "[$operation] 完成，耗时: ${duration}ms")
            
            // 如果操作耗时过长，记录警告
            if (duration > 1000) {
                w(tag, "[$operation] 耗时较长: ${duration}ms")
            }
        }
    }
    
    /**
     * 记录内存使用情况
     * 
     * @param tag 标签
     */
    fun logMemoryUsage(tag: String) {
        if (isPerformanceLoggingEnabled) {
            val runtime = Runtime.getRuntime()
            val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024
            val maxMemory = runtime.maxMemory() / 1024 / 1024
            val totalMemory = runtime.totalMemory() / 1024 / 1024
            
            d(tag, "内存使用: ${usedMemory}MB / ${totalMemory}MB (最大: ${maxMemory}MB)")
            
            // 如果内存使用超过 80%，记录警告
            val usagePercent = (usedMemory.toFloat() / maxMemory.toFloat()) * 100
            if (usagePercent > 80) {
                w(tag, "内存使用率较高: ${usagePercent.toInt()}%")
            }
        }
    }
    
    /**
     * 记录帧率
     * 
     * @param tag 标签
     * @param fps 帧率
     */
    fun logFrameRate(tag: String, fps: Float) {
        if (isPerformanceLoggingEnabled) {
            d(tag, "帧率: ${fps.toInt()} FPS")
            
            // 如果帧率低于 30，记录警告
            if (fps < 30) {
                w(tag, "帧率较低: ${fps.toInt()} FPS")
            }
        }
    }
    
    /**
     * 记录关键操作
     * 
     * @param tag 标签
     * @param operation 操作名称
     * @param details 详细信息
     */
    fun logOperation(tag: String, operation: String, details: String = "") {
        val message = if (details.isNotEmpty()) {
            "[$operation] $details"
        } else {
            "[$operation]"
        }
        i(tag, message)
    }
    
    /**
     * 记录文件加载
     * 
     * @param tag 标签
     * @param fileName 文件名
     * @param fileSize 文件大小（字节）
     */
    fun logFileLoad(tag: String, fileName: String, fileSize: Long) {
        val sizeInMB = fileSize / 1024.0 / 1024.0
        i(tag, "加载文件: $fileName (大小: ${"%.2f".format(sizeInMB)}MB)")
    }
    
    /**
     * 记录模型信息
     * 
     * @param tag 标签
     * @param modelName 模型名称
     * @param vertexCount 顶点数量
     * @param faceCount 面数量
     * @param boneCount 骨骼数量
     */
    fun logModelInfo(
        tag: String,
        modelName: String,
        vertexCount: Int,
        faceCount: Int,
        boneCount: Int
    ) {
        i(tag, "模型信息: $modelName")
        d(tag, "  顶点数: $vertexCount")
        d(tag, "  面数: $faceCount")
        d(tag, "  骨骼数: $boneCount")
    }
    
    /**
     * 记录动作信息
     * 
     * @param tag 标签
     * @param motionName 动作名称
     * @param frameCount 帧数
     * @param duration 时长（秒）
     */
    fun logMotionInfo(
        tag: String,
        motionName: String,
        frameCount: Int,
        duration: Float
    ) {
        i(tag, "动作信息: $motionName")
        d(tag, "  帧数: $frameCount")
        d(tag, "  时长: ${"%.2f".format(duration)}秒")
    }
    
    /**
     * 记录 OpenGL 信息
     * 
     * @param tag 标签
     * @param version OpenGL 版本
     * @param renderer 渲染器名称
     * @param vendor 供应商
     */
    fun logOpenGLInfo(
        tag: String,
        version: String,
        renderer: String,
        vendor: String
    ) {
        i(tag, "OpenGL 信息:")
        d(tag, "  版本: $version")
        d(tag, "  渲染器: $renderer")
        d(tag, "  供应商: $vendor")
    }
}

/**
 * 性能计时器
 * 
 * 用于测量代码块的执行时间。
 * 
 * 使用示例：
 * ```
 * PerformanceTimer.measure("MyTag", "加载模型") {
 *     // 执行耗时操作
 * }
 * ```
 */
object PerformanceTimer {
    
    /**
     * 测量代码块执行时间
     * 
     * @param tag 标签
     * @param operation 操作名称
     * @param block 要执行的代码块
     * @return 代码块的返回值
     */
    inline fun <T> measure(tag: String, operation: String, block: () -> T): T {
        val startTime = Logger.startPerformanceLog(tag, operation)
        try {
            return block()
        } finally {
            Logger.endPerformanceLog(tag, operation, startTime)
        }
    }
    
    /**
     * 测量挂起函数执行时间
     * 
     * @param tag 标签
     * @param operation 操作名称
     * @param block 要执行的挂起函数
     * @return 挂起函数的返回值
     */
    suspend inline fun <T> measureSuspend(
        tag: String,
        operation: String,
        crossinline block: suspend () -> T
    ): T {
        val startTime = Logger.startPerformanceLog(tag, operation)
        try {
            return block()
        } finally {
            Logger.endPerformanceLog(tag, operation, startTime)
        }
    }
}

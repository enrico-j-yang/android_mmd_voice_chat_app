package com.mmdviewer.app.ui.view

import android.webkit.JavascriptInterface
import com.mmdviewer.app.util.Logger

/**
 * JavaScript Bridge
 * 提供 JavaScript 调用 Android 的接口
 * 
 * JavaScript 端通过 window.AndroidBridge 访问这些方法
 */
class JavaScriptBridge(
    private val callback: Callback
) {

    companion object {
        private const val TAG = "JavaScriptBridge"
        const val BRIDGE_NAME = "AndroidBridge"
    }

    /**
     * Bridge 回调接口
     * 定义 JavaScript 可以触发的事件
     */
    interface Callback {
        /**
         * Viewer 初始化完成
         */
        fun onViewerInitialized(data: String)

        /**
         * 模型加载完成
         */
        fun onModelLoaded(modelName: String)

        /**
         * 动作加载完成
         */
        fun onMotionLoaded(motionName: String)

        /**
         * 动画状态改变
         * @param state "playing", "paused", "stopped"
         */
        fun onAnimationStateChanged(state: String)

        /**
         * 相机重置完成
         */
        fun onCameraReset(result: String)

        /**
         * 发生错误
         */
        fun onError(errorMessage: String)
    }

    /**
     * Viewer 初始化完成回调
     * JavaScript: window.AndroidBridge.onViewerInitialized(data)
     */
    @JavascriptInterface
    fun onViewerInitialized(data: String) {
        Logger.d(TAG, "onViewerInitialized: $data")
        callback.onViewerInitialized(data)
    }

    /**
     * 模型加载完成回调
     * JavaScript: window.AndroidBridge.onModelLoaded(modelName)
     */
    @JavascriptInterface
    fun onModelLoaded(modelName: String) {
        Logger.d(TAG, "onModelLoaded: $modelName")
        callback.onModelLoaded(modelName)
    }

    /**
     * 动作加载完成回调
     * JavaScript: window.AndroidBridge.onMotionLoaded(motionName)
     */
    @JavascriptInterface
    fun onMotionLoaded(motionName: String) {
        Logger.d(TAG, "onMotionLoaded: $motionName")
        callback.onMotionLoaded(motionName)
    }

    /**
     * 动画状态改变回调
     * JavaScript: window.AndroidBridge.onAnimationStateChanged(state)
     */
    @JavascriptInterface
    fun onAnimationStateChanged(state: String) {
        Logger.d(TAG, "onAnimationStateChanged: $state")
        callback.onAnimationStateChanged(state)
    }

    /**
     * 相机重置完成回调
     * JavaScript: window.AndroidBridge.onCameraReset(result)
     */
    @JavascriptInterface
    fun onCameraReset(result: String) {
        Logger.d(TAG, "onCameraReset: $result")
        callback.onCameraReset(result)
    }

    /**
     * 错误回调
     * JavaScript: window.AndroidBridge.onError(errorMessage)
     */
    @JavascriptInterface
    fun onError(errorMessage: String) {
        Logger.e(TAG, "JavaScript Error: $errorMessage")
        callback.onError(errorMessage)
    }

    /**
     * 日志回调（用于调试）
     * JavaScript: window.AndroidBridge.log(message)
     */
    @JavascriptInterface
    fun log(message: String) {
        Logger.d(TAG, "[JS Log] $message")
    }
}

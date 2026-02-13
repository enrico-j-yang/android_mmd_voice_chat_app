package com.mmdviewer.app.ui.view

import com.mmdviewer.app.util.Logger

/**
 * MMD WebView 辅助类
 * 提供便捷的方法来调用 JavaScript 层的 MMD Viewer 功能
 */
class MmdWebViewHelper(
    private val webView: MmdWebView
) {

    companion object {
        private const val TAG = "MmdWebViewHelper"
    }

    /**
     * 加载模型
     * 
     * @param modelUri 模型文件的 file:// URI
     * @param callback 加载结果回调（可选）
     */
    fun loadModel(modelUri: String, callback: ((String?) -> Unit)? = null) {
        Logger.d(TAG, "加载模型: $modelUri")
        webView.callJavaScriptFunction(
            "window.mmdViewer.loadModel",
            modelUri,
            callback = callback
        )
    }

    /**
     * 加载动作
     * 
     * @param motionUri 动作文件的 file:// URI
     * @param callback 加载结果回调（可选）
     */
    fun loadMotion(motionUri: String, callback: ((String?) -> Unit)? = null) {
        Logger.d(TAG, "加载动作: $motionUri")
        webView.callJavaScriptFunction(
            "window.mmdViewer.loadMotion",
            motionUri,
            callback = callback
        )
    }

    /**
     * 播放动画
     */
    fun play() {
        Logger.d(TAG, "播放动画")
        webView.callJavaScriptFunction("window.mmdViewer.play")
    }

    /**
     * 暂停动画
     */
    fun pause() {
        Logger.d(TAG, "暂停动画")
        webView.callJavaScriptFunction("window.mmdViewer.pause")
    }

    /**
     * 停止动画
     */
    fun stop() {
        Logger.d(TAG, "停止动画")
        webView.callJavaScriptFunction("window.mmdViewer.stop")
    }

    /**
     * 重置相机
     */
    fun resetCamera() {
        Logger.d(TAG, "重置相机")
        webView.callJavaScriptFunction("window.mmdViewer.resetCamera")
    }

    /**
     * 设置相机位置
     * 
     * @param x X 坐标
     * @param y Y 坐标
     * @param z Z 坐标
     */
    fun setCameraPosition(x: Float, y: Float, z: Float) {
        Logger.d(TAG, "设置相机位置: ($x, $y, $z)")
        webView.callJavaScriptFunction(
            "window.mmdViewer.setCameraPosition",
            x, y, z
        )
    }

    /**
     * 设置相机目标
     * 
     * @param x X 坐标
     * @param y Y 坐标
     * @param z Z 坐标
     */
    fun setCameraTarget(x: Float, y: Float, z: Float) {
        Logger.d(TAG, "设置相机目标: ($x, $y, $z)")
        webView.callJavaScriptFunction(
            "window.mmdViewer.setCameraTarget",
            x, y, z
        )
    }

    /**
     * 设置缩放限制
     * 
     * @param min 最小距离
     * @param max 最大距离
     */
    fun setZoomLimits(min: Float, max: Float) {
        Logger.d(TAG, "设置缩放限制: min=$min, max=$max")
        webView.callJavaScriptFunction(
            "window.mmdViewer.setZoomLimits",
            min, max
        )
    }

    /**
     * 获取相机信息
     * 
     * @param callback 回调函数，返回 JSON 格式的相机信息
     */
    fun getCameraInfo(callback: (String?) -> Unit) {
        Logger.d(TAG, "获取相机信息")
        webView.callJavaScriptFunction(
            "JSON.stringify(window.mmdViewer.getCameraInfo())",
            callback = callback
        )
    }

    /**
     * 检查是否正在播放
     * 
     * @param callback 回调函数，返回 "true" 或 "false"
     */
    fun isPlaying(callback: (String?) -> Unit) {
        webView.callJavaScriptFunction(
            "window.mmdViewer.isPlaying()",
            callback = callback
        )
    }

    /**
     * 执行自定义 JavaScript 代码
     * 
     * @param script JavaScript 代码
     * @param callback 执行结果回调（可选）
     */
    fun executeCustomScript(script: String, callback: ((String?) -> Unit)? = null) {
        Logger.d(TAG, "执行自定义脚本: $script")
        webView.executeJavaScript(script, callback)
    }
}

package com.mmdviewer.app.ui.view

import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.mmdviewer.app.util.Logger

/**
 * MMD WebView 管理器
 * 负责 WebView 的创建、配置和生命周期管理
 * 
 * 使用方式：
 * ```kotlin
 * val manager = MmdWebViewManager(context, lifecycle)
 * manager.initialize(bridgeCallback)
 * val webView = manager.getWebView()
 * ```
 */
class MmdWebViewManager(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner
) : DefaultLifecycleObserver {

    companion object {
        private const val TAG = "MmdWebViewManager"
    }

    private var webView: MmdWebView? = null
    private var helper: MmdWebViewHelper? = null
    private var bridge: JavaScriptBridge? = null
    private var isInitialized = false

    init {
        // 注册生命周期观察者
        lifecycleOwner.lifecycle.addObserver(this)
        Logger.d(TAG, "MmdWebViewManager 创建")
    }

    /**
     * 初始化 WebView
     * 
     * @param bridgeCallback JavaScript Bridge 回调
     * @return 初始化是否成功
     */
    fun initialize(bridgeCallback: JavaScriptBridge.Callback): Boolean {
        if (isInitialized) {
            Logger.w(TAG, "WebView 已经初始化")
            return true
        }

        return try {
            Logger.d(TAG, "初始化 WebView")

            // 创建 WebView
            webView = MmdWebView(context).apply {
                // 设置页面加载监听器
                setOnPageLoadListener(object : MmdWebView.OnPageLoadListener {
                    override fun onPageStarted() {
                        Logger.d(TAG, "页面开始加载")
                    }

                    override fun onPageFinished() {
                        Logger.d(TAG, "页面加载完成")
                    }

                    override fun onPageError(errorCode: Int, description: String) {
                        Logger.e(TAG, "页面加载错误: $errorCode - $description")
                        bridgeCallback.onError("页面加载失败: $description")
                    }
                })
            }

            // 创建 JavaScript Bridge
            bridge = JavaScriptBridge(bridgeCallback)

            // 注册 Bridge 到 WebView
            webView?.addJavascriptInterface(bridge!!, JavaScriptBridge.BRIDGE_NAME)

            // 创建辅助类
            helper = MmdWebViewHelper(webView!!)

            // 加载页面
            webView?.loadMmdViewer()

            isInitialized = true
            Logger.d(TAG, "WebView 初始化成功")
            true

        } catch (e: Exception) {
            Logger.e(TAG, "WebView 初始化失败", e)
            false
        }
    }

    /**
     * 获取 WebView 实例
     */
    fun getWebView(): MmdWebView? = webView

    /**
     * 获取辅助类实例
     */
    fun getHelper(): MmdWebViewHelper? = helper

    /**
     * 检查是否已初始化
     */
    fun isInitialized(): Boolean = isInitialized

    /**
     * 重新加载页面
     */
    fun reload() {
        Logger.d(TAG, "重新加载页面")
        webView?.reload()
    }

    /**
     * 清理资源
     */
    private fun cleanup() {
        Logger.d(TAG, "清理 WebView 资源")

        webView?.onDestroy()
        webView = null
        helper = null
        bridge = null
        isInitialized = false
    }

    // ========== 生命周期回调 ==========

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        Logger.d(TAG, "onResume")
        webView?.onResume()
    }

    override fun onPause(owner: LifecycleOwner) {
        super.onPause(owner)
        Logger.d(TAG, "onPause")
        webView?.onPause()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        Logger.d(TAG, "onDestroy")
        cleanup()
        lifecycleOwner.lifecycle.removeObserver(this)
    }
}

package com.mmdviewer.app.ui.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.mmdviewer.app.util.Logger

/**
 * MMD WebView
 * 自定义 WebView 用于加载和显示 Three.js MMD 渲染器
 * 
 * 功能：
 * - 加载本地 HTML 文件（assets/web/index.html）
 * - 启用 JavaScript 和 WebGL
 * - 配置文件访问权限
 * - 处理页面加载事件
 */
class MmdWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WebView(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "MmdWebView"
        private const val WEB_PAGE_URL = "file:///android_asset/web/index.html"
    }

    /**
     * 页面加载监听器
     */
    interface OnPageLoadListener {
        fun onPageStarted()
        fun onPageFinished()
        fun onPageError(errorCode: Int, description: String)
    }

    private var pageLoadListener: OnPageLoadListener? = null

    init {
        configureWebView()
        setupWebViewClient()
        setupWebChromeClient()
    }

    /**
     * 配置 WebView 设置
     */
    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        settings.apply {
            // 启用 JavaScript（必需）
            javaScriptEnabled = true
            
            // 启用 DOM Storage（Three.js 需要）
            domStorageEnabled = true
            
            // 允许文件访问（加载本地模型文件）
            allowFileAccess = true
            allowContentAccess = true
            
            // 允许混合内容（如果需要从 HTTP 加载资源）
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            
            // 启用硬件加速（提升 WebGL 性能）
            setRenderPriority(WebSettings.RenderPriority.HIGH)
            
            // 缓存设置
            cacheMode = WebSettings.LOAD_DEFAULT
            
            // 支持缩放（可选）
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            
            // 其他设置
            loadWithOverviewMode = true
            useWideViewPort = true
            
            // 启用数据库（可选）
            databaseEnabled = true
            
            // 媒体播放（如果需要）
            mediaPlaybackRequiresUserGesture = false
        }
        
        // 启用调试模式（开发时）
        setWebContentsDebuggingEnabled(true)
        
        Logger.d(TAG, "WebView 配置完成")
    }

    /**
     * 设置 WebViewClient
     * 处理页面加载事件
     */
    private fun setupWebViewClient() {
        webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                Logger.d(TAG, "页面开始加载: $url")
                pageLoadListener?.onPageStarted()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                Logger.d(TAG, "页面加载完成: $url")
                pageLoadListener?.onPageFinished()
            }

            override fun onReceivedError(
                view: WebView?,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                Logger.e(TAG, "页面加载错误: $errorCode - $description")
                pageLoadListener?.onPageError(errorCode, description ?: "Unknown error")
            }
        }
    }

    /**
     * 设置 WebChromeClient
     * 处理 JavaScript 控制台消息
     */
    private fun setupWebChromeClient() {
        webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                consoleMessage?.let {
                    val message = "[JS] ${it.message()} (${it.sourceId()}:${it.lineNumber()})"
                    when (it.messageLevel()) {
                        ConsoleMessage.MessageLevel.ERROR -> Logger.e(TAG, message)
                        ConsoleMessage.MessageLevel.WARNING -> Logger.w(TAG, message)
                        else -> Logger.d(TAG, message)
                    }
                }
                return true
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                if (newProgress % 20 == 0) { // 每 20% 记录一次
                    Logger.d(TAG, "页面加载进度: $newProgress%")
                }
            }
        }
    }

    /**
     * 加载 MMD Viewer 页面
     */
    fun loadMmdViewer() {
        Logger.d(TAG, "加载 MMD Viewer 页面: $WEB_PAGE_URL")
        loadUrl(WEB_PAGE_URL)
    }

    /**
     * 设置页面加载监听器
     */
    fun setOnPageLoadListener(listener: OnPageLoadListener?) {
        this.pageLoadListener = listener
    }

    /**
     * 执行 JavaScript 代码
     * 
     * @param script JavaScript 代码
     * @param callback 执行结果回调（可选）
     */
    fun executeJavaScript(script: String, callback: ((String?) -> Unit)? = null) {
        post {
            evaluateJavascript(script) { result ->
                Logger.d(TAG, "JavaScript 执行结果: $result")
                callback?.invoke(result)
            }
        }
    }

    /**
     * 调用 JavaScript 函数
     * 
     * @param functionName 函数名
     * @param args 参数列表
     * @param callback 执行结果回调（可选）
     */
    fun callJavaScriptFunction(
        functionName: String,
        vararg args: Any,
        callback: ((String?) -> Unit)? = null
    ) {
        val argsString = args.joinToString(", ") { arg ->
            when (arg) {
                is String -> "'${arg.replace("'", "\\'")}'"
                is Number -> arg.toString()
                is Boolean -> arg.toString()
                else -> "'$arg'"
            }
        }
        
        val script = "$functionName($argsString)"
        executeJavaScript(script, callback)
    }

    /**
     * 生命周期：onResume
     */
    fun onResume() {
        Logger.d(TAG, "WebView onResume")
        resumeTimers()
    }

    /**
     * 生命周期：onPause
     */
    fun onPause() {
        Logger.d(TAG, "WebView onPause")
        pauseTimers()
    }

    /**
     * 生命周期：onDestroy
     */
    fun onDestroy() {
        Logger.d(TAG, "WebView onDestroy")
        
        // 停止加载
        stopLoading()
        
        // 清理
        removeAllViews()
        clearHistory()
        clearCache(true)
        
        // 销毁
        destroy()
    }
}

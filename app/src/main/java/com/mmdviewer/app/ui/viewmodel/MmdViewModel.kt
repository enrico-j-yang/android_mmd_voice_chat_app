package com.mmdviewer.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.domain.usecase.ExtractZipContentUseCase
import com.mmdviewer.app.domain.usecase.PrepareWebAssetsUseCase
import com.mmdviewer.app.ui.view.MmdWebViewHelper
import com.mmdviewer.app.util.ErrorHandler
import com.mmdviewer.app.util.Logger
import com.mmdviewer.app.util.MmdError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * MMD ViewModel
 * 管理应用状态和协调各个用例
 * 
 * 适用于 WebView 架构：
 * - 管理 ZIP 文件解压和文件选择
 * - 协调 WebView 和 JavaScript 交互
 * - 处理模型和动作加载
 * - 管理动画播放状态
 */
@HiltViewModel
class MmdViewModel @Inject constructor(
    private val extractZipContentUseCase: ExtractZipContentUseCase,
    private val prepareWebAssetsUseCase: PrepareWebAssetsUseCase
) : ViewModel() {

    companion object {
        private const val TAG = "MmdViewModel"
    }

    // ========== 状态管理 ==========

    private val _uiState = MutableStateFlow(MmdUiState())
    val uiState: StateFlow<MmdUiState> = _uiState.asStateFlow()

    // WebView 辅助类（在 WebView 初始化后设置）
    private var webViewHelper: MmdWebViewHelper? = null

    // ========== 初始化 ==========

    /**
     * 设置 WebView 辅助类
     * 在 WebView 初始化完成后调用
     */
    fun setupWebView(helper: MmdWebViewHelper) {
        Logger.d(TAG, "设置 WebView 辅助类")
        this.webViewHelper = helper
    }

    /**
     * WebView 初始化完成回调
     */
    fun onViewerInitialized() {
        Logger.d(TAG, "Viewer 初始化完成")
        _uiState.update { it.copy(isWebViewReady = true) }
    }

    // ========== ZIP 文件处理 ==========

    /**
     * 用户选择 ZIP 文件
     */
    fun onZipFileSelected(uri: Uri) {
        Logger.d(TAG, "用户选择 ZIP 文件: $uri")
        
        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    isLoading = true,
                    error = null,
                    loadingProgress = 0f
                )
            }
            
            try {
                // 提取 ZIP 内容
                val result = extractZipContentUseCase(uri)
                
                if (result.isFailure) {
                    val error = result.exceptionOrNull() as? MmdError
                    handleError(error ?: MmdError.Unknown("ZIP 文件提取失败"))
                    return@launch
                }
                
                val zipContent = result.getOrThrow()
                Logger.d(TAG, "ZIP 文件提取成功: ${zipContent.pmxFiles.size} 个模型, ${zipContent.vmdFiles.size} 个动作")
                
                // 更新状态为文件选择
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        screenState = ScreenState.FileSelection(zipContent),
                        loadingProgress = 1f
                    )
                }
                
            } catch (e: Exception) {
                Logger.e(TAG, "处理 ZIP 文件时发生错误", e)
                handleError(MmdError.Unknown("处理 ZIP 文件失败: ${e.message}", e))
            }
        }
    }

    /**
     * 取消文件选择，返回初始界面
     */
    fun cancelFileSelection() {
        Logger.d(TAG, "取消文件选择")
        
        // 清理当前的 ZipContent
        val currentState = _uiState.value.screenState
        if (currentState is ScreenState.FileSelection) {
            currentState.zipContent.cleanup()
        }
        
        _uiState.update { 
            it.copy(
                screenState = ScreenState.Initial,
                error = null
            )
        }
    }

    /**
     * 从查看界面切换到文件选择
     */
    fun switchZipFile() {
        Logger.d(TAG, "切换 ZIP 文件")
        
        // 停止当前动画
        webViewHelper?.stop()
        
        // 返回初始界面
        _uiState.update { 
            it.copy(
                screenState = ScreenState.Initial,
                currentModelPath = null,
                currentMotionPath = null,
                currentModelName = null,
                currentMotionName = null,
                isPlaying = false
            )
        }
    }

    // ========== 文件选择确认 ==========

    /**
     * 确认文件选择并加载模型和动作
     */
    fun confirmFileSelection(pmxFile: String?, vmdFile: String?) {
        Logger.d(TAG, "确认文件选择: 模型=$pmxFile, 动作=$vmdFile")
        
        val currentState = _uiState.value.screenState
        if (currentState !is ScreenState.FileSelection) {
            Logger.w(TAG, "当前不在文件选择状态")
            return
        }
        
        val zipContent = currentState.zipContent
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                // 比较文件路径，判断是否需要重新加载
                val needLoadModel = pmxFile != null && pmxFile != _uiState.value.currentModelPath
                val needLoadMotion = vmdFile != null && vmdFile != _uiState.value.currentMotionPath
                
                if (!needLoadModel && !needLoadMotion) {
                    Logger.d(TAG, "文件未改变，直接切换到查看界面")
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            screenState = ScreenState.Viewer
                        )
                    }
                    return@launch
                }
                
                // 准备 WebView 资源
                val assetsResult = prepareWebAssetsUseCase(
                    zipContent = zipContent,
                    pmxFile = pmxFile,
                    vmdFile = vmdFile
                )
                
                if (assetsResult.isFailure) {
                    val error = assetsResult.exceptionOrNull() as? MmdError
                    handleError(error ?: MmdError.Unknown("准备资源失败"))
                    return@launch
                }
                
                val webAssets = assetsResult.getOrThrow()
                Logger.d(TAG, "WebView 资源准备完成")
                
                // 加载模型和动作
                loadModelAndMotion(
                    modelUri = webAssets.modelUri,
                    motionUri = webAssets.motionUri,
                    pmxFile = pmxFile,
                    vmdFile = vmdFile
                )
                
            } catch (e: Exception) {
                Logger.e(TAG, "确认文件选择时发生错误", e)
                handleError(MmdError.Unknown("加载失败: ${e.message}", e))
            }
        }
    }

    /**
     * 加载模型和动作到 WebView
     */
    private fun loadModelAndMotion(
        modelUri: String,
        motionUri: String?,
        pmxFile: String?,
        vmdFile: String?
    ) {
        Logger.d(TAG, "加载模型和动作到 WebView")
        
        if (webViewHelper == null) {
            Logger.e(TAG, "WebView 辅助类未设置")
            handleError(MmdError.WebViewError("WebView 未初始化"))
            return
        }
        
        // 加载模型
        webViewHelper?.loadModel(modelUri) { result ->
            Logger.d(TAG, "模型加载回调: $result")
        }
        
        // 更新状态
        _uiState.update { 
            it.copy(
                currentModelPath = pmxFile,
                currentModelName = pmxFile?.substringAfterLast('/'),
                screenState = ScreenState.Viewer
            )
        }
        
        // 加载动作（如果有）
        if (!motionUri.isNullOrEmpty()) {
            webViewHelper?.loadMotion(motionUri) { result ->
                Logger.d(TAG, "动作加载回调: $result")
            }
            
            _uiState.update { 
                it.copy(
                    currentMotionPath = vmdFile,
                    currentMotionName = vmdFile?.substringAfterLast('/')
                )
            }
        }
    }

    // ========== JavaScript 回调处理 ==========

    /**
     * 模型加载完成回调
     */
    fun onModelLoaded(modelName: String) {
        Logger.d(TAG, "模型加载完成: $modelName")
        _uiState.update { 
            it.copy(
                isLoading = false,
                currentModelName = modelName
            )
        }
    }

    /**
     * 动作加载完成回调
     */
    fun onMotionLoaded(motionName: String) {
        Logger.d(TAG, "动作加载完成: $motionName")
        _uiState.update { 
            it.copy(
                currentMotionName = motionName,
                isPlaying = true  // 动作加载后自动播放
            )
        }
    }

    /**
     * 动画状态改变回调
     */
    fun onAnimationStateChanged(state: String) {
        Logger.d(TAG, "动画状态改变: $state")
        _uiState.update { 
            it.copy(
                isPlaying = state == "playing"
            )
        }
    }

    /**
     * JavaScript 错误回调
     */
    fun onJavaScriptError(errorMessage: String) {
        Logger.e(TAG, "JavaScript 错误: $errorMessage")
        handleError(MmdError.JavaScriptError(errorMessage))
    }

    // ========== 动画控制 ==========

    /**
     * 播放动画
     */
    fun playAnimation() {
        Logger.d(TAG, "播放动画")
        webViewHelper?.play()
        _uiState.update { it.copy(isPlaying = true) }
    }

    /**
     * 暂停动画
     */
    fun pauseAnimation() {
        Logger.d(TAG, "暂停动画")
        webViewHelper?.pause()
        _uiState.update { it.copy(isPlaying = false) }
    }

    /**
     * 停止动画
     */
    fun stopAnimation() {
        Logger.d(TAG, "停止动画")
        webViewHelper?.stop()
        _uiState.update { it.copy(isPlaying = false) }
    }

    // ========== 相机控制 ==========

    /**
     * 重置相机
     */
    fun resetCamera() {
        Logger.d(TAG, "重置相机")
        webViewHelper?.resetCamera()
    }

    // ========== 错误处理 ==========

    /**
     * 处理错误
     */
    private fun handleError(error: MmdError) {
        Logger.e(TAG, "错误: ${error.message}")
        
        val userMessage = ErrorHandler.getUserFriendlyMessage(error)
        val suggestion = ErrorHandler.getRecoverySuggestion(error)
        
        _uiState.update { 
            it.copy(
                isLoading = false,
                error = userMessage,
                errorSuggestion = suggestion
            )
        }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        _uiState.update { 
            it.copy(
                error = null,
                errorSuggestion = null
            )
        }
    }

    // ========== 清理 ==========

    override fun onCleared() {
        super.onCleared()
        Logger.d(TAG, "ViewModel 清理")
        
        // 清理 ZipContent
        val currentState = _uiState.value.screenState
        if (currentState is ScreenState.FileSelection) {
            currentState.zipContent.cleanup()
        }
    }
}

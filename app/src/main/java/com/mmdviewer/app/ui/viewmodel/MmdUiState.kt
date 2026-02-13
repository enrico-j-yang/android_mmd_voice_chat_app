package com.mmdviewer.app.ui.viewmodel

import com.mmdviewer.app.data.model.ZipContent

/**
 * MMD UI 状态
 * 
 * @property screenState 当前屏幕状态
 * @property isLoading 是否正在加载
 * @property isWebViewReady WebView 是否已准备好
 * @property currentModelPath 当前模型文件路径
 * @property currentMotionPath 当前动作文件路径
 * @property currentModelName 当前模型名称
 * @property currentMotionName 当前动作名称
 * @property isPlaying 是否正在播放动画
 * @property error 错误消息
 * @property errorSuggestion 错误恢复建议
 * @property loadingProgress 加载进度 (0.0 - 1.0)
 */
data class MmdUiState(
    val screenState: ScreenState = ScreenState.Initial,
    val isLoading: Boolean = false,
    val isWebViewReady: Boolean = false,
    val currentModelPath: String? = null,
    val currentMotionPath: String? = null,
    val currentModelName: String? = null,
    val currentMotionName: String? = null,
    val isPlaying: Boolean = false,
    val error: String? = null,
    val errorSuggestion: String? = null,
    val loadingProgress: Float = 0f
)

/**
 * 屏幕状态
 * 定义应用的三个主要界面状态
 */
sealed class ScreenState {
    /**
     * 初始状态
     * 显示"选择 ZIP 文件"按钮
     */
    object Initial : ScreenState()
    
    /**
     * 文件选择状态
     * 显示 PMX 和 VMD 文件列表供用户选择
     * 
     * @property zipContent ZIP 文件内容
     */
    data class FileSelection(
        val zipContent: ZipContent
    ) : ScreenState()
    
    /**
     * 查看器状态
     * 全屏显示 3D 模型和控制菜单
     */
    object Viewer : ScreenState()
}

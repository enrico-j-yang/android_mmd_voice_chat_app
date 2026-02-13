package com.mmdviewer.app.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mmdviewer.app.ui.view.JavaScriptBridge
import com.mmdviewer.app.ui.view.MmdWebView
import com.mmdviewer.app.ui.view.MmdWebViewManager
import com.mmdviewer.app.ui.viewmodel.MmdViewModel

/**
 * 查看器界面
 * 全屏显示 WebView 和控制菜单
 */
@Composable
fun ViewerScreen(
    viewModel: MmdViewModel,
    onSwitchZipFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var webViewManager by remember { mutableStateOf<MmdWebViewManager?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    
    // 初始化 WebView
    DisposableEffect(Unit) {
        val manager = MmdWebViewManager(context, lifecycleOwner)
        
        // 初始化 WebView 和 JavaScript Bridge
        manager.initialize(object : JavaScriptBridge.Callback {
            override fun onViewerInitialized(data: String) {
                viewModel.onViewerInitialized()
                manager.getHelper()?.let { helper ->
                    viewModel.setupWebView(helper)
                }
            }
            
            override fun onModelLoaded(modelName: String) {
                viewModel.onModelLoaded(modelName)
            }
            
            override fun onMotionLoaded(motionName: String) {
                viewModel.onMotionLoaded(motionName)
            }
            
            override fun onAnimationStateChanged(state: String) {
                viewModel.onAnimationStateChanged(state)
            }
            
            override fun onCameraReset(result: String) {
                // 相机重置完成
            }
            
            override fun onError(errorMessage: String) {
                viewModel.onJavaScriptError(errorMessage)
            }
        })
        
        webViewManager = manager
        
        onDispose {
            // 清理会自动通过生命周期管理
        }
    }
    
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // WebView
        webViewManager?.getWebView()?.let { webView ->
            AndroidView(
                factory = { webView },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // 菜单按钮
        IconButton(
            onClick = { showMenu = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "菜单"
            )
        }
        
        // 下拉菜单
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("切换 ZIP 文件") },
                onClick = {
                    showMenu = false
                    onSwitchZipFile()
                }
            )
            
            DropdownMenuItem(
                text = { Text(if (viewModel.uiState.value.isPlaying) "暂停动画" else "播放动画") },
                onClick = {
                    showMenu = false
                    if (viewModel.uiState.value.isPlaying) {
                        viewModel.pauseAnimation()
                    } else {
                        viewModel.playAnimation()
                    }
                }
            )
            
            DropdownMenuItem(
                text = { Text("停止动画") },
                onClick = {
                    showMenu = false
                    viewModel.stopAnimation()
                }
            )
            
            DropdownMenuItem(
                text = { Text("重置相机") },
                onClick = {
                    showMenu = false
                    viewModel.resetCamera()
                }
            )
        }
    }
}

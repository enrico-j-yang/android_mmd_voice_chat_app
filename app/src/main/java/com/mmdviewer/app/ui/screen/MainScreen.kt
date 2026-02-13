package com.mmdviewer.app.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.mmdviewer.app.ui.viewmodel.MmdViewModel
import com.mmdviewer.app.ui.viewmodel.ScreenState

/**
 * 主界面
 * 根据应用状态显示不同的子界面
 */
@Composable
fun MainScreen(
    viewModel: MmdViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // 文件选择器
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onZipFileSelected(it) }
    }
    
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 根据状态显示不同的界面
            when (val state = uiState.screenState) {
                is ScreenState.Initial -> {
                    InitialScreen(
                        onSelectZipFile = {
                            filePickerLauncher.launch("application/zip")
                        }
                    )
                }
                
                is ScreenState.FileSelection -> {
                    FileSelectionScreen(
                        zipContent = state.zipContent,
                        onConfirm = { pmxFile, vmdFile ->
                            viewModel.confirmFileSelection(pmxFile, vmdFile)
                        },
                        onCancel = {
                            viewModel.cancelFileSelection()
                        }
                    )
                }
                
                is ScreenState.Viewer -> {
                    ViewerScreen(
                        viewModel = viewModel,
                        onSwitchZipFile = {
                            viewModel.switchZipFile()
                        }
                    )
                }
            }
            
            // 加载指示器
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            // 错误提示
            uiState.error?.let { error ->
                ErrorDialog(
                    message = error,
                    suggestion = uiState.errorSuggestion,
                    onDismiss = { viewModel.clearError() }
                )
            }
        }
    }
}

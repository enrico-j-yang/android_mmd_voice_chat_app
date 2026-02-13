package com.mmdviewer.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mmdviewer.app.ui.screen.MainScreen
import com.mmdviewer.app.ui.theme.MmdViewerTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity for MMD Viewer application
 * Entry point for the app UI
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 移除 enableEdgeToEdge() 以避免内容被系统栏遮挡
        
        setContent {
            MmdViewerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

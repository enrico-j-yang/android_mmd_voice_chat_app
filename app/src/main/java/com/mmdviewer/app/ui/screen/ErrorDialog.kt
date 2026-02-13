package com.mmdviewer.app.ui.screen

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/**
 * 错误对话框
 * 显示错误消息和恢复建议
 */
@Composable
fun ErrorDialog(
    message: String,
    suggestion: String? = null,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("错误") },
        text = {
            Text(
                text = if (suggestion != null) {
                    "$message\n\n$suggestion"
                } else {
                    message
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("确定")
            }
        }
    )
}

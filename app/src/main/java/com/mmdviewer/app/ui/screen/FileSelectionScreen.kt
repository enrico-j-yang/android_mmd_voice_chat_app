package com.mmdviewer.app.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mmdviewer.app.data.model.ZipContent

/**
 * 文件选择界面
 * 使用 Tab 显示 PMX 和 VMD 文件列表
 */
@Composable
fun FileSelectionScreen(
    zipContent: ZipContent,
    onConfirm: (pmxFile: String?, vmdFile: String?) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPmxFile by remember { mutableStateOf<String?>(null) }
    var selectedVmdFile by remember { mutableStateOf<String?>(null) }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // 标题
        Text(
            text = "选择模型和动作",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )
        
        // Tab 标签页
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("模型 (${zipContent.pmxFiles.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("动作 (${zipContent.vmdFiles.size})") }
            )
        }
        
        // 文件列表
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> {
                    // PMX 文件列表
                    items(zipContent.pmxFiles) { file ->
                        FileListItem(
                            fileName = file,
                            isSelected = file == selectedPmxFile,
                            onClick = { selectedPmxFile = file }
                        )
                    }
                }
                1 -> {
                    // VMD 文件列表
                    items(zipContent.vmdFiles) { file ->
                        FileListItem(
                            fileName = file,
                            isSelected = file == selectedVmdFile,
                            onClick = { selectedVmdFile = file }
                        )
                    }
                }
            }
        }
        
        // 按钮区域
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("取消")
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Button(
                onClick = { onConfirm(selectedPmxFile, selectedVmdFile) },
                enabled = selectedPmxFile != null,
                modifier = Modifier.weight(1f)
            ) {
                Text("确认")
            }
        }
        
        // 提示信息
        if (selectedPmxFile == null) {
            Text(
                text = "请至少选择一个模型文件",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

/**
 * 文件列表项
 */
@Composable
private fun FileListItem(
    fileName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileName.substringAfterLast('/'),
                style = MaterialTheme.typography.bodyLarge
            )
            
            if (fileName.contains('/')) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = fileName.substringBeforeLast('/'),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

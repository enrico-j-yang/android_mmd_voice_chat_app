package com.mmdviewer.app.data.repository

import android.net.Uri
import com.mmdviewer.app.data.model.ZipContent
import java.io.File

/**
 * 文件系统访问接口
 * 提供文件读取和 ZIP 解压功能
 * 
 * 适用于 WebView 架构：将文件解压到本地目录，供 JavaScript 通过 file:// URI 访问
 */
interface FileRepository {
    
    /**
     * 读取并解压 ZIP 文件到应用私有目录
     * 
     * @param uri 文件 URI（通过 Storage Access Framework 获取）
     * @return ZipContent 包含解压后的文件信息，如果失败返回 Result.failure
     */
    suspend fun readZipFile(uri: Uri): Result<ZipContent>
    
    /**
     * 解压 ZIP 文件到指定目录
     * 
     * @param uri 文件 URI
     * @return 解压后的根目录，如果失败返回 Result.failure
     */
    suspend fun extractZipToPrivateDir(uri: Uri): Result<File>
    
    /**
     * 将文件复制到 WebView 可访问的目录
     * 
     * @param sourceFile 源文件
     * @param destDir 目标目录
     * @return 复制后的文件，如果失败返回 Result.failure
     */
    suspend fun copyFileToWebViewAccessible(sourceFile: File, destDir: File): Result<File>
}

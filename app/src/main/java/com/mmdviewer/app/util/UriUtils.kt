package com.mmdviewer.app.util

import android.net.Uri
import com.mmdviewer.app.data.model.WebAssets
import com.mmdviewer.app.data.model.ZipContent
import java.io.File

/**
 * URI 工具类
 * 用于生成 WebView 可访问的 file:// URI
 */
object UriUtils {
    
    /**
     * 将 File 转换为 file:// URI 字符串
     * 
     * @param file 文件对象
     * @return file:// URI 字符串
     */
    fun fileToUri(file: File): String {
        return Uri.fromFile(file).toString()
    }
    
    /**
     * 将文件路径转换为 file:// URI 字符串
     * 
     * @param path 文件路径
     * @return file:// URI 字符串
     */
    fun pathToUri(path: String): String {
        return fileToUri(File(path))
    }
    
    /**
     * 从 ZipContent 创建 WebAssets
     * 
     * @param zipContent ZIP 内容
     * @param pmxFile PMX 文件相对路径
     * @param vmdFile VMD 文件相对路径（可选）
     * @return WebAssets 对象
     */
    fun createWebAssets(
        zipContent: ZipContent,
        pmxFile: String,
        vmdFile: String? = null
    ): WebAssets {
        // 获取模型文件的完整路径
        val modelFile = zipContent.getFilePath(pmxFile)
        val modelUri = fileToUri(modelFile)
        
        // 获取动作文件的 URI（如果有）
        val motionUri = vmdFile?.let { 
            fileToUri(zipContent.getFilePath(it))
        }
        
        // 获取纹理基础目录的 URI
        val textureBaseDir = zipContent.getTextureBaseDir(pmxFile)
        val texturesBaseUri = fileToUri(textureBaseDir)
        
        return WebAssets(
            modelUri = modelUri,
            motionUri = motionUri,
            texturesBaseUri = texturesBaseUri
        )
    }
    
    /**
     * 验证 file:// URI 格式
     * 
     * @param uri URI 字符串
     * @return true 如果格式正确
     */
    fun isValidFileUri(uri: String): Boolean {
        return uri.startsWith("file://") && File(Uri.parse(uri).path ?: "").exists()
    }
    
    /**
     * 从 file:// URI 获取文件路径
     * 
     * @param uri file:// URI 字符串
     * @return 文件路径，如果 URI 无效返回 null
     */
    fun uriToPath(uri: String): String? {
        return try {
            Uri.parse(uri).path
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * 获取文件名（不含路径）
     * 
     * @param uri file:// URI 字符串
     * @return 文件名
     */
    fun getFileName(uri: String): String {
        return uri.substringAfterLast('/')
    }
    
    /**
     * 获取目录 URI（不含文件名）
     * 
     * @param uri file:// URI 字符串
     * @return 目录 URI
     */
    fun getDirectoryUri(uri: String): String {
        return uri.substringBeforeLast('/')
    }
}

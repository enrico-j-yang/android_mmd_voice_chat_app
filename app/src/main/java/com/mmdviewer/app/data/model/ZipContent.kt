package com.mmdviewer.app.data.model

import java.io.File

/**
 * ZIP 文件内容
 * 包含解压后的文件信息和分类
 * 
 * 用于 WebView 架构：文件解压到本地目录，JavaScript 通过 file:// URI 访问
 *
 * @property pmxFiles PMX/PMD 模型文件相对路径列表
 * @property vmdFiles VMD 动作文件相对路径列表
 * @property extractedDir 解压后的根目录
 */
data class ZipContent(
    val pmxFiles: List<String>,
    val vmdFiles: List<String>,
    val extractedDir: File
) {
    /**
     * 获取指定文件的完整路径
     */
    fun getFilePath(fileName: String): File {
        return File(extractedDir, fileName)
    }

    /**
     * 检查文件是否存在
     */
    fun fileExists(fileName: String): Boolean {
        return getFilePath(fileName).exists()
    }

    /**
     * 获取所有 PMX/PMD 文件的完整路径
     */
    fun getPmxFilePaths(): List<File> {
        return pmxFiles.map { getFilePath(it) }
    }

    /**
     * 获取所有 VMD 文件的完整路径
     */
    fun getVmdFilePaths(): List<File> {
        return vmdFiles.map { getFilePath(it) }
    }

    /**
     * 获取纹理文件所在目录（通常与模型文件在同一目录）
     */
    fun getTextureBaseDir(pmxFile: String): File {
        val modelFile = getFilePath(pmxFile)
        return modelFile.parentFile ?: extractedDir
    }

    /**
     * 清理解压的临时文件
     */
    fun cleanup(): Boolean {
        return try {
            extractedDir.deleteRecursively()
            true
        } catch (e: Exception) {
            false
        }
    }
}

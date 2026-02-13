package com.mmdviewer.app.data.repository

import android.content.Context
import android.net.Uri
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.util.MmdError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream
import javax.inject.Inject

/**
 * FileRepository 实现
 * 使用 Storage Access Framework 访问文件系统
 * 将 ZIP 文件解压到应用私有目录供 WebView 访问
 */
class FileRepositoryImpl @Inject constructor(
    private val context: Context
) : FileRepository {

    companion object {
        private const val TAG = "FileRepositoryImpl"
        private const val TEMP_DIR_PREFIX = "mmd_temp"
        private const val MAX_FILE_SIZE = 100 * 1024 * 1024L // 100MB
    }

    /**
     * 读取并解压 ZIP 文件
     * 使用 IO 线程执行文件操作
     */
    override suspend fun readZipFile(uri: Uri): Result<ZipContent> = withContext(Dispatchers.IO) {
        try {
            // 解压 ZIP 文件到临时目录
            val extractedDir = extractZipToPrivateDir(uri).getOrThrow()
            
            // 识别文件类型
            val pmxFiles = mutableListOf<String>()
            val vmdFiles = mutableListOf<String>()
            
            extractedDir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    val relativePath = file.relativeTo(extractedDir).path
                    when {
                        file.name.endsWith(".pmx", ignoreCase = true) ||
                        file.name.endsWith(".pmd", ignoreCase = true) -> {
                            pmxFiles.add(relativePath)
                        }
                        file.name.endsWith(".vmd", ignoreCase = true) -> {
                            vmdFiles.add(relativePath)
                        }
                    }
                }
            }
            
            // 验证至少有一个模型文件
            if (pmxFiles.isEmpty()) {
                extractedDir.deleteRecursively()
                return@withContext Result.failure(
                    MmdError.InvalidFormat("ZIP 文件中未找到 PMX 或 PMD 模型文件")
                )
            }
            
            val zipContent = ZipContent(
                pmxFiles = pmxFiles.sorted(),
                vmdFiles = vmdFiles.sorted(),
                extractedDir = extractedDir
            )
            
            Result.success(zipContent)
            
        } catch (e: MmdError) {
            Result.failure(e)
        } catch (e: SecurityException) {
            Result.failure(MmdError.IOError("没有文件访问权限", e))
        } catch (e: Exception) {
            Result.failure(MmdError.ZipExtractionError("ZIP 文件解压失败: ${e.message}", e))
        }
    }

    /**
     * 解压 ZIP 文件到应用私有目录
     */
    override suspend fun extractZipToPrivateDir(uri: Uri): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 创建临时目录
            val timestamp = System.currentTimeMillis()
            val extractDir = File(context.filesDir, "$TEMP_DIR_PREFIX/$timestamp")
            
            if (!extractDir.mkdirs()) {
                return@withContext Result.failure(
                    MmdError.IOError("无法创建临时目录: ${extractDir.absolutePath}")
                )
            }
            
            // 打开输入流
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(
                    MmdError.FileNotFound("无法打开文件: $uri")
                )
            
            // 解压 ZIP 文件
            inputStream.use { input ->
                ZipInputStream(input).use { zipStream ->
                    var entry = zipStream.nextEntry
                    var totalSize = 0L
                    
                    while (entry != null) {
                        val entryName = entry.name
                        
                        // 防止路径遍历攻击
                        if (entryName.contains("..")) {
                            zipStream.closeEntry()
                            entry = zipStream.nextEntry
                            continue
                        }
                        
                        val file = File(extractDir, entryName)
                        
                        if (entry.isDirectory) {
                            // 创建目录
                            file.mkdirs()
                        } else {
                            // 创建文件
                            file.parentFile?.mkdirs()
                            
                            // 检查文件大小限制
                            totalSize += entry.size
                            if (totalSize > MAX_FILE_SIZE) {
                                extractDir.deleteRecursively()
                                return@withContext Result.failure(
                                    MmdError.InvalidFormat("ZIP 文件过大（超过 100MB）")
                                )
                            }
                            
                            // 写入文件
                            FileOutputStream(file).use { output ->
                                zipStream.copyTo(output)
                            }
                        }
                        
                        zipStream.closeEntry()
                        entry = zipStream.nextEntry
                    }
                }
            }
            
            Result.success(extractDir)
            
        } catch (e: MmdError) {
            Result.failure(e)
        } catch (e: SecurityException) {
            Result.failure(MmdError.IOError("没有文件访问权限", e))
        } catch (e: Exception) {
            Result.failure(MmdError.ZipExtractionError("ZIP 文件解压失败: ${e.message}", e))
        }
    }

    /**
     * 将文件复制到 WebView 可访问的目录
     * （在当前实现中，文件已经在应用私有目录，WebView 可以直接访问）
     */
    override suspend fun copyFileToWebViewAccessible(
        sourceFile: File,
        destDir: File
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            if (!sourceFile.exists()) {
                return@withContext Result.failure(
                    MmdError.FileNotFound("源文件不存在: ${sourceFile.absolutePath}")
                )
            }
            
            // 确保目标目录存在
            if (!destDir.exists()) {
                destDir.mkdirs()
            }
            
            // 复制文件
            val destFile = File(destDir, sourceFile.name)
            sourceFile.copyTo(destFile, overwrite = true)
            
            Result.success(destFile)
            
        } catch (e: Exception) {
            Result.failure(MmdError.IOError("文件复制失败: ${e.message}", e))
        }
    }
}

    /**
     * 生成 WebView 可访问的文件 URI
     * 
     * @param file 文件对象
     * @return file:// URI 字符串
     */
    fun generateFileUri(file: File): String {
        return android.net.Uri.fromFile(file).toString()
    }
    
    /**
     * 清理旧的临时文件
     * 删除超过指定时间的临时目录
     * 
     * @param maxAgeMillis 最大保留时间（毫秒），默认 24 小时
     * @return 清理的目录数量
     */
    suspend fun cleanupOldTempFiles(maxAgeMillis: Long = 24 * 60 * 60 * 1000): Int = withContext(Dispatchers.IO) {
        try {
            val tempBaseDir = File(context.filesDir, TEMP_DIR_PREFIX)
            if (!tempBaseDir.exists()) {
                return@withContext 0
            }
            
            val currentTime = System.currentTimeMillis()
            var cleanedCount = 0
            
            tempBaseDir.listFiles()?.forEach { dir ->
                if (dir.isDirectory) {
                    // 从目录名提取时间戳
                    val timestamp = dir.name.toLongOrNull()
                    if (timestamp != null && (currentTime - timestamp) > maxAgeMillis) {
                        if (dir.deleteRecursively()) {
                            cleanedCount++
                        }
                    }
                }
            }
            
            cleanedCount
        } catch (e: Exception) {
            0
        }
    }
}

package com.mmdviewer.app.data.source

import com.mmdviewer.app.data.model.ModelFormat
import com.mmdviewer.app.data.model.ZipContent
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import javax.inject.Inject

/**
 * ZIP 文件数据源
 * 负责解压和读取 ZIP 文件内容
 */
class ZipDataSource @Inject constructor() {

    companion object {
        // 最大文件大小：100MB
        private const val MAX_FILE_SIZE = 100 * 1024 * 1024L
        
        // 最大单个文件大小：50MB
        private const val MAX_SINGLE_FILE_SIZE = 50 * 1024 * 1024L
        
        // 支持的模型文件扩展名
        private val MODEL_EXTENSIONS = setOf(".pmd", ".pmx")
        
        // 支持的动作文件扩展名
        private val MOTION_EXTENSIONS = setOf(".vmd")
        
        // 支持的纹理文件扩展名
        private val TEXTURE_EXTENSIONS = setOf(".png", ".jpg", ".jpeg", ".bmp", ".tga")
    }

    /**
     * 解压 ZIP 文件
     * 
     * @param inputStream ZIP 文件输入流
     * @return ZIP 文件内容（包含分类的文件列表）
     * @throws IllegalArgumentException 如果文件过大或格式无效
     * @throws SecurityException 如果检测到路径遍历攻击
     */
    fun extractZip(inputStream: InputStream): ZipContent {
        val fileData = mutableMapOf<String, ByteArray>()
        val pmxFiles = mutableListOf<String>()
        val vmdFiles = mutableListOf<String>()
        var totalSize = 0L

        ZipInputStream(inputStream).use { zipStream ->
            var entry: ZipEntry? = zipStream.nextEntry

            while (entry != null) {
                // 跳过目录
                if (entry.isDirectory) {
                    entry = zipStream.nextEntry
                    continue
                }

                val fileName = entry.name
                
                // 防止路径遍历攻击
                validateFileName(fileName)

                // 检查文件大小
                val fileSize = entry.size
                if (fileSize > MAX_SINGLE_FILE_SIZE) {
                    throw IllegalArgumentException(
                        "文件 $fileName 过大：${fileSize / 1024 / 1024}MB，最大允许 ${MAX_SINGLE_FILE_SIZE / 1024 / 1024}MB"
                    )
                }

                // 读取文件数据
                val data = zipStream.readBytes()
                
                // 检查总大小
                totalSize += data.size
                if (totalSize > MAX_FILE_SIZE) {
                    throw IllegalArgumentException(
                        "ZIP 文件总大小超过限制：${totalSize / 1024 / 1024}MB，最大允许 ${MAX_FILE_SIZE / 1024 / 1024}MB"
                    )
                }

                // 只保存我们需要的文件类型
                if (isValidFile(fileName)) {
                    // 使用文件名（不含路径）作为键
                    val simpleFileName = fileName.substringAfterLast('/')
                    fileData[simpleFileName] = data
                    
                    // 分类文件
                    when {
                        MODEL_EXTENSIONS.any { simpleFileName.endsWith(it, ignoreCase = true) } -> {
                            pmxFiles.add(simpleFileName)
                        }
                        MOTION_EXTENSIONS.any { simpleFileName.endsWith(it, ignoreCase = true) } -> {
                            vmdFiles.add(simpleFileName)
                        }
                    }
                }

                zipStream.closeEntry()
                entry = zipStream.nextEntry
            }
        }

        return ZipContent(
            pmxFiles = pmxFiles,
            vmdFiles = vmdFiles,
            fileData = fileData
        )
    }

    /**
     * 识别 ZIP 中的 MMD 模型文件
     * 
     * @param zipContent ZIP 文件内容
     * @return 模型文件名和格式的列表
     */
    fun identifyModelFiles(zipContent: ZipContent): List<Pair<String, ModelFormat>> {
        return zipContent.getFileNames()
            .filter { fileName ->
                MODEL_EXTENSIONS.any { ext -> fileName.endsWith(ext, ignoreCase = true) }
            }
            .map { fileName ->
                fileName to ModelFormat.fromFileName(fileName)
            }
    }

    /**
     * 识别 ZIP 中的 VMD 动作文件
     * 
     * @param zipContent ZIP 文件内容
     * @return 动作文件名列表
     */
    fun identifyMotionFiles(zipContent: ZipContent): List<String> {
        return zipContent.getFileNames()
            .filter { fileName ->
                MOTION_EXTENSIONS.any { ext -> fileName.endsWith(ext, ignoreCase = true) }
            }
    }

    /**
     * 识别 ZIP 中的纹理文件
     * 
     * @param zipContent ZIP 文件内容
     * @return 纹理文件名列表
     */
    fun identifyTextureFiles(zipContent: ZipContent): List<String> {
        return zipContent.getFileNames()
            .filter { fileName ->
                TEXTURE_EXTENSIONS.any { ext -> fileName.endsWith(ext, ignoreCase = true) }
            }
    }

    /**
     * 验证文件名，防止路径遍历攻击
     */
    private fun validateFileName(fileName: String) {
        // 检查是否包含路径遍历字符
        if (fileName.contains("..")) {
            throw SecurityException("检测到路径遍历攻击：$fileName")
        }

        // 检查是否为绝对路径
        if (fileName.startsWith("/") || fileName.contains(":\\")) {
            throw SecurityException("不允许绝对路径：$fileName")
        }
    }

    /**
     * 检查文件是否为我们需要的类型
     */
    private fun isValidFile(fileName: String): Boolean {
        val lowerFileName = fileName.lowercase()
        return MODEL_EXTENSIONS.any { lowerFileName.endsWith(it) } ||
               MOTION_EXTENSIONS.any { lowerFileName.endsWith(it) } ||
               TEXTURE_EXTENSIONS.any { lowerFileName.endsWith(it) }
    }
}

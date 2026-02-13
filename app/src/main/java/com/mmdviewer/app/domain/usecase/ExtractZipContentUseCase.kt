package com.mmdviewer.app.domain.usecase

import android.net.Uri
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.data.repository.FileRepository
import com.mmdviewer.app.util.Logger
import com.mmdviewer.app.util.MmdError
import javax.inject.Inject

/**
 * 提取 ZIP 文件内容用例
 * 负责读取 ZIP 文件、解压到本地目录并识别其中的 MMD 模型和 VMD 动作文件
 * 
 * 适用于 WebView 架构：文件解压到应用私有目录，供 JavaScript 通过 file:// URI 访问
 */
class ExtractZipContentUseCase @Inject constructor(
    private val fileRepository: FileRepository
) {
    
    /**
     * 执行 ZIP 文件内容提取
     * 
     * @param uri ZIP 文件的 URI（通过 Storage Access Framework 获取）
     * @return 包含解压目录和文件列表的 ZipContent，如果失败返回 Result.failure
     */
    suspend operator fun invoke(uri: Uri): Result<ZipContent> {
        return try {
            Logger.d(TAG, "开始提取 ZIP 文件内容：$uri")
            
            // 读取并解压 ZIP 文件到应用私有目录
            val result = fileRepository.readZipFile(uri)
            
            if (result.isFailure) {
                val error = result.exceptionOrNull() ?: Exception("读取文件失败")
                Logger.e(TAG, "读取 ZIP 文件失败", error)
                return result
            }
            
            val zipContent = result.getOrThrow()
            
            // 验证 ZIP 文件内容
            validateZipContent(zipContent)
            
            Logger.d(TAG, "ZIP 文件提取成功：" +
                    "PMX 文件 ${zipContent.pmxFiles.size} 个，" +
                    "VMD 文件 ${zipContent.vmdFiles.size} 个，" +
                    "解压目录：${zipContent.extractedDir.absolutePath}")
            
            Result.success(zipContent)
            
        } catch (e: MmdError) {
            Logger.e(TAG, "提取 ZIP 内容失败", e)
            Result.failure(e)
        } catch (e: SecurityException) {
            Logger.e(TAG, "安全错误", e)
            Result.failure(
                MmdError.IOError("文件访问被拒绝：${e.message}", e)
            )
        } catch (e: IllegalArgumentException) {
            Logger.e(TAG, "参数错误", e)
            Result.failure(
                MmdError.InvalidFormat(e.message ?: "ZIP 文件格式无效")
            )
        } catch (e: Exception) {
            Logger.e(TAG, "未知错误", e)
            Result.failure(
                MmdError.ZipExtractionError("提取 ZIP 内容时发生错误：${e.message}", e)
            )
        }
    }
    
    /**
     * 验证 ZIP 文件内容
     * 确保至少包含一个 PMX 模型文件且解压目录存在
     */
    private fun validateZipContent(zipContent: ZipContent) {
        // 检查解压目录是否存在
        if (!zipContent.extractedDir.exists()) {
            throw MmdError.IOError("解压目录不存在：${zipContent.extractedDir.absolutePath}")
        }
        
        // 检查是否包含模型文件
        if (zipContent.pmxFiles.isEmpty()) {
            throw MmdError.InvalidFormat(
                "ZIP 文件中未找到有效的 MMD 模型文件（.pmd 或 .pmx）"
            )
        }
        
        // 验证至少一个模型文件存在
        val firstModelExists = zipContent.pmxFiles.any { 
            zipContent.fileExists(it)
        }
        
        if (!firstModelExists) {
            throw MmdError.FileNotFound("模型文件不存在")
        }
        
        Logger.d(TAG, "ZIP 内容验证通过")
    }
    
    companion object {
        private const val TAG = "ExtractZipContentUseCase"
    }
}

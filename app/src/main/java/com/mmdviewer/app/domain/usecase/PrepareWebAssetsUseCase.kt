package com.mmdviewer.app.domain.usecase

import com.mmdviewer.app.data.model.WebAssets
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.util.Logger
import com.mmdviewer.app.util.MmdError
import com.mmdviewer.app.util.UriUtils
import javax.inject.Inject

/**
 * 准备 WebView 资源用例
 * 负责将 ZipContent 转换为 WebAssets，生成 JavaScript 可访问的 file:// URI
 */
class PrepareWebAssetsUseCase @Inject constructor() {
    
    /**
     * 准备 WebView 资源
     * 
     * @param zipContent ZIP 文件内容
     * @param pmxFile PMX 模型文件相对路径
     * @param vmdFile VMD 动作文件相对路径（可选）
     * @return WebAssets 包含 file:// URI，如果失败返回 Result.failure
     */
    suspend operator fun invoke(
        zipContent: ZipContent,
        pmxFile: String?,
        vmdFile: String?
    ): Result<WebAssets> {
        return try {
            Logger.d(TAG, "开始准备 WebView 资源")
            Logger.d(TAG, "模型文件：$pmxFile")
            Logger.d(TAG, "动作文件：$vmdFile")
            
            // 验证模型文件
            if (pmxFile.isNullOrEmpty()) {
                return Result.failure(
                    MmdError.InvalidFormat("未指定模型文件")
                )
            }
            
            // 检查模型文件是否存在
            if (!zipContent.fileExists(pmxFile)) {
                return Result.failure(
                    MmdError.FileNotFound("模型文件不存在：$pmxFile")
                )
            }
            
            // 检查动作文件是否存在（如果指定了）
            if (!vmdFile.isNullOrEmpty() && !zipContent.fileExists(vmdFile)) {
                Logger.w(TAG, "动作文件不存在：$vmdFile，将忽略动作")
                // 不返回错误，只是不加载动作
            }
            
            // 使用 UriUtils 创建 WebAssets
            val webAssets = UriUtils.createWebAssets(
                zipContent = zipContent,
                pmxFile = pmxFile,
                vmdFile = if (!vmdFile.isNullOrEmpty() && zipContent.fileExists(vmdFile)) vmdFile else null
            )
            
            // 验证生成的 URI
            validateWebAssets(webAssets)
            
            Logger.d(TAG, "WebView 资源准备成功")
            Logger.d(TAG, "模型 URI：${webAssets.modelUri}")
            Logger.d(TAG, "动作 URI：${webAssets.motionUri ?: "无"}")
            Logger.d(TAG, "纹理基础 URI：${webAssets.texturesBaseUri}")
            
            Result.success(webAssets)
            
        } catch (e: MmdError) {
            Logger.e(TAG, "准备 WebView 资源失败", e)
            Result.failure(e)
        } catch (e: Exception) {
            Logger.e(TAG, "未知错误", e)
            Result.failure(
                MmdError.Unknown("准备 WebView 资源时发生错误：${e.message}", e)
            )
        }
    }
    
    /**
     * 验证 WebAssets
     * 确保生成的 URI 格式正确
     */
    private fun validateWebAssets(webAssets: WebAssets) {
        // 验证模型 URI
        if (!UriUtils.isValidFileUri(webAssets.modelUri)) {
            throw MmdError.InvalidFormat("模型 URI 格式无效：${webAssets.modelUri}")
        }
        
        // 验证动作 URI（如果有）
        if (webAssets.motionUri != null && !UriUtils.isValidFileUri(webAssets.motionUri)) {
            throw MmdError.InvalidFormat("动作 URI 格式无效：${webAssets.motionUri}")
        }
        
        // 验证纹理基础 URI
        if (!webAssets.texturesBaseUri.startsWith("file://")) {
            throw MmdError.InvalidFormat("纹理基础 URI 格式无效：${webAssets.texturesBaseUri}")
        }
        
        Logger.d(TAG, "WebAssets 验证通过")
    }
    
    companion object {
        private const val TAG = "PrepareWebAssetsUseCase"
    }
}

package com.mmdviewer.app.domain.usecase

import com.mmdviewer.app.data.model.MmdModel
import com.mmdviewer.app.data.model.ModelFormat
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.data.repository.MmdRepository
import com.mmdviewer.app.util.Logger
import com.mmdviewer.app.util.MmdError
import javax.inject.Inject

/**
 * 加载模型用例
 * 处理从 ZipContent 加载指定 MMD 模型的流程
 */
class LoadModelUseCase @Inject constructor(
    private val mmdRepository: MmdRepository
) {
    /**
     * 执行加载模型操作
     * 
     * @param zipContent ZIP 文件内容
     * @param pmxFilePath PMX/PMD 文件路径
     * @return 加载的模型，如果失败返回 Result.failure
     */
    suspend operator fun invoke(
        zipContent: ZipContent,
        pmxFilePath: String
    ): Result<MmdModel> {
        return try {
            Logger.d(TAG, "开始加载模型：$pmxFilePath")
            
            // 1. 验证文件存在
            if (!zipContent.containsFile(pmxFilePath)) {
                Logger.e(TAG, "模型文件不存在：$pmxFilePath")
                return Result.failure(
                    MmdError.FileNotFound("模型文件不存在：$pmxFilePath")
                )
            }
            
            // 2. 获取模型数据
            val modelData = zipContent.getFile(pmxFilePath)
            if (modelData == null) {
                Logger.e(TAG, "无法读取模型文件：$pmxFilePath")
                return Result.failure(
                    MmdError.ParseError("无法读取模型文件：$pmxFilePath")
                )
            }
            
            Logger.d(TAG, "模型文件大小：${modelData.size / 1024}KB")
            
            // 3. 确定模型格式
            val format = ModelFormat.fromFileName(pmxFilePath)
            if (format == ModelFormat.UNKNOWN) {
                Logger.e(TAG, "不支持的模型格式：$pmxFilePath")
                return Result.failure(
                    MmdError.UnsupportedVersion("不支持的模型格式：$pmxFilePath")
                )
            }
            
            Logger.d(TAG, "模型格式：$format")
            
            // 4. 解析模型
            val modelResult = mmdRepository.parseModel(modelData, format)
            if (modelResult.isFailure) {
                val error = modelResult.exceptionOrNull() ?: Exception("解析模型失败")
                Logger.e(TAG, "解析模型失败", error)
                return Result.failure(
                    MmdError.ParseError("解析模型失败：${error.message}")
                )
            }
            
            var model = modelResult.getOrThrow()
            Logger.d(TAG, "模型解析成功：顶点 ${model.vertices.size / 3}，骨骼 ${model.bones.size}")
            
            // 5. 加载纹理
            Logger.d(TAG, "开始加载纹理...")
            val texturesResult = mmdRepository.loadTextures(model, zipContent)
            if (texturesResult.isSuccess) {
                val textures = texturesResult.getOrThrow()
                model = model.copy(textures = textures)
                Logger.d(TAG, "纹理加载成功：${textures.size} 个")
            } else {
                // 纹理加载失败不影响模型加载
                Logger.w(TAG, "纹理加载失败，使用默认纹理")
            }
            
            Logger.d(TAG, "模型加载完成")
            Result.success(model)
            
        } catch (e: MmdError) {
            Logger.e(TAG, "加载模型失败", e)
            Result.failure(e)
        } catch (e: Exception) {
            Logger.e(TAG, "加载模型时发生未知错误", e)
            Result.failure(
                MmdError.ParseError("加载模型时发生错误：${e.message}")
            )
        }
    }
    
    companion object {
        private const val TAG = "LoadModelUseCase"
    }
}

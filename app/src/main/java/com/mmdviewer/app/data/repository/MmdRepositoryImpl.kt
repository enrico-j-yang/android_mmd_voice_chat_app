package com.mmdviewer.app.data.repository

import android.graphics.BitmapFactory
import com.mmdviewer.app.data.model.MmdModel
import com.mmdviewer.app.data.model.ModelFormat
import com.mmdviewer.app.data.model.Texture
import com.mmdviewer.app.data.model.ZipContent
import com.mmdviewer.app.data.source.PmdParser
import com.mmdviewer.app.data.source.PmxParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * MmdRepository 实现
 * 使用 PMD/PMX 解析器解析模型数据
 */
class MmdRepositoryImpl @Inject constructor(
    private val pmdParser: PmdParser,
    private val pmxParser: PmxParser
) : MmdRepository {

    /**
     * 解析 MMD 模型
     * 根据格式选择相应的解析器
     */
    override suspend fun parseModel(data: ByteArray, format: ModelFormat): Result<MmdModel> {
        return withContext(Dispatchers.Default) {
            try {
                val model = when (format) {
                    ModelFormat.PMD -> pmdParser.parse(data)
                    ModelFormat.PMX -> pmxParser.parse(data)
                    ModelFormat.UNKNOWN -> {
                        return@withContext Result.failure(
                            IllegalArgumentException("不支持的模型格式")
                        )
                    }
                }
                Result.success(model)
            } catch (e: IllegalArgumentException) {
                Result.failure(e)
            } catch (e: Exception) {
                Result.failure(
                    RuntimeException("解析模型失败：${e.message}", e)
                )
            }
        }
    }

    /**
     * 加载模型纹理
     * 从 ZIP 内容中查找并加载纹理图像
     */
    override suspend fun loadTextures(model: MmdModel, zipContent: ZipContent): Result<List<Texture>> {
        return withContext(Dispatchers.IO) {
            try {
                val textures = mutableListOf<Texture>()
                
                // 使用模型中定义的纹理名称列表
                for (textureName in model.textureNames) {
                    // 纹理路径可能包含相对路径,需要处理
                    val normalizedName = textureName.replace("\\", "/")
                    
                    // 尝试直接查找
                    var imageData = zipContent.getFile(normalizedName)
                    
                    // 如果找不到,尝试只用文件名查找
                    if (imageData == null) {
                        val fileName = normalizedName.substringAfterLast("/")
                        // 在所有文件中查找匹配的文件名
                        val matchingFile = zipContent.getFileNames().find { 
                            it.substringAfterLast("/").equals(fileName, ignoreCase = true)
                        }
                        if (matchingFile != null) {
                            imageData = zipContent.getFile(matchingFile)
                        }
                    }
                    
                    if (imageData != null) {
                        // 解码图像
                        val bitmap = BitmapFactory.decodeByteArray(imageData, 0, imageData.size)
                        if (bitmap != null) {
                            textures.add(Texture(
                                name = textureName,
                                bitmap = bitmap,
                                glTextureId = -1 // OpenGL 纹理 ID 稍后设置
                            ))
                            android.util.Log.d("MmdRepository", "加载纹理成功: $textureName (${bitmap.width}x${bitmap.height})")
                        } else {
                            android.util.Log.w("MmdRepository", "纹理解码失败: $textureName")
                            // 添加空纹理占位
                            textures.add(Texture(
                                name = textureName,
                                bitmap = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888),
                                glTextureId = -1
                            ))
                        }
                    } else {
                        android.util.Log.w("MmdRepository", "纹理文件未找到: $textureName")
                        // 添加空纹理占位
                        textures.add(Texture(
                            name = textureName,
                            bitmap = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888),
                            glTextureId = -1
                        ))
                    }
                }
                
                Result.success(textures)
            } catch (e: Exception) {
                Result.failure(
                    RuntimeException("加载纹理失败：${e.message}", e)
                )
            }
        }
    }
}

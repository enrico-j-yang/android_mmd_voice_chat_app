package com.mmdviewer.app.data.repository

import com.mmdviewer.app.data.model.MmdModel
import com.mmdviewer.app.data.model.ModelFormat
import com.mmdviewer.app.data.model.Texture
import com.mmdviewer.app.data.model.ZipContent

/**
 * MMD 模型数据访问接口
 * 提供模型解析和纹理加载功能
 */
interface MmdRepository {
    
    /**
     * 解析 MMD 模型
     * 
     * @param data 模型文件的字节数据
     * @param format 模型格式（PMD 或 PMX）
     * @return 解析后的 MMD 模型，如果失败返回 Result.failure
     */
    suspend fun parseModel(data: ByteArray, format: ModelFormat): Result<MmdModel>
    
    /**
     * 加载模型纹理
     * 从 ZIP 内容中加载模型所需的纹理图像
     * 
     * @param model MMD 模型
     * @param zipContent ZIP 文件内容
     * @return 纹理列表，如果失败返回 Result.failure
     */
    suspend fun loadTextures(model: MmdModel, zipContent: ZipContent): Result<List<Texture>>
}

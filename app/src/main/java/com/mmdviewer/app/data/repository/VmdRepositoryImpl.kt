package com.mmdviewer.app.data.repository

import com.mmdviewer.app.data.model.VmdMotion
import com.mmdviewer.app.data.source.VmdParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * VmdRepository 实现
 * 使用 VMD 解析器解析动作数据
 */
class VmdRepositoryImpl @Inject constructor(
    private val vmdParser: VmdParser
) : VmdRepository {

    /**
     * 解析 VMD 动作文件
     * 使用 Default 线程执行解析操作
     */
    override suspend fun parseMotion(data: ByteArray): Result<VmdMotion> {
        return withContext(Dispatchers.Default) {
            try {
                val motion = vmdParser.parse(data)
                Result.success(motion)
            } catch (e: IllegalArgumentException) {
                Result.failure(e)
            } catch (e: Exception) {
                Result.failure(
                    RuntimeException("解析动作失败：${e.message}", e)
                )
            }
        }
    }
}

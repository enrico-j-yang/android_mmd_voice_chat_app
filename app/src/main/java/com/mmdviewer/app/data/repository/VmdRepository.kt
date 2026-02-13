package com.mmdviewer.app.data.repository

import com.mmdviewer.app.data.model.VmdMotion

/**
 * VMD 动作数据访问接口
 * 提供动作文件解析功能
 */
interface VmdRepository {
    
    /**
     * 解析 VMD 动作文件
     * 
     * @param data VMD 文件的字节数据
     * @return 解析后的 VMD 动作，如果失败返回 Result.failure
     */
    suspend fun parseMotion(data: ByteArray): Result<VmdMotion>
}

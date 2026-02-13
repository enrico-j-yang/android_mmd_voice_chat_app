package com.mmdviewer.app.data.model

/**
 * WebView 资源数据
 * 包含 JavaScript 层可以访问的文件 URI
 *
 * @property modelUri 模型文件的 file:// URI
 * @property motionUri 动作文件的 file:// URI（可选）
 * @property texturesBaseUri 纹理文件所在目录的 URI
 */
data class WebAssets(
    val modelUri: String,
    val motionUri: String?,
    val texturesBaseUri: String
) {
    /**
     * 检查是否包含动作文件
     */
    fun hasMotion(): Boolean = !motionUri.isNullOrEmpty()

    /**
     * 获取模型文件名
     */
    fun getModelFileName(): String {
        return modelUri.substringAfterLast('/')
    }

    /**
     * 获取动作文件名
     */
    fun getMotionFileName(): String? {
        return motionUri?.substringAfterLast('/')
    }
}

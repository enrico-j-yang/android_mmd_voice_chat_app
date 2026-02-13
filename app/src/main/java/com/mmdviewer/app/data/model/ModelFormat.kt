package com.mmdviewer.app.data.model

/**
 * MMD 模型格式枚举
 */
enum class ModelFormat {
    /**
     * PMD 格式（Polygon Model Data）
     * MikuMikuDance 的原始模型格式
     */
    PMD,

    /**
     * PMX 格式（Polygon Model eXtended）
     * PMD 的扩展格式，支持更多功能
     */
    PMX,

    /**
     * 未知格式
     */
    UNKNOWN;

    companion object {
        /**
         * 根据文件扩展名判断格式
         */
        fun fromFileName(fileName: String): ModelFormat {
            return when {
                fileName.endsWith(".pmd", ignoreCase = true) -> PMD
                fileName.endsWith(".pmx", ignoreCase = true) -> PMX
                else -> UNKNOWN
            }
        }
    }
}

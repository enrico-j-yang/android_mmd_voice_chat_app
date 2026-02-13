package com.mmdviewer.app.util

/**
 * MMD 错误类型
 * 
 * 密封类，定义了应用中可能出现的所有错误类型。
 * 每种错误类型都包含详细的错误信息和可选的原因。
 */
sealed class MmdError : Exception() {
    
    /**
     * 文件未找到错误
     * 
     * @param path 文件路径
     */
    data class FileNotFound(val path: String) : MmdError() {
        override val message: String
            get() = "文件未找到: $path"
    }
    
    /**
     * 无效的文件格式错误
     * 
     * @param errorMessage 错误详情
     */
    data class InvalidFormat(val errorMessage: String) : MmdError() {
        override val message: String
            get() = "无效的文件格式: $errorMessage"
    }
    
    /**
     * 不支持的版本错误
     * 
     * @param version 版本号
     * @param supportedVersions 支持的版本列表
     */
    data class UnsupportedVersion(
        val version: String,
        val supportedVersions: List<String> = emptyList()
    ) : MmdError() {
        override val message: String
            get() = if (supportedVersions.isNotEmpty()) {
                "不支持的版本: $version (支持的版本: ${supportedVersions.joinToString(", ")})"
            } else {
                "不支持的版本: $version"
            }
    }
    
    /**
     * 解析错误
     * 
     * @param errorMessage 错误详情
     */
    data class ParseError(
        val errorMessage: String,
        private val originalCause: Throwable? = null
    ) : MmdError() {
        override val message: String
            get() = "解析错误: $errorMessage"
        
        override val cause: Throwable?
            get() = originalCause
    }
    
    /**
     * OpenGL 错误
     * 
     * @param errorMessage 错误详情
     * @param errorCode OpenGL 错误代码
     */
    data class OpenGLError(
        val errorMessage: String,
        val errorCode: Int? = null
    ) : MmdError() {
        override val message: String
            get() = if (errorCode != null) {
                "OpenGL 错误 (代码: $errorCode): $errorMessage"
            } else {
                "OpenGL 错误: $errorMessage"
            }
    }
    
    /**
     * ZIP 解压错误
     * 
     * @param errorMessage 错误详情
     */
    data class ZipExtractionError(
        val errorMessage: String,
        private val originalCause: Throwable? = null
    ) : MmdError() {
        override val message: String
            get() = "ZIP 解压错误: $errorMessage"
        
        override val cause: Throwable?
            get() = originalCause
    }
    
    /**
     * WebView 错误
     * 
     * @param errorMessage 错误详情
     */
    data class WebViewError(
        val errorMessage: String,
        private val originalCause: Throwable? = null
    ) : MmdError() {
        override val message: String
            get() = "WebView 错误: $errorMessage"
        
        override val cause: Throwable?
            get() = originalCause
    }
    
    /**
     * JavaScript 错误
     * 
     * @param errorMessage 错误详情
     */
    data class JavaScriptError(
        val errorMessage: String
    ) : MmdError() {
        override val message: String
            get() = "JavaScript 错误: $errorMessage"
    }
    
    /**
     * 动作不兼容错误
     * 
     * @param errorMessage 错误详情
     * @param missingBones 缺失的骨骼列表
     */
    data class IncompatibleMotion(
        val errorMessage: String,
        val missingBones: List<String> = emptyList()
    ) : MmdError() {
        override val message: String
            get() = if (missingBones.isNotEmpty()) {
                "动作不兼容: $errorMessage (缺失骨骼: ${missingBones.joinToString(", ")})"
            } else {
                "动作不兼容: $errorMessage"
            }
    }
    
    /**
     * 内存不足错误
     * 
     * @param errorMessage 错误详情
     */
    data class OutOfMemory(val errorMessage: String) : MmdError() {
        override val message: String
            get() = "内存不足: $errorMessage"
    }
    
    /**
     * IO 错误
     * 
     * @param errorMessage 错误详情
     */
    data class IOError(
        val errorMessage: String,
        private val originalCause: Throwable? = null
    ) : MmdError() {
        override val message: String
            get() = "IO 错误: $errorMessage"
        
        override val cause: Throwable?
            get() = originalCause
    }
    
    /**
     * 未知错误
     * 
     * @param errorMessage 错误详情
     */
    data class Unknown(
        val errorMessage: String,
        private val originalCause: Throwable? = null
    ) : MmdError() {
        override val message: String
            get() = "未知错误: $errorMessage"
        
        override val cause: Throwable?
            get() = originalCause
    }
}

/**
 * 错误处理工具类
 * 
 * 提供错误转换和用户友好消息生成的工具方法。
 */
object ErrorHandler {
    
    /**
     * 将异常转换为 MmdError
     * 
     * @param throwable 原始异常
     * @return MmdError 实例
     */
    fun fromThrowable(throwable: Throwable): MmdError {
        return when (throwable) {
            is MmdError -> throwable
            is java.io.FileNotFoundException -> MmdError.FileNotFound(throwable.message ?: "未知文件")
            is java.io.IOException -> MmdError.IOError(throwable.message ?: "IO 操作失败", throwable)
            is OutOfMemoryError -> MmdError.OutOfMemory(throwable.message ?: "内存不足")
            else -> MmdError.Unknown(throwable.message ?: "发生未知错误", throwable)
        }
    }
    
    /**
     * 获取用户友好的错误消息
     * 
     * @param error MmdError 实例
     * @return 用户友好的错误消息
     */
    fun getUserFriendlyMessage(error: MmdError): String {
        return when (error) {
            is MmdError.FileNotFound -> "找不到文件，请检查文件是否存在"
            is MmdError.InvalidFormat -> "文件格式不正确，请选择有效的 MMD 文件"
            is MmdError.UnsupportedVersion -> "不支持此版本的文件，请使用兼容的版本"
            is MmdError.ParseError -> "文件解析失败，文件可能已损坏"
            is MmdError.OpenGLError -> "图形渲染出现问题，您的设备可能不支持此功能"
            is MmdError.ZipExtractionError -> "ZIP 文件解压失败，请检查文件是否完整"
            is MmdError.WebViewError -> "渲染引擎出现问题，请重试"
            is MmdError.JavaScriptError -> "模型加载失败，请检查文件格式"
            is MmdError.IncompatibleMotion -> "动作与模型不兼容，部分骨骼可能缺失"
            is MmdError.OutOfMemory -> "内存不足，请关闭其他应用后重试"
            is MmdError.IOError -> "文件读取失败，请检查文件权限"
            is MmdError.Unknown -> "发生未知错误，请重试"
        }
    }
    
    /**
     * 获取详细的错误消息（用于日志）
     * 
     * @param error MmdError 实例
     * @return 详细的错误消息
     */
    fun getDetailedMessage(error: MmdError): String {
        val baseMessage = error.message ?: "未知错误"
        val cause = error.cause
        
        return if (cause != null) {
            "$baseMessage\n原因: ${cause.message}\n堆栈: ${cause.stackTraceToString()}"
        } else {
            baseMessage
        }
    }
    
    /**
     * 判断错误是否可恢复
     * 
     * @param error MmdError 实例
     * @return true 如果错误可恢复，false 否则
     */
    fun isRecoverable(error: MmdError): Boolean {
        return when (error) {
            is MmdError.FileNotFound -> true
            is MmdError.InvalidFormat -> true
            is MmdError.UnsupportedVersion -> false
            is MmdError.ParseError -> false
            is MmdError.OpenGLError -> false
            is MmdError.ZipExtractionError -> true
            is MmdError.WebViewError -> true
            is MmdError.JavaScriptError -> true
            is MmdError.IncompatibleMotion -> true // 可以选择其他动作
            is MmdError.OutOfMemory -> true // 可以释放资源后重试
            is MmdError.IOError -> true
            is MmdError.Unknown -> false
        }
    }
    
    /**
     * 获取错误恢复建议
     * 
     * @param error MmdError 实例
     * @return 恢复建议文本
     */
    fun getRecoverySuggestion(error: MmdError): String? {
        return when (error) {
            is MmdError.FileNotFound -> "请重新选择文件"
            is MmdError.InvalidFormat -> "请选择有效的 ZIP 压缩包，其中包含 MMD 模型或动作文件"
            is MmdError.UnsupportedVersion -> "请使用支持的文件版本"
            is MmdError.ParseError -> "请尝试使用其他文件"
            is MmdError.OpenGLError -> "请检查设备是否支持 OpenGL ES 3.0"
            is MmdError.ZipExtractionError -> "请检查 ZIP 文件是否完整且未损坏"
            is MmdError.WebViewError -> "请重启应用后重试"
            is MmdError.JavaScriptError -> "请尝试使用其他模型文件"
            is MmdError.IncompatibleMotion -> "请选择与当前模型兼容的动作文件"
            is MmdError.OutOfMemory -> "请关闭其他应用释放内存后重试"
            is MmdError.IOError -> "请检查文件权限和存储空间"
            is MmdError.Unknown -> "请重启应用后重试"
        }
    }
}

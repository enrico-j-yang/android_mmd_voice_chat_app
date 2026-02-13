package com.mmdviewer.app.rendering

import android.graphics.Bitmap
import android.opengl.GLES30
import android.opengl.GLUtils
import android.util.Log

/**
 * 纹理管理器
 * 负责加载、绑定和管理 OpenGL 纹理
 */
class TextureManager {

    companion object {
        private const val TAG = "TextureManager"
    }

    // 已加载的纹理列表
    private val loadedTextures = mutableListOf<Int>()

    /**
     * 从 Bitmap 加载纹理
     * 
     * @param bitmap 纹理位图
     * @return OpenGL 纹理 ID，失败返回 -1
     */
    fun loadTexture(bitmap: Bitmap): Int {
        val textureIds = IntArray(1)
        
        // 生成纹理对象
        GLES30.glGenTextures(1, textureIds, 0)
        val textureId = textureIds[0]
        
        if (textureId == 0) {
            Log.e(TAG, "Error generating texture")
            return -1
        }
        
        // 绑定纹理
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, textureId)
        
        // 设置纹理参数
        // 缩小过滤：使用 mipmap 线性过滤
        GLES30.glTexParameteri(
            GLES30.GL_TEXTURE_2D,
            GLES30.GL_TEXTURE_MIN_FILTER,
            GLES30.GL_LINEAR_MIPMAP_LINEAR
        )
        
        // 放大过滤：线性过滤
        GLES30.glTexParameteri(
            GLES30.GL_TEXTURE_2D,
            GLES30.GL_TEXTURE_MAG_FILTER,
            GLES30.GL_LINEAR
        )
        
        // 纹理环绕方式：重复
        GLES30.glTexParameteri(
            GLES30.GL_TEXTURE_2D,
            GLES30.GL_TEXTURE_WRAP_S,
            GLES30.GL_REPEAT
        )
        
        GLES30.glTexParameteri(
            GLES30.GL_TEXTURE_2D,
            GLES30.GL_TEXTURE_WRAP_T,
            GLES30.GL_REPEAT
        )
        
        // 上传纹理数据
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
        
        // 生成 mipmap
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        
        // 解绑纹理
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
        
        // 检查错误
        val error = GLES30.glGetError()
        if (error != GLES30.GL_NO_ERROR) {
            Log.e(TAG, "Error loading texture: $error")
            GLES30.glDeleteTextures(1, intArrayOf(textureId), 0)
            return -1
        }
        
        // 记录已加载的纹理
        loadedTextures.add(textureId)
        
        Log.i(TAG, "Texture loaded successfully: $textureId (${bitmap.width}x${bitmap.height})")
        
        return textureId
    }

    /**
     * 绑定纹理到指定纹理单元
     * 
     * @param textureId OpenGL 纹理 ID
     * @param unit 纹理单元（0-31）
     */
    fun bindTexture(textureId: Int, unit: Int) {
        if (textureId <= 0) return
        
        // 激活纹理单元
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0 + unit)
        
        // 绑定纹理
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, textureId)
    }

    /**
     * 解绑纹理
     * 
     * @param unit 纹理单元（0-31）
     */
    fun unbindTexture(unit: Int) {
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0 + unit)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0)
    }

    /**
     * 释放指定纹理
     * 
     * @param textureId OpenGL 纹理 ID
     */
    fun releaseTexture(textureId: Int) {
        if (textureId > 0) {
            GLES30.glDeleteTextures(1, intArrayOf(textureId), 0)
            loadedTextures.remove(textureId)
            Log.i(TAG, "Texture released: $textureId")
        }
    }

    /**
     * 释放所有纹理
     */
    fun release() {
        if (loadedTextures.isNotEmpty()) {
            val textureIds = loadedTextures.toIntArray()
            GLES30.glDeleteTextures(textureIds.size, textureIds, 0)
            Log.i(TAG, "Released ${textureIds.size} textures")
            loadedTextures.clear()
        }
    }
}

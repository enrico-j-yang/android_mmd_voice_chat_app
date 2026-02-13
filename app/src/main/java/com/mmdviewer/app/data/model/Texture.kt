package com.mmdviewer.app.data.model

import android.graphics.Bitmap

/**
 * 纹理数据结构
 * 包含纹理图像和相关信息
 *
 * @property name 纹理文件名
 * @property bitmap 纹理位图数据
 * @property glTextureId OpenGL 纹理 ID（初始为 -1，加载到 GPU 后设置）
 */
data class Texture(
    val name: String,
    val bitmap: Bitmap,
    var glTextureId: Int = -1
)

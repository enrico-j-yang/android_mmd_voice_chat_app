package com.mmdviewer.app.data.model

/**
 * 材质数据结构
 * 定义模型表面的渲染属性
 *
 * @property name 材质名称
 * @property diffuseColor 漫反射颜色（RGBA）
 * @property specularColor 镜面反射颜色（RGB）
 * @property specularPower 镜面反射强度
 * @property ambientColor 环境光颜色（RGB）
 * @property textureIndex 纹理索引（-1 表示无纹理）
 * @property indexCount 使用此材质的面索引数量
 * @property indexOffset 面索引数组中的起始偏移
 */
data class Material(
    val name: String,
    val diffuseColor: Vector4,
    val specularColor: Vector3,
    val specularPower: Float,
    val ambientColor: Vector3,
    val textureIndex: Int,
    val indexCount: Int,
    val indexOffset: Int
)

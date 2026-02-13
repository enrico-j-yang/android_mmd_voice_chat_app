package com.mmdviewer.app.data.source

import com.mmdviewer.app.data.model.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject

/**
 * PMD 格式解析器
 * 解析 MikuMikuDance 的 PMD (Polygon Model Data) 格式
 * 
 * PMD 格式规范：
 * - 文件头：魔数 "Pmd" + 版本号
 * - 模型信息：名称、注释
 * - 顶点数据：位置、法线、UV、骨骼权重
 * - 面数据：三角形索引
 * - 材质数据：颜色、纹理
 * - 骨骼数据：层级结构
 * - IK 数据：反向运动学
 * - 表情数据：变形
 */
class PmdParser @Inject constructor() {

    companion object {
        private const val PMD_MAGIC = "Pmd"
        private const val PMD_VERSION = 1.0f
        
        // 字符串编码（Shift-JIS）
        private val CHARSET_SHIFT_JIS = Charsets.ISO_8859_1 // 简化处理
    }

    /**
     * 解析 PMD 文件
     * 
     * @param data PMD 文件的字节数据
     * @return 解析后的 MMD 模型
     * @throws IllegalArgumentException 如果文件格式无效
     */
    fun parse(data: ByteArray): MmdModel {
        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        
        // 读取文件头
        val header = readHeader(buffer)
        validateHeader(header)
        
        // 读取模型信息
        val modelName = readString(buffer, 20)
        val comment = readString(buffer, 256)
        
        // 读取顶点数据
        val vertexCount = buffer.int
        val vertices = readVertices(buffer, vertexCount)
        
        // 读取面数据
        val faceCount = buffer.int
        val indices = readIndices(buffer, faceCount)
        
        // 读取材质数据
        val materialCount = buffer.int
        val materials = readMaterials(buffer, materialCount)
        
        // 读取骨骼数据
        val boneCount = buffer.short.toInt()
        val bones = readBones(buffer, boneCount)
        
        // 构建 MmdModel
        return buildMmdModel(
            name = modelName,
            vertices = vertices,
            indices = indices,
            materials = materials,
            bones = bones
        )
    }

    /**
     * 读取文件头
     */
    private fun readHeader(buffer: ByteBuffer): String {
        val magic = ByteArray(3)
        buffer.get(magic)
        return String(magic, Charsets.US_ASCII)
    }

    /**
     * 验证文件头
     */
    private fun validateHeader(header: String) {
        if (header != PMD_MAGIC) {
            throw IllegalArgumentException("无效的 PMD 文件：魔数不匹配（期望 '$PMD_MAGIC'，实际 '$header'）")
        }
    }

    /**
     * 读取固定长度字符串
     */
    private fun readString(buffer: ByteBuffer, length: Int): String {
        val bytes = ByteArray(length)
        buffer.get(bytes)
        
        // 找到第一个 null 字符
        val nullIndex = bytes.indexOf(0)
        val actualLength = if (nullIndex >= 0) nullIndex else length
        
        return String(bytes, 0, actualLength, CHARSET_SHIFT_JIS).trim()
    }

    /**
     * 读取顶点数据
     */
    private fun readVertices(buffer: ByteBuffer, count: Int): VertexData {
        val positions = FloatArray(count * 3)
        val normals = FloatArray(count * 3)
        val texCoords = FloatArray(count * 2)
        val boneIndices = IntArray(count * 4)
        val boneWeights = FloatArray(count * 4)
        
        for (i in 0 until count) {
            // 位置 (x, y, z)
            positions[i * 3] = buffer.float
            positions[i * 3 + 1] = buffer.float
            positions[i * 3 + 2] = buffer.float
            
            // 法线 (nx, ny, nz)
            normals[i * 3] = buffer.float
            normals[i * 3 + 1] = buffer.float
            normals[i * 3 + 2] = buffer.float
            
            // 纹理坐标 (u, v)
            texCoords[i * 2] = buffer.float
            texCoords[i * 2 + 1] = buffer.float
            
            // 骨骼索引（2 个）
            val bone1 = buffer.short.toInt()
            val bone2 = buffer.short.toInt()
            boneIndices[i * 4] = bone1
            boneIndices[i * 4 + 1] = bone2
            boneIndices[i * 4 + 2] = 0
            boneIndices[i * 4 + 3] = 0
            
            // 骨骼权重
            val weight = buffer.get().toInt() and 0xFF
            val weight1 = weight / 100f
            val weight2 = 1f - weight1
            boneWeights[i * 4] = weight1
            boneWeights[i * 4 + 1] = weight2
            boneWeights[i * 4 + 2] = 0f
            boneWeights[i * 4 + 3] = 0f
            
            // 边缘标志（跳过）
            buffer.get()
        }
        
        return VertexData(positions, normals, texCoords, boneIndices, boneWeights)
    }

    /**
     * 读取面索引数据
     */
    private fun readIndices(buffer: ByteBuffer, count: Int): IntArray {
        val indices = IntArray(count)
        for (i in 0 until count) {
            indices[i] = buffer.short.toInt() and 0xFFFF
        }
        return indices
    }

    /**
     * 读取材质数据
     */
    private fun readMaterials(buffer: ByteBuffer, count: Int): List<Material> {
        val materials = mutableListOf<Material>()
        var indexOffset = 0
        
        for (i in 0 until count) {
            // 漫反射颜色 (r, g, b, a)
            val diffuseR = buffer.float
            val diffuseG = buffer.float
            val diffuseB = buffer.float
            val diffuseA = buffer.float
            
            // 镜面反射强度
            val specularPower = buffer.float
            
            // 镜面反射颜色 (r, g, b)
            val specularR = buffer.float
            val specularG = buffer.float
            val specularB = buffer.float
            
            // 环境光颜色 (r, g, b)
            val ambientR = buffer.float
            val ambientG = buffer.float
            val ambientB = buffer.float
            
            // Toon 索引
            buffer.get()
            
            // 边缘标志
            buffer.get()
            
            // 面索引数量
            val faceVertCount = buffer.int
            
            // 纹理文件名
            val textureName = readString(buffer, 20)
            
            val material = Material(
                name = "Material_$i",
                diffuseColor = Vector4(diffuseR, diffuseG, diffuseB, diffuseA),
                specularColor = Vector3(specularR, specularG, specularB),
                specularPower = specularPower,
                ambientColor = Vector3(ambientR, ambientG, ambientB),
                textureIndex = if (textureName.isNotEmpty()) i else -1,
                indexCount = faceVertCount,
                indexOffset = indexOffset
            )
            
            materials.add(material)
            indexOffset += faceVertCount
        }
        
        return materials
    }

    /**
     * 读取骨骼数据
     */
    private fun readBones(buffer: ByteBuffer, count: Int): List<Bone> {
        val bones = mutableListOf<Bone>()
        
        for (i in 0 until count) {
            // 骨骼名称
            val name = readString(buffer, 20)
            
            // 父骨骼索引
            val parentIndex = buffer.short.toInt()
            
            // 尾骨骼索引（跳过）
            buffer.short
            
            // 骨骼类型（跳过）
            buffer.get()
            
            // IK 父骨骼索引（跳过）
            buffer.short
            
            // 骨骼位置 (x, y, z)
            val x = buffer.float
            val y = buffer.float
            val z = buffer.float
            
            val bone = Bone(
                name = name,
                index = i,
                parentIndex = parentIndex,
                position = Vector3(x, y, z),
                children = emptyList() // 稍后构建
            )
            
            bones.add(bone)
        }
        
        // 构建子骨骼列表
        return buildBoneHierarchy(bones)
    }

    /**
     * 构建骨骼层级结构
     */
    private fun buildBoneHierarchy(bones: List<Bone>): List<Bone> {
        val childrenMap = mutableMapOf<Int, MutableList<Int>>()
        
        // 收集每个骨骼的子骨骼
        for (bone in bones) {
            if (bone.parentIndex >= 0 && bone.parentIndex < bones.size) {
                childrenMap.getOrPut(bone.parentIndex) { mutableListOf() }.add(bone.index)
            }
        }
        
        // 更新骨骼的子骨骼列表
        return bones.map { bone ->
            bone.copy(children = childrenMap[bone.index] ?: emptyList())
        }
    }

    /**
     * 构建 MmdModel
     */
    private fun buildMmdModel(
        name: String,
        vertices: VertexData,
        indices: IntArray,
        materials: List<Material>,
        bones: List<Bone>
    ): MmdModel {
        return MmdModel(
            name = name,
            vertices = vertices.positions,
            normals = vertices.normals,
            texCoords = vertices.texCoords,
            boneIndices = vertices.boneIndices,
            boneWeights = vertices.boneWeights,
            indices = indices,
            materials = materials,
            bones = bones,
            textures = emptyList() // 纹理稍后加载
        )
    }

    /**
     * 顶点数据临时结构
     */
    private data class VertexData(
        val positions: FloatArray,
        val normals: FloatArray,
        val texCoords: FloatArray,
        val boneIndices: IntArray,
        val boneWeights: FloatArray
    )
}

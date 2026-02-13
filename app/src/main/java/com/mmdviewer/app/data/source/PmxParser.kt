package com.mmdviewer.app.data.source

import com.mmdviewer.app.data.model.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject

/**
 * PMX 格式解析器
 * 解析 MikuMikuDance 的 PMX (Polygon Model eXtended) 格式
 * 
 * PMX 格式规范：
 * - 支持 PMX 2.0 和 2.1 版本
 * - 扩展的文件头信息
 * - 更灵活的顶点数据格式
 * - 支持更多骨骼权重类型
 * - 支持 Morph（变形）
 * - 支持刚体和关节（物理模拟）
 */
class PmxParser @Inject constructor() {

    companion object {
        private const val PMX_MAGIC = "PMX "
        private val SUPPORTED_VERSIONS = setOf(2.0f, 2.1f)
        
        // 字符编码
        private val CHARSET_UTF16LE = Charsets.UTF_16LE
        private val CHARSET_UTF8 = Charsets.UTF_8
    }

    /**
     * 解析 PMX 文件
     * 
     * @param data PMX 文件的字节数据
     * @return 解析后的 MMD 模型
     * @throws IllegalArgumentException 如果文件格式无效或版本不支持
     */
    fun parse(data: ByteArray): MmdModel {
        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        
        // 读取文件头
        val header = readHeader(buffer)
        validateHeader(header)
        
        // 读取全局设置
        val globals = readGlobals(buffer)
        
        // 读取模型信息
        val modelName = readText(buffer, globals.encoding)
        val modelNameEn = readText(buffer, globals.encoding)
        val comment = readText(buffer, globals.encoding)
        val commentEn = readText(buffer, globals.encoding)
        
        // 读取顶点数据
        val vertexCount = buffer.int
        val vertices = readVertices(buffer, vertexCount, globals)
        
        // 读取面数据
        val faceCount = buffer.int
        val indices = readIndices(buffer, faceCount, globals)
        
        // 读取纹理列表
        val textureCount = buffer.int
        val textureNames = readTextureNames(buffer, textureCount, globals)
        
        // 读取材质数据
        val materialCount = buffer.int
        val materials = readMaterials(buffer, materialCount, globals, textureNames)
        
        // 读取骨骼数据
        val boneCount = buffer.int
        val bones = readBones(buffer, boneCount, globals)
        
        // 构建 MmdModel
        return buildMmdModel(
            name = modelName.ifEmpty { modelNameEn },
            vertices = vertices,
            indices = indices,
            materials = materials,
            bones = bones,
            textureNames = textureNames
        )
    }

    /**
     * 读取文件头
     */
    private fun readHeader(buffer: ByteBuffer): PmxHeader {
        val magic = ByteArray(4)
        buffer.get(magic)
        val magicStr = String(magic, Charsets.US_ASCII)
        
        val version = buffer.float
        
        return PmxHeader(magicStr, version)
    }

    /**
     * 验证文件头
     */
    private fun validateHeader(header: PmxHeader) {
        if (header.magic != PMX_MAGIC) {
            throw IllegalArgumentException("无效的 PMX 文件：魔数不匹配（期望 '$PMX_MAGIC'，实际 '${header.magic}'）")
        }
        
        if (header.version !in SUPPORTED_VERSIONS) {
            throw IllegalArgumentException("不支持的 PMX 版本：${header.version}（支持 ${SUPPORTED_VERSIONS.joinToString()}）")
        }
    }

    /**
     * 读取全局设置
     */
    private fun readGlobals(buffer: ByteBuffer): PmxGlobals {
        val globalsCount = buffer.get().toInt()
        
        val encoding = buffer.get().toInt() // 0=UTF16LE, 1=UTF8
        val additionalVec4Count = buffer.get().toInt()
        val vertexIndexSize = buffer.get().toInt()
        val textureIndexSize = buffer.get().toInt()
        val materialIndexSize = buffer.get().toInt()
        val boneIndexSize = buffer.get().toInt()
        val morphIndexSize = buffer.get().toInt()
        val rigidBodyIndexSize = buffer.get().toInt()
        
        return PmxGlobals(
            encoding = encoding,
            additionalVec4Count = additionalVec4Count,
            vertexIndexSize = vertexIndexSize,
            textureIndexSize = textureIndexSize,
            materialIndexSize = materialIndexSize,
            boneIndexSize = boneIndexSize,
            morphIndexSize = morphIndexSize,
            rigidBodyIndexSize = rigidBodyIndexSize
        )
    }

    /**
     * 读取文本（根据编码）
     */
    private fun readText(buffer: ByteBuffer, encoding: Int): String {
        val length = buffer.int
        if (length == 0) return ""
        
        val bytes = ByteArray(length)
        buffer.get(bytes)
        
        val charset = if (encoding == 0) CHARSET_UTF16LE else CHARSET_UTF8
        return String(bytes, charset)
    }

    /**
     * 读取索引（根据大小）
     */
    private fun readIndex(buffer: ByteBuffer, size: Int): Int {
        return when (size) {
            1 -> buffer.get().toInt()
            2 -> buffer.short.toInt()
            4 -> buffer.int
            else -> -1
        }
    }

    /**
     * 读取顶点数据
     */
    private fun readVertices(buffer: ByteBuffer, count: Int, globals: PmxGlobals): VertexData {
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
            
            // 额外的 Vec4（跳过）
            for (j in 0 until globals.additionalVec4Count) {
                buffer.float
                buffer.float
                buffer.float
                buffer.float
            }
            
            // 骨骼权重类型
            val weightType = buffer.get().toInt()
            
            when (weightType) {
                0 -> { // BDEF1 - 单骨骼
                    val bone = readIndex(buffer, globals.boneIndexSize)
                    boneIndices[i * 4] = bone
                    boneWeights[i * 4] = 1f
                }
                1 -> { // BDEF2 - 双骨骼
                    val bone1 = readIndex(buffer, globals.boneIndexSize)
                    val bone2 = readIndex(buffer, globals.boneIndexSize)
                    val weight1 = buffer.float
                    boneIndices[i * 4] = bone1
                    boneIndices[i * 4 + 1] = bone2
                    boneWeights[i * 4] = weight1
                    boneWeights[i * 4 + 1] = 1f - weight1
                }
                2 -> { // BDEF4 - 四骨骼
                    val bone1 = readIndex(buffer, globals.boneIndexSize)
                    val bone2 = readIndex(buffer, globals.boneIndexSize)
                    val bone3 = readIndex(buffer, globals.boneIndexSize)
                    val bone4 = readIndex(buffer, globals.boneIndexSize)
                    val weight1 = buffer.float
                    val weight2 = buffer.float
                    val weight3 = buffer.float
                    val weight4 = buffer.float
                    boneIndices[i * 4] = bone1
                    boneIndices[i * 4 + 1] = bone2
                    boneIndices[i * 4 + 2] = bone3
                    boneIndices[i * 4 + 3] = bone4
                    boneWeights[i * 4] = weight1
                    boneWeights[i * 4 + 1] = weight2
                    boneWeights[i * 4 + 2] = weight3
                    boneWeights[i * 4 + 3] = weight4
                }
                3 -> { // SDEF - 球形混合（简化为 BDEF2）
                    val bone1 = readIndex(buffer, globals.boneIndexSize)
                    val bone2 = readIndex(buffer, globals.boneIndexSize)
                    val weight1 = buffer.float
                    // 跳过 SDEF 参数
                    buffer.float; buffer.float; buffer.float // C
                    buffer.float; buffer.float; buffer.float // R0
                    buffer.float; buffer.float; buffer.float // R1
                    boneIndices[i * 4] = bone1
                    boneIndices[i * 4 + 1] = bone2
                    boneWeights[i * 4] = weight1
                    boneWeights[i * 4 + 1] = 1f - weight1
                }
                4 -> { // QDEF - 四元数混合（简化为 BDEF4）
                    val bone1 = readIndex(buffer, globals.boneIndexSize)
                    val bone2 = readIndex(buffer, globals.boneIndexSize)
                    val bone3 = readIndex(buffer, globals.boneIndexSize)
                    val bone4 = readIndex(buffer, globals.boneIndexSize)
                    val weight1 = buffer.float
                    val weight2 = buffer.float
                    val weight3 = buffer.float
                    val weight4 = buffer.float
                    boneIndices[i * 4] = bone1
                    boneIndices[i * 4 + 1] = bone2
                    boneIndices[i * 4 + 2] = bone3
                    boneIndices[i * 4 + 3] = bone4
                    boneWeights[i * 4] = weight1
                    boneWeights[i * 4 + 1] = weight2
                    boneWeights[i * 4 + 2] = weight3
                    boneWeights[i * 4 + 3] = weight4
                }
            }
            
            // 边缘倍率
            buffer.float
        }
        
        return VertexData(positions, normals, texCoords, boneIndices, boneWeights)
    }

    /**
     * 读取面索引数据
     */
    private fun readIndices(buffer: ByteBuffer, count: Int, globals: PmxGlobals): IntArray {
        val indices = IntArray(count)
        for (i in 0 until count) {
            indices[i] = readIndex(buffer, globals.vertexIndexSize)
        }
        return indices
    }

    /**
     * 读取纹理名称列表
     */
    private fun readTextureNames(buffer: ByteBuffer, count: Int, globals: PmxGlobals): List<String> {
        val names = mutableListOf<String>()
        for (i in 0 until count) {
            names.add(readText(buffer, globals.encoding))
        }
        return names
    }

    /**
     * 读取材质数据
     */
    private fun readMaterials(
        buffer: ByteBuffer,
        count: Int,
        globals: PmxGlobals,
        textureNames: List<String>
    ): List<Material> {
        val materials = mutableListOf<Material>()
        var indexOffset = 0
        
        for (i in 0 until count) {
            val name = readText(buffer, globals.encoding)
            val nameEn = readText(buffer, globals.encoding)
            
            // 漫反射颜色 (r, g, b, a)
            val diffuseR = buffer.float
            val diffuseG = buffer.float
            val diffuseB = buffer.float
            val diffuseA = buffer.float
            
            // 镜面反射颜色 (r, g, b)
            val specularR = buffer.float
            val specularG = buffer.float
            val specularB = buffer.float
            
            // 镜面反射强度
            val specularPower = buffer.float
            
            // 环境光颜色 (r, g, b)
            val ambientR = buffer.float
            val ambientG = buffer.float
            val ambientB = buffer.float
            
            // 绘制标志（跳过）
            buffer.get()
            
            // 边缘颜色 (r, g, b, a)
            buffer.float; buffer.float; buffer.float; buffer.float
            
            // 边缘大小
            buffer.float
            
            // 纹理索引
            val textureIndex = readIndex(buffer, globals.textureIndexSize)
            
            // 环境纹理索引（跳过）
            readIndex(buffer, globals.textureIndexSize)
            
            // 环境混合模式（跳过）
            buffer.get()
            
            // Toon 引用（跳过）
            buffer.get()
            val toonIndex = readIndex(buffer, globals.textureIndexSize)
            
            // 备注
            readText(buffer, globals.encoding)
            
            // 面索引数量
            val faceVertCount = buffer.int
            
            val material = Material(
                name = name.ifEmpty { nameEn }.ifEmpty { "Material_$i" },
                diffuseColor = Vector4(diffuseR, diffuseG, diffuseB, diffuseA),
                specularColor = Vector3(specularR, specularG, specularB),
                specularPower = specularPower,
                ambientColor = Vector3(ambientR, ambientG, ambientB),
                textureIndex = if (textureIndex >= 0 && textureIndex < textureNames.size) textureIndex else -1,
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
    private fun readBones(buffer: ByteBuffer, count: Int, globals: PmxGlobals): List<Bone> {
        val bones = mutableListOf<Bone>()
        
        for (i in 0 until count) {
            val name = readText(buffer, globals.encoding)
            val nameEn = readText(buffer, globals.encoding)
            
            // 骨骼位置 (x, y, z)
            val x = buffer.float
            val y = buffer.float
            val z = buffer.float
            
            // 父骨骼索引
            val parentIndex = readIndex(buffer, globals.boneIndexSize)
            
            // 变形层级（跳过）
            buffer.int
            
            // 骨骼标志（跳过）
            val flags = buffer.short.toInt()
            
            // 根据标志读取不同的数据
            if ((flags and 0x0001) != 0) {
                // 连接到骨骼
                readIndex(buffer, globals.boneIndexSize)
            } else {
                // 偏移位置
                buffer.float; buffer.float; buffer.float
            }
            
            // 其他标志相关数据（简化处理，跳过）
            // 0x0100: 旋转继承, 0x0200: 移动继承
            if ((flags and 0x0100) != 0 || (flags and 0x0200) != 0) {
                readIndex(buffer, globals.boneIndexSize) // 继承父骨骼索引
                buffer.float // 继承权重
            }
            
            // 0x0400: 固定轴
            if ((flags and 0x0400) != 0) {
                buffer.float; buffer.float; buffer.float // 轴向量
            }
            
            // 0x0800: 局部轴
            if ((flags and 0x0800) != 0) {
                buffer.float; buffer.float; buffer.float // X轴向量
                buffer.float; buffer.float; buffer.float // Z轴向量
            }
            
            // 0x1000: 外部父变形
            if ((flags and 0x1000) != 0) {
                buffer.int // 外部父键值
            }
            
            // 0x0020: IK
            if ((flags and 0x0020) != 0) {
                val ikTargetIndex = readIndex(buffer, globals.boneIndexSize)
                val ikLoopCount = buffer.int
                val ikLimitAngle = buffer.float
                val ikLinkCount = buffer.int
                for (j in 0 until ikLinkCount) {
                    readIndex(buffer, globals.boneIndexSize) // IK链接骨骼索引
                    val hasLimits = buffer.get().toInt()
                    if (hasLimits != 0) {
                        buffer.float; buffer.float; buffer.float // 最小限制
                        buffer.float; buffer.float; buffer.float // 最大限制
                    }
                }
            }
            
            val bone = Bone(
                name = name.ifEmpty { nameEn },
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
        
        for (bone in bones) {
            if (bone.parentIndex >= 0 && bone.parentIndex < bones.size) {
                childrenMap.getOrPut(bone.parentIndex) { mutableListOf() }.add(bone.index)
            }
        }
        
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
        bones: List<Bone>,
        textureNames: List<String> = emptyList()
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
            textures = emptyList(),
            textureNames = textureNames
        )
    }

    /**
     * PMX 文件头
     */
    private data class PmxHeader(
        val magic: String,
        val version: Float
    )

    /**
     * PMX 全局设置
     */
    private data class PmxGlobals(
        val encoding: Int,
        val additionalVec4Count: Int,
        val vertexIndexSize: Int,
        val textureIndexSize: Int,
        val materialIndexSize: Int,
        val boneIndexSize: Int,
        val morphIndexSize: Int,
        val rigidBodyIndexSize: Int
    )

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

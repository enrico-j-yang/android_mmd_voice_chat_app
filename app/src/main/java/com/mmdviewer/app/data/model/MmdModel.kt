package com.mmdviewer.app.data.model

/**
 * MMD 模型数据结构
 * 包含模型的所有几何数据、材质、骨骼和纹理信息
 *
 * @property name 模型名称
 * @property vertices 顶点位置数据（x, y, z 交错存储）
 * @property normals 法线数据（nx, ny, nz 交错存储）
 * @property texCoords 纹理坐标数据（u, v 交错存储）
 * @property boneIndices 骨骼索引数据（每个顶点最多 4 个骨骼索引）
 * @property boneWeights 骨骼权重数据（每个顶点最多 4 个骨骼权重）
 * @property indices 面索引数据（三角形索引）
 * @property materials 材质列表
 * @property bones 骨骼列表
 * @property textures 纹理列表
 * @property textureNames 纹理名称列表（从模型文件中读取的纹理文件名）
 */
data class MmdModel(
    val name: String,
    val vertices: FloatArray,
    val normals: FloatArray,
    val texCoords: FloatArray,
    val boneIndices: IntArray,
    val boneWeights: FloatArray,
    val indices: IntArray,
    val materials: List<Material>,
    val bones: List<Bone>,
    val textures: List<Texture>,
    val textureNames: List<String> = emptyList()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as MmdModel

        if (name != other.name) return false
        if (!vertices.contentEquals(other.vertices)) return false
        if (!normals.contentEquals(other.normals)) return false
        if (!texCoords.contentEquals(other.texCoords)) return false
        if (!boneIndices.contentEquals(other.boneIndices)) return false
        if (!boneWeights.contentEquals(other.boneWeights)) return false
        if (!indices.contentEquals(other.indices)) return false
        if (materials != other.materials) return false
        if (bones != other.bones) return false
        if (textures != other.textures) return false
        if (textureNames != other.textureNames) return false

        return true
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + vertices.contentHashCode()
        result = 31 * result + normals.contentHashCode()
        result = 31 * result + texCoords.contentHashCode()
        result = 31 * result + boneIndices.contentHashCode()
        result = 31 * result + boneWeights.contentHashCode()
        result = 31 * result + indices.contentHashCode()
        result = 31 * result + materials.hashCode()
        result = 31 * result + bones.hashCode()
        result = 31 * result + textures.hashCode()
        result = 31 * result + textureNames.hashCode()
        return result
    }
}

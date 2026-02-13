package com.mmdviewer.app.data.model

/**
 * 骨骼数据结构
 * 表示模型骨骼层级结构中的一个骨骼节点
 *
 * @property name 骨骼名称（日文或英文）
 * @property index 骨骼索引（在骨骼数组中的位置）
 * @property parentIndex 父骨骼索引（-1 表示根骨骼）
 * @property position 骨骼在模型空间中的初始位置
 * @property children 子骨骼索引列表
 */
data class Bone(
    val name: String,
    val index: Int,
    val parentIndex: Int,
    val position: Vector3,
    val children: List<Int> = emptyList()
)

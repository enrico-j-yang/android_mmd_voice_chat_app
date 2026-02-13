package com.mmdviewer.app.data.model

/**
 * VMD 动作数据结构
 * 包含模型动画的所有关键帧数据
 *
 * @property name 动作名称
 * @property boneKeyframes 骨骼关键帧映射（骨骼名称 -> 关键帧列表）
 * @property morphKeyframes 表情关键帧映射（表情名称 -> 关键帧列表）
 * @property duration 动作总时长（秒）
 */
data class VmdMotion(
    val name: String,
    val boneKeyframes: Map<String, List<BoneKeyframe>>,
    val morphKeyframes: Map<String, List<MorphKeyframe>>,
    val duration: Float
)

package com.mmdviewer.app.data.source

import com.mmdviewer.app.data.model.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import kotlin.math.max

/**
 * VMD 格式解析器
 * 解析 Vocaloid Motion Data 格式的动作文件
 * 
 * VMD 格式规范：
 * - 文件头：魔数 "Vocaloid Motion Data" + 版本
 * - 模型名称
 * - 骨骼关键帧数据
 * - 表情关键帧数据
 * - 相机关键帧数据
 * - 光照关键帧数据
 */
class VmdParser @Inject constructor() {

    companion object {
        private const val VMD_MAGIC = "Vocaloid Motion Data 0002"
        private const val VMD_MAGIC_OLD = "Vocaloid Motion Data file"
        
        // 字符串编码（Shift-JIS）
        // Android 默认不包含 Shift-JIS，需要使用 charset 方法
        private const val CHARSET_NAME = "Shift_JIS"
        
        // 帧率
        private const val FRAME_RATE = 30f
    }

    /**
     * 解析 VMD 文件
     * 
     * @param data VMD 文件的字节数据
     * @return 解析后的 VMD 动作
     * @throws IllegalArgumentException 如果文件格式无效
     */
    fun parse(data: ByteArray): VmdMotion {
        val buffer = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
        
        // 读取文件头
        val header = readHeader(buffer)
        validateHeader(header)
        
        // 读取模型名称
        val modelName = readString(buffer, 20)
        
        // 读取骨骼关键帧
        val boneKeyframeCount = buffer.int
        val boneKeyframes = readBoneKeyframes(buffer, boneKeyframeCount)
        
        // 读取表情关键帧
        val morphKeyframeCount = buffer.int
        val morphKeyframes = readMorphKeyframes(buffer, morphKeyframeCount)
        
        // 计算动作总时长
        val duration = calculateDuration(boneKeyframes, morphKeyframes)
        
        return VmdMotion(
            name = modelName,
            boneKeyframes = boneKeyframes,
            morphKeyframes = morphKeyframes,
            duration = duration
        )
    }

    /**
     * 读取文件头
     */
    private fun readHeader(buffer: ByteBuffer): String {
        val magic = ByteArray(30)
        buffer.get(magic)
        
        // 找到第一个 null 字符
        val nullIndex = magic.indexOf(0)
        val actualLength = if (nullIndex >= 0) nullIndex else 30
        
        return String(magic, 0, actualLength, Charsets.US_ASCII)
    }

    /**
     * 验证文件头
     */
    private fun validateHeader(header: String) {
        if (header != VMD_MAGIC && header != VMD_MAGIC_OLD) {
            throw IllegalArgumentException("无效的 VMD 文件：魔数不匹配")
        }
    }

    /**
     * 读取固定长度字符串
     * 使用 Shift-JIS 编码解析日文字符
     */
    private fun readString(buffer: ByteBuffer, length: Int): String {
        val bytes = ByteArray(length)
        buffer.get(bytes)
        
        // 找到第一个 null 字符
        val nullIndex = bytes.indexOf(0)
        val actualLength = if (nullIndex >= 0) nullIndex else length
        
        return try {
            // 尝试使用 Shift-JIS 解码
            String(bytes, 0, actualLength, charset(CHARSET_NAME)).trim()
        } catch (e: Exception) {
            // 如果 Shift-JIS 不可用，回退到 UTF-8
            String(bytes, 0, actualLength, Charsets.UTF_8).trim()
        }
    }

    /**
     * 读取骨骼关键帧数据
     */
    private fun readBoneKeyframes(buffer: ByteBuffer, count: Int): Map<String, List<BoneKeyframe>> {
        val keyframesMap = mutableMapOf<String, MutableList<BoneKeyframe>>()
        
        for (i in 0 until count) {
            // 骨骼名称
            val boneName = readString(buffer, 15)
            
            // 帧号
            val frameNumber = buffer.int
            
            // 位置 (x, y, z)
            val x = buffer.float
            val y = buffer.float
            val z = buffer.float
            
            // 旋转（四元数 x, y, z, w）
            val qx = buffer.float
            val qy = buffer.float
            val qz = buffer.float
            val qw = buffer.float
            
            // 插值曲线参数（64 字节）
            val interpolation = readInterpolation(buffer)
            
            val keyframe = BoneKeyframe(
                frameNumber = frameNumber,
                position = Vector3(x, y, z),
                rotation = Quaternion(qx, qy, qz, qw),
                interpolation = interpolation
            )
            
            keyframesMap.getOrPut(boneName) { mutableListOf() }.add(keyframe)
        }
        
        // 按帧号排序
        return keyframesMap.mapValues { (_, keyframes) ->
            keyframes.sortedBy { it.frameNumber }
        }
    }

    /**
     * 读取插值曲线参数
     * VMD 使用 64 字节存储插值参数，包含 X, Y, Z, R 四个通道的贝塞尔曲线参数
     */
    private fun readInterpolation(buffer: ByteBuffer): Interpolation {
        val interpolationData = ByteArray(64)
        buffer.get(interpolationData)
        
        // VMD 插值参数布局：
        // X_x1, Y_x1, Z_x1, R_x1, X_y1, Y_y1, Z_y1, R_y1, ...
        // 我们使用 X 通道的参数作为默认插值
        val x1 = (interpolationData[0].toInt() and 0xFF) / 127f
        val x2 = (interpolationData[8].toInt() and 0xFF) / 127f
        val y1 = (interpolationData[4].toInt() and 0xFF) / 127f
        val y2 = (interpolationData[12].toInt() and 0xFF) / 127f
        
        return Interpolation(x1, y1, x2, y2)
    }

    /**
     * 读取表情关键帧数据
     */
    private fun readMorphKeyframes(buffer: ByteBuffer, count: Int): Map<String, List<MorphKeyframe>> {
        val keyframesMap = mutableMapOf<String, MutableList<MorphKeyframe>>()
        
        for (i in 0 until count) {
            // 表情名称
            val morphName = readString(buffer, 15)
            
            // 帧号
            val frameNumber = buffer.int
            
            // 权重
            val weight = buffer.float
            
            val keyframe = MorphKeyframe(
                frameNumber = frameNumber,
                weight = weight
            )
            
            keyframesMap.getOrPut(morphName) { mutableListOf() }.add(keyframe)
        }
        
        // 按帧号排序
        return keyframesMap.mapValues { (_, keyframes) ->
            keyframes.sortedBy { it.frameNumber }
        }
    }

    /**
     * 计算动作总时长
     */
    private fun calculateDuration(
        boneKeyframes: Map<String, List<BoneKeyframe>>,
        morphKeyframes: Map<String, List<MorphKeyframe>>
    ): Float {
        var maxFrame = 0
        
        // 找到骨骼关键帧的最大帧号
        for (keyframes in boneKeyframes.values) {
            if (keyframes.isNotEmpty()) {
                maxFrame = max(maxFrame, keyframes.last().frameNumber)
            }
        }
        
        // 找到表情关键帧的最大帧号
        for (keyframes in morphKeyframes.values) {
            if (keyframes.isNotEmpty()) {
                maxFrame = max(maxFrame, keyframes.last().frameNumber)
            }
        }
        
        // 转换为秒
        return maxFrame / FRAME_RATE
    }
}

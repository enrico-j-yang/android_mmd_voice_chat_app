package com.mmdviewer.app.data.source

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import java.io.ByteArrayOutputStream

/**
 * ZipDataSource 单元测试
 */
class ZipDataSourceTest {

    private lateinit var zipDataSource: ZipDataSource

    @Before
    fun setup() {
        zipDataSource = ZipDataSource()
    }

    @Test
    fun `extractZip extracts valid files`() {
        // 创建测试 ZIP 文件
        val zipData = createTestZip(
            "model.pmx" to "test model data".toByteArray(),
            "motion.vmd" to "test motion data".toByteArray(),
            "texture.png" to "test texture data".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))

        assertEquals(3, zipContent.getFileNames().size)
        assertTrue(zipContent.containsFile("model.pmx"))
        assertTrue(zipContent.containsFile("motion.vmd"))
        assertTrue(zipContent.containsFile("texture.png"))
    }

    @Test
    fun `extractZip filters unsupported files`() {
        val zipData = createTestZip(
            "model.pmx" to "test".toByteArray(),
            "readme.txt" to "readme".toByteArray(),
            "data.xml" to "xml".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))

        // 只应该保留 .pmx 文件
        assertEquals(1, zipContent.getFileNames().size)
        assertTrue(zipContent.containsFile("model.pmx"))
        assertFalse(zipContent.containsFile("readme.txt"))
    }

    @Test
    fun `extractZip handles nested directories`() {
        val zipData = createTestZip(
            "models/character.pmd" to "model".toByteArray(),
            "motions/dance.vmd" to "motion".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))

        // 应该使用简单文件名
        assertTrue(zipContent.containsFile("character.pmd"))
        assertTrue(zipContent.containsFile("dance.vmd"))
    }

    @Test(expected = SecurityException::class)
    fun `extractZip rejects path traversal attack`() {
        val zipData = createTestZip(
            "../../../etc/passwd" to "malicious".toByteArray()
        )

        zipDataSource.extractZip(ByteArrayInputStream(zipData))
    }

    @Test
    fun `identifyModelFiles finds PMD and PMX files`() {
        val zipData = createTestZip(
            "model1.pmd" to "pmd".toByteArray(),
            "model2.pmx" to "pmx".toByteArray(),
            "motion.vmd" to "vmd".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))
        val modelFiles = zipDataSource.identifyModelFiles(zipContent)

        assertEquals(2, modelFiles.size)
        assertTrue(modelFiles.any { it.first == "model1.pmd" })
        assertTrue(modelFiles.any { it.first == "model2.pmx" })
    }

    @Test
    fun `identifyMotionFiles finds VMD files`() {
        val zipData = createTestZip(
            "model.pmx" to "model".toByteArray(),
            "dance.vmd" to "motion1".toByteArray(),
            "walk.vmd" to "motion2".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))
        val motionFiles = zipDataSource.identifyMotionFiles(zipContent)

        assertEquals(2, motionFiles.size)
        assertTrue(motionFiles.contains("dance.vmd"))
        assertTrue(motionFiles.contains("walk.vmd"))
    }

    @Test
    fun `identifyTextureFiles finds image files`() {
        val zipData = createTestZip(
            "texture1.png" to "png".toByteArray(),
            "texture2.jpg" to "jpg".toByteArray(),
            "texture3.bmp" to "bmp".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))
        val textureFiles = zipDataSource.identifyTextureFiles(zipContent)

        assertEquals(3, textureFiles.size)
        assertTrue(textureFiles.contains("texture1.png"))
        assertTrue(textureFiles.contains("texture2.jpg"))
        assertTrue(textureFiles.contains("texture3.bmp"))
    }

    @Test
    fun `getFilesByExtension filters correctly`() {
        val zipData = createTestZip(
            "file1.png" to "png1".toByteArray(),
            "file2.png" to "png2".toByteArray(),
            "file3.jpg" to "jpg".toByteArray()
        )

        val zipContent = zipDataSource.extractZip(ByteArrayInputStream(zipData))
        val pngFiles = zipContent.getFilesByExtension(".png")

        assertEquals(2, pngFiles.size)
        assertTrue(pngFiles.containsKey("file1.png"))
        assertTrue(pngFiles.containsKey("file2.png"))
    }

    /**
     * 创建测试用的 ZIP 文件
     */
    private fun createTestZip(vararg files: Pair<String, ByteArray>): ByteArray {
        val outputStream = ByteArrayOutputStream()
        ZipOutputStream(outputStream).use { zipStream ->
            for ((fileName, data) in files) {
                val entry = ZipEntry(fileName)
                zipStream.putNextEntry(entry)
                zipStream.write(data)
                zipStream.closeEntry()
            }
        }
        return outputStream.toByteArray()
    }
}

package com.mmdviewer.app.data.model

import org.junit.Assert.*
import org.junit.Test

/**
 * ModelFormat 单元测试
 */
class ModelFormatTest {

    @Test
    fun `fromFileName recognizes PMD files`() {
        assertEquals(ModelFormat.PMD, ModelFormat.fromFileName("model.pmd"))
        assertEquals(ModelFormat.PMD, ModelFormat.fromFileName("MODEL.PMD"))
        assertEquals(ModelFormat.PMD, ModelFormat.fromFileName("character.Pmd"))
    }

    @Test
    fun `fromFileName recognizes PMX files`() {
        assertEquals(ModelFormat.PMX, ModelFormat.fromFileName("model.pmx"))
        assertEquals(ModelFormat.PMX, ModelFormat.fromFileName("MODEL.PMX"))
        assertEquals(ModelFormat.PMX, ModelFormat.fromFileName("character.Pmx"))
    }

    @Test
    fun `fromFileName returns UNKNOWN for unsupported files`() {
        assertEquals(ModelFormat.UNKNOWN, ModelFormat.fromFileName("model.obj"))
        assertEquals(ModelFormat.UNKNOWN, ModelFormat.fromFileName("model.fbx"))
        assertEquals(ModelFormat.UNKNOWN, ModelFormat.fromFileName("readme.txt"))
        assertEquals(ModelFormat.UNKNOWN, ModelFormat.fromFileName(""))
    }

    @Test
    fun `fromFileName handles files with paths`() {
        assertEquals(ModelFormat.PMD, ModelFormat.fromFileName("models/character.pmd"))
        assertEquals(ModelFormat.PMX, ModelFormat.fromFileName("/path/to/model.pmx"))
        assertEquals(ModelFormat.PMX, ModelFormat.fromFileName("C:\\models\\character.pmx"))
    }
}

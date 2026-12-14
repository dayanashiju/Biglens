package com.example.easyread

import com.example.easyread.speech.SpeechController
import com.example.easyread.utils.ProductDetailExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductDetailExtractorTest {

    @Test
    fun `extracts grocery label fields accurately without guessing`() {
        val sampleLabel = """
            SPICED OAT BISCUITS
            Net Wt: 250 g
            MRP: Rs. 85.00
            MFG DATE: 14/08/2026
            BEST BEFORE: 14/02/2027
            Ingredients: Whole wheat flour, oats, sugar, vegetable oil, cardamom.
            Allergen Advice: Contains wheat and milk solids. May contain nuts.
        """.trimIndent()

        val summary = ProductDetailExtractor.extract(sampleLabel)

        assertTrue(summary.price.isDetected)
        assertTrue(summary.price.detectedValue!!.contains("85.00"))
        assertTrue(summary.manufacturingDate.isDetected)
        assertTrue(summary.manufacturingDate.detectedValue!!.contains("14/08/2026"))
        assertTrue(summary.expiryDate.isDetected)
        assertTrue(summary.expiryDate.detectedValue!!.contains("14/02/2027"))
        assertTrue(summary.netQuantity.isDetected)
        assertTrue(summary.netQuantity.detectedValue!!.contains("250 g"))
        assertTrue(summary.ingredients.isDetected)
        assertTrue(summary.allergens.isDetected)
        assertFalse(summary.looksLikeMedicine)
    }

    @Test
    fun `detects medicine label keywords and leaves missing fields undetected`() {
        val medicineLabel = """
            Paracetamol Tablets IP 500 mg
            EXP: 10/2028
            Dosage: As directed by the physician.
            Keep out of reach of children.
        """.trimIndent()

        val summary = ProductDetailExtractor.extract(medicineLabel)

        assertTrue(summary.looksLikeMedicine)
        assertTrue(summary.expiryDate.isDetected)
        assertNull(summary.price.detectedValue)
        assertNull(summary.manufacturingDate.detectedValue)
        assertNull(summary.allergens.detectedValue)
    }

    @Test
    fun `empty input produces no detections`() {
        val summary = ProductDetailExtractor.extract("   ")
        assertEquals(0, summary.detectedCount)
        assertFalse(summary.looksLikeMedicine)
    }

    @Test
    fun `speech splitter preserves natural lines and sentences for pause and resume`() {
        val text = "First line.\nSecond sentence! Third sentence?\nFourth line"
        val chunks = SpeechController.splitIntoSpeakableChunks(text)

        assertEquals(4, chunks.size)
        assertEquals("First line.", chunks[0])
        assertEquals("Second sentence!", chunks[1])
        assertEquals("Third sentence?", chunks[2])
        assertEquals("Fourth line", chunks[3])
        assertNotNull(chunks)
    }
}

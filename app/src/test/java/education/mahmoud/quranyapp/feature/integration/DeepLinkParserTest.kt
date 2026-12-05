package education.mahmoud.quranyapp.feature.integration

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLinkParserTest {

    @Test
    fun `parse ayah deep link`() {
        val dest = DeepLinkParser.parse("qurany://ayah/2/255")
        assertEquals(DeepLinkParser.Destination.OpenAyah(2, 255), dest)
    }

    @Test
    fun `parse surah deep link`() {
        assertEquals(DeepLinkParser.Destination.OpenSurah(1), DeepLinkParser.parse("qurany://surah/1"))
    }

    @Test
    fun `parse search deep link`() {
        assertEquals(
            DeepLinkParser.Destination.Search("الرحمن"),
            DeepLinkParser.parse("qurany://search?q=%D8%A7%D9%84%D8%B1%D8%AD%D9%85%D9%86"),
        )
    }

    @Test
    fun `parse continue reading`() {
        assertEquals(DeepLinkParser.Destination.ContinueReading, DeepLinkParser.parse("qurany://continue-reading"))
    }

    @Test
    fun `parse listen with reciter`() {
        val dest = DeepLinkParser.parse("qurany://listen/18?reciter=ar.alafasy")
        assertEquals(DeepLinkParser.Destination.PlayRecitation(18, "ar.alafasy"), dest)
    }

    @Test
    fun `reject unknown host`() {
        assertEquals(DeepLinkParser.Destination.Unrecognized, DeepLinkParser.parse("qurany://unknown/1"))
    }

    @Test
    fun `reject incomplete ayah path`() {
        assertTrue(DeepLinkParser.parse("qurany://ayah/2") is DeepLinkParser.Destination.Unrecognized)
    }
}
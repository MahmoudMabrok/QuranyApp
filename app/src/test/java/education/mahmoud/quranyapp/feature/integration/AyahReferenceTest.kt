package education.mahmoud.quranyapp.feature.integration

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AyahReferenceTest {

  /** Al-Fatiha has 7 ayahs in the standard Madinah mushaf. */
    private val fatihaMax = 7

    @Test
    fun `valid surah ayah`() {
        val result = AyahReference.validateSurahAyah(1, 7, fatihaMax)
        assertEquals(AyahReference.Result.ValidSurahAyah(1, 7), result)
    }

    @Test
    fun `invalid surah`() {
        assertTrue(AyahReference.validateSurahAyah(0, 1, fatihaMax) is AyahReference.Result.InvalidSurah)
        assertTrue(AyahReference.validateSurahAyah(115, 1, fatihaMax) is AyahReference.Result.InvalidSurah)
    }

    @Test
    fun `invalid ayah`() {
        val result = AyahReference.validateSurahAyah(1, 8, fatihaMax)
        assertEquals(AyahReference.Result.InvalidAyah(1, 8, fatihaMax), result)
    }

    @Test
    fun `page bounds`() {
        assertEquals(AyahReference.Result.ValidPage(604), AyahReference.validatePage(604))
        assertEquals(AyahReference.Result.InvalidPage, AyahReference.validatePage(605))
    }
}
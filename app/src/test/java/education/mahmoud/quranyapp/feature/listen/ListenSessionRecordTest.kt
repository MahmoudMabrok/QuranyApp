package education.mahmoud.quranyapp.feature.listen

import org.junit.Assert.assertEquals
import org.junit.Test

class ListenSessionRecordTest {

    @Test
    fun toForm_restoresMemorizationSession() {
        val session = ListenSessionRecord(
            id = "1",
            listenMode = ListenMode.MEMORIZATION,
            startSura = 1,
            startAyah = 1,
            endSura = 1,
            endAyah = 3,
            reciterIds = listOf(Reciter.ALAFASY.id),
            createdAt = 1,
            memAyahRepeat = 5,
            memGroupRepeat = 2,
            memRangeRepeat = 2,
        )
        val form = session.toForm()
        assertEquals(ListenMode.MEMORIZATION, form.listenMode)
        assertEquals(setOf(Reciter.ALAFASY), form.selectedReciters)
        assertEquals("5", form.memAyahRepeat)
    }

    @Test
    fun toForm_restoresStandardSession() {
        val session = ListenSessionRecord(
            id = "2",
            listenMode = ListenMode.STANDARD,
            startSura = 2,
            startAyah = 1,
            endSura = 2,
            endAyah = 5,
            reciterIds = listOf(Reciter.ALAFASY.id, Reciter.HUSARY.id),
            createdAt = 2,
            repeatEach = 3,
            repeatAll = 2,
            sessionMode = SessionMode.PER_AYAH,
            chunkSize = 20,
        )
        val form = session.toForm()
        assertEquals(ListenMode.STANDARD, form.listenMode)
        assertEquals(setOf(Reciter.ALAFASY, Reciter.HUSARY), form.selectedReciters)
        assertEquals("3", form.repeatEach)
        assertEquals(SessionMode.PER_AYAH, form.sessionMode)
    }

    @Test
    fun migratesLegacyMemorizationPreset() {
        val legacy = ListenMemorizationPreset(
            id = "x",
            startSura = 1,
            startAyah = 2,
            endSura = 1,
            endAyah = 4,
            reciterId = Reciter.HUSARY.id,
            ayahRepeat = 4,
            groupRepeat = 1,
            rangeRepeat = 2,
            createdAt = 99,
        )
        val session = ListenSessionRecord.fromMemorizationPreset(legacy)
        assertEquals(legacy.toForm(), session.toForm())
    }
}
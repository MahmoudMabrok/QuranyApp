package education.mahmoud.quranyapp.feature.listen

import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.listen.playback.PlaybackQueue
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackQueueTest {
    @After
    fun clear() {
        PlaybackQueue.entries = emptyList()
    }

    @Test
    fun resolvesTheActualRepeatAndReciterAfterReconnecting() {
        val ayah = AyahItem(ayahIndex = 1902, pageNum = 267, text = "")
        val reciters = listOf(Reciter.SUDAIS, Reciter.HUSARY)
        val items = ListenInput.sessionPlaylist(listOf(ayah), reciters, SessionMode.PER_AYAH, 10)
        PlaybackQueue.entries = ListenInput.playlist(items, repeatEach = 2, repeatAll = 2)
        assertEquals(ayah to Reciter.HUSARY, PlaybackQueue.resolve(3, "3:1902:ar.husary"))
        assertEquals(ayah to Reciter.SUDAIS, PlaybackQueue.resolve(4, "4:1902:ar.abdurrahmaansudais"))
        assertNull(PlaybackQueue.resolve(3, "2:1902:ar.husary"))
        assertNull(PlaybackQueue.resolve(3, "3:1903:ar.husary"))
        assertNull(PlaybackQueue.resolve(3, "3:1902:ar.alafasy"))
        assertNull(PlaybackQueue.resolve(-1, null))
        clear()
        assertNull(PlaybackQueue.resolve(3, "3:1902:ar.husary"))
    }

    @Test
    fun anNahlMemorizationKeepsEveryAyahLinkAndPass() {
        val ayahs = (1..5).map {
            AyahItem(ayahIndex = 1901 + it, pageNum = 267, surahIndex = 16, ayahInSurahIndex = it, text = "")
        }
        val range = ListenInput.Range(
            16, 1, 16, 5, 1, 1, ListenMode.MEMORIZATION, 2, 2, 2, SessionMode.FULL, 10, listOf(Reciter.SUDAIS),
        )
        PlaybackQueue.entries = ListenInput.buildPlaybackQueue(ayahs, range)
        val expected = listOf(
            1, 1,
            2, 2, 1, 2, 1, 2,
            3, 3, 1, 2, 3, 1, 2, 3,
            4, 4, 1, 2, 3, 4, 1, 2, 3, 4,
            5, 5, 1, 2, 3, 4, 5, 1, 2, 3, 4, 5,
        )
        val actual = PlaybackQueue.entries.mapIndexed { index, (ayah, reciter) ->
            val id = PlaybackQueue.mediaId(index, ayah, reciter)
            PlaybackQueue.resolve(index, id)?.first?.ayahInSurahIndex
        }
        assertEquals(expected + expected, actual)
    }
}

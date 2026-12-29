package education.mahmoud.quranyapp.feature.listen

import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class AudioStorageTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun write(reciter: Reciter, name: String, size: Int) {
        File(tmp.root, reciter.id).apply { mkdirs() }.resolve(name).writeBytes(ByteArray(size))
    }

    @Test
    fun `usage counts mp3 files per reciter and ignores partial downloads`() {
        write(Reciter.ALAFASY, "1.mp3", 100)
        write(Reciter.ALAFASY, "2.mp3", 50)
        write(Reciter.ALAFASY, "3.mp3.part", 999)
        write(Reciter.HUSARY, "1.mp3", 10)

        val usage = AudioStorage(tmp.root).usage()

        assertEquals(
            listOf(
                ReciterDownloads(Reciter.ALAFASY, listOf(1, 2), 150),
                ReciterDownloads(Reciter.HUSARY, listOf(1), 10),
            ),
            usage,
        )
        assertEquals(160L, AudioStorage(tmp.root).totalBytes())
    }

    @Test
    fun `delete removes one reciter and deleteAll removes everything`() {
        write(Reciter.ALAFASY, "1.mp3", 100)
        write(Reciter.HUSARY, "1.mp3", 10)
        val storage = AudioStorage(tmp.root)

        assertTrue(storage.delete(Reciter.ALAFASY))
        assertFalse(File(tmp.root, Reciter.ALAFASY.id).exists())
        assertEquals(listOf(ReciterDownloads(Reciter.HUSARY, listOf(1), 10)), storage.usage())

        assertTrue(storage.deleteAll())
        assertTrue(storage.usage().isEmpty())
    }

    // startIndex is the page number, not the global ayah offset.
    private val suras = listOf(SuraItem(2, 2, 286, "البقرة"), SuraItem(1, 1, 7, "الفاتحة"))

    @Test
    fun `groups full suras and sparse ranges in Quran order ignoring invalid names`() {
        for (i in listOf(293, 10, 9, 8, 12, 7, 6, 5, 4, 3, 2, 1)) write(Reciter.ALAFASY, "$i.mp3", 1)
        for (name in listOf("0.mp3", "08.mp3", "9", "-1.mp3", "6237.mp3", "abc.mp3", "11.mp3.part")) {
            write(Reciter.ALAFASY, name, 20)
        }
        val usage = AudioStorage(tmp.root).usage().single()
        assertEquals(12L, usage.bytes)
        assertEquals(12, usage.files)
        val chapters = usage.bySura(suras)
        assertEquals(listOf("الفاتحة", "البقرة"), chapters.map { it.name })
        assertTrue(chapters.first().complete)
        assertFalse(chapters.last().complete)
        assertEquals(listOf(1, 2, 3, 5, 286), chapters.last().ayahs)
        assertEquals("\u20661–3\u2069، 5، 286", ayahRanges(chapters.last().ayahs))
        assertTrue(usage.bySura(suras.take(1)).isEmpty())
    }

    @Test
    fun `range removes only confirmed files and keeps other reciters and new downloads`() {
        val storage = AudioStorage(tmp.root)
        for (i in listOf(7, 8, 9, 11, 12)) write(Reciter.HUSARY, "$i.mp3", 10)
        write(Reciter.ALAFASY, "9.mp3", 4)
        write(Reciter.HUSARY, "10.mp3.part", 20)
        val chapter = storage.usage().last().bySura(suras).last()
        val target = DownloadDeletion.Ayahs(Reciter.HUSARY, chapter, 2, 4)
        assertEquals(listOf(2, 4), target.selected)
        write(Reciter.HUSARY, "10.mp3", 10)
        assertTrue(storage.delete(target))
        assertEquals(listOf(7, 8, 10, 12), storage.usage().last().indices)
        assertEquals(44L, storage.totalBytes())
        assertTrue(Reciter.ALAFASY.cacheFile(tmp.root, 9).exists())
        assertTrue(File(tmp.root, "${Reciter.HUSARY.id}/10.mp3.part").exists())
    }

    @Test
    fun `invalid or empty ranges never delete and deleting one ayah can remove the last row`() {
        val storage = AudioStorage(tmp.root)
        write(Reciter.MAHER, "9.mp3", 10)
        val chapter = storage.usage().single().bySura(suras).single()
        for ((from, to) in listOf(0 to 2, 2 to 287, 2 to 1, 3 to 4)) {
            assertFalse(storage.delete(DownloadDeletion.Ayahs(Reciter.MAHER, chapter, from, to)))
            assertEquals(10L, storage.totalBytes())
        }
        assertTrue(storage.delete(DownloadDeletion.Ayahs(Reciter.MAHER, chapter, 2, 2)))
        assertTrue(storage.usage().isEmpty())
    }
}

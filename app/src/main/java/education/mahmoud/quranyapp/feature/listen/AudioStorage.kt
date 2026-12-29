package education.mahmoud.quranyapp.feature.listen

import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import java.io.File

/** The file names use global ayah numbers, while the UI uses numbers within a sura. */
data class ReciterDownloads(val reciter: Reciter, val indices: List<Int>, val bytes: Long) {
    val files get() = indices.size

    fun bySura(suras: List<SuraItem>): List<DownloadedSura> {
        val result = mutableListOf<DownloadedSura>()
        var offset = 0
        var cursor = 0
        for ((position, sura) in suras.sortedBy { it.index }.withIndex()) {
            // A missing chapter would shift every subsequent file into the wrong sura.
            if (sura.index != position + 1 || sura.numOfAyahs <= 0) break
            val ayahs = mutableListOf<Int>()
            while (cursor < indices.size && indices[cursor] <= offset + sura.numOfAyahs) {
                ayahs.add(indices[cursor++] - offset)
            }
            if (ayahs.isNotEmpty()) {
                result.add(DownloadedSura(sura.name, offset, sura.numOfAyahs, ayahs))
            }
            if (cursor == indices.size) break
            offset += sura.numOfAyahs
        }
        return result
    }
}

data class DownloadedSura(val name: String, val offset: Int, val count: Int, val ayahs: List<Int>) {
    val complete get() = ayahs.size == count

    /** Only include files seen by the user, even if another download finishes before confirmation. */
    fun selection(from: Int, to: Int): List<Int> {
        if (from < 1 || to > count || from > to) return emptyList()
        return ayahs.filter { it in from..to }
    }
}

sealed class DownloadDeletion {
    object All : DownloadDeletion()
    data class ByReciter(val reciter: Reciter) : DownloadDeletion()
    data class Ayahs(val reciter: Reciter, val sura: DownloadedSura, val from: Int, val to: Int) : DownloadDeletion() {
        val selected = sura.selection(from, to)
    }
}

/** Reads and clears the per-reciter audio cache created by [AudioDownloader]. */
class AudioStorage(private val root: File) {

    fun usage(): List<ReciterDownloads> = Reciter.values().mapNotNull { reciter ->
        var bytes = 0L
        val indices = File(root, reciter.id).listFiles().orEmpty().mapNotNull audio@{ file ->
            val index = file.name.removeSuffix(".mp3").toIntOrNull() ?: return@audio null
            if (index !in 1..6236 || file.name != "$index.mp3" || !file.isFile) return@audio null
            bytes += file.length()
            index
        }.sorted()
        if (indices.isEmpty()) null else ReciterDownloads(reciter, indices, bytes)
    }

    fun totalBytes(): Long = usage().sumOf { it.bytes }

    fun delete(target: DownloadDeletion): Boolean = when (target) {
        DownloadDeletion.All -> deleteAll()
        is DownloadDeletion.ByReciter -> delete(target.reciter)
        is DownloadDeletion.Ayahs -> {
            var ok = target.selected.isNotEmpty()
            for (ayah in target.selected) {
                val file = target.reciter.cacheFile(root, target.sura.offset + ayah)
                if (file.exists() && (!file.isFile || !file.delete())) ok = false
            }
            ok
        }
    }

    /** Deletes everything downloaded for [reciter] (including unfinished `.part` files). */
    fun delete(reciter: Reciter): Boolean = File(root, reciter.id).let { !it.exists() || it.deleteRecursively() }

    fun deleteAll(): Boolean = Reciter.values().map { delete(it) }.all { it }
}

/** Preserve gaps and keep each numeric range left-to-right within the Arabic label. */
internal fun ayahRanges(ayahs: List<Int>): String = buildString {
    var start = 0
    for (i in ayahs.indices) {
        if (i < ayahs.lastIndex && ayahs[i + 1] == ayahs[i] + 1) continue
        if (start > 0) append("، ")
        if (start == i) append(ayahs[i]) else append("\u2066${ayahs[start]}–${ayahs[i]}\u2069")
        start = i + 1
    }
}

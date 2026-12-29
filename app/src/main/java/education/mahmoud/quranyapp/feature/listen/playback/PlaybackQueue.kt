package education.mahmoud.quranyapp.feature.listen.playback

import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.listen.Reciter

/**
 * Same-process mirror of the service queue, including repeats and reciter switches.
 * Survives closing the reader and reopening it from the media notification.
 */
internal object PlaybackQueue {
    @Volatile
    var entries: List<Pair<AyahItem, Reciter>> = emptyList()

    fun mediaId(index: Int, ayah: AyahItem, reciter: Reciter) =
        "$index:${ayah.ayahIndex}:${reciter.id}"

    // Ignore stale events from a previous playlist.
    fun resolve(index: Int, id: String?): Pair<AyahItem, Reciter>? =
        entries.getOrNull(index)?.takeIf { (ayah, reciter) -> mediaId(index, ayah, reciter) == id }
}

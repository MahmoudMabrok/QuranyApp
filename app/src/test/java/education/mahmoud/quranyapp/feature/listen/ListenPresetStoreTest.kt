package education.mahmoud.quranyapp.feature.listen

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ListenPresetStoreTest {

    private lateinit var store: ListenPresetStore

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("listen_preset_test", 0).edit().clear().apply()
        store = ListenPresetStore(app.getSharedPreferences("listen_preset_test", 0))
    }

  private fun preset(
      id: String,
      ayah: Int = 1,
      createdAt: Long,
  ) = ListenMemorizationPreset(
      id = id,
      startSura = 1,
      startAyah = ayah,
      endSura = 1,
      endAyah = 3,
      reciterId = Reciter.ALAFASY.id,
      ayahRepeat = 5,
      groupRepeat = 2,
      rangeRepeat = 2,
      createdAt = createdAt,
  )

    @Test
    fun `remember drops duplicates and keeps newest first`() {
        val first = preset("a", ayah = 1, createdAt = 100)
        val dup = preset("b", ayah = 1, createdAt = 200)
        val other = preset("c", ayah = 2, createdAt = 300)

        store.remember(first)
        val afterDup = store.remember(dup)
        assertEquals(1, afterDup.size)
        assertEquals("b", afterDup.first().id)

        val final = store.remember(other)
        assertEquals(listOf("c", "b"), final.map { it.id })
    }

    @Test
    fun `save and load preserves form fields`() {
        val preset = preset("persist", ayah = 3, createdAt = 42)
        store.remember(preset)
        val loaded = ListenPresetStore(
            ApplicationProvider.getApplicationContext<Application>()
                .getSharedPreferences("listen_preset_test", 0),
        ).load()
        assertEquals(1, loaded.size)
        assertEquals(preset.toForm(), loaded.first().toForm())
    }

    @Test
    fun `remove drops one preset`() {
        val a = preset("a", createdAt = 1)
        val b = preset("b", createdAt = 2)
        store.remember(a)
        store.remember(b)
        val left = store.remove("a")
        assertEquals(listOf("b"), left.map { it.id })
        assertTrue(store.load().none { it.id == "a" })
    }
}
package education.mahmoud.quranyapp.feature.listen

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ListenSessionStoreTest {

    private lateinit var store: ListenSessionStore
    private val gson = Gson()

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("listen_session_test", 0).edit().clear().apply()
        store = ListenSessionStore(app.getSharedPreferences("listen_session_test", 0))
    }

    private fun memSession(id: String, createdAt: Long) = ListenSessionRecord(
        id = id,
        listenMode = ListenMode.MEMORIZATION,
        startSura = 1,
        startAyah = 1,
        endSura = 1,
        endAyah = 3,
        reciterIds = listOf(Reciter.ALAFASY.id),
        createdAt = createdAt,
        memAyahRepeat = 5,
        memGroupRepeat = 2,
        memRangeRepeat = 2,
    )

    private fun standardSession(id: String, createdAt: Long) = ListenSessionRecord(
        id = id,
        listenMode = ListenMode.STANDARD,
        startSura = 2,
        startAyah = 1,
        endSura = 2,
        endAyah = 10,
        reciterIds = listOf(Reciter.ALAFASY.id, Reciter.HUSARY.id),
        createdAt = createdAt,
        repeatEach = 2,
        repeatAll = 1,
        sessionMode = SessionMode.CHUNK,
        chunkSize = 15,
    )

    @Test
    fun remember_keepsBothKindsAndRestoresForm() {
        store.remember(memSession("m", 100))
        val after = store.remember(standardSession("s", 200))
        assertEquals(2, after.size)
        assertEquals("s", after.first().id)
        assertEquals(ListenMode.STANDARD, after.first().listenMode)
        assertEquals(setOf(Reciter.ALAFASY, Reciter.HUSARY), after.first().toForm().selectedReciters)
        assertEquals(ListenMode.MEMORIZATION, after.last().listenMode)
    }

    @Test
    fun migratesLegacyMemorizationPresets() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = app.getSharedPreferences("listen_session_migrate_test", 0)
        prefs.edit().clear().apply()
        val legacy = listOf(
            ListenMemorizationPreset(
                id = "old",
                startSura = 1,
                startAyah = 1,
                endSura = 1,
                endAyah = 2,
                reciterId = Reciter.ALAFASY.id,
                ayahRepeat = 3,
                groupRepeat = 1,
                rangeRepeat = 1,
                createdAt = 50,
            ),
        )
        prefs.edit()
            .putString(ListenSessionStore.LEGACY_KEY, gson.toJson(legacy))
            .apply()
        val migratedStore = ListenSessionStore(prefs)
        val loaded = migratedStore.load()
        assertEquals(1, loaded.size)
        assertEquals(ListenMode.MEMORIZATION, loaded.first().listenMode)
        assertTrue(prefs.getString(ListenSessionStore.LEGACY_KEY, null) == null)
        assertEquals(legacy.first().toForm(), loaded.first().toForm())
    }

    @Test
    fun remove_dropsOneSession() {
        store.remember(memSession("a", 1))
        store.remember(standardSession("b", 2))
        val left = store.remove("a")
        assertEquals(1, left.size)
        assertEquals("b", left.first().id)
    }
}
package education.mahmoud.quranyapp.feature.listen

import org.junit.Assert.assertEquals
import org.junit.Test

class ListenMemorizationPresetTest {

  @Test
  fun toForm_restoresMemorizationSettings() {
    val preset = ListenMemorizationPreset(
      id = "1",
      startSura = 1,
      startAyah = 2,
      endSura = 2,
      endAyah = 5,
      reciterId = Reciter.HUSARY.id,
      ayahRepeat = 5,
      groupRepeat = 2,
      rangeRepeat = 3,
      createdAt = 100L,
    )
    val form = preset.toForm()
    assertEquals(ListenMode.MEMORIZATION, form.listenMode)
    assertEquals(1, form.startSura)
    assertEquals("2", form.startAyah)
    assertEquals(2, form.endSura)
    assertEquals("5", form.endAyah)
    assertEquals("5", form.memAyahRepeat)
    assertEquals("2", form.memGroupRepeat)
    assertEquals("3", form.memRangeRepeat)
    assertEquals(setOf(Reciter.HUSARY), form.selectedReciters)
  }
}
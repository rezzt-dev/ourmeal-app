package ourmeal.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ourmeal.app.model.WeekUtils
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Date

class WeekUtilsTest {
  @Test
  fun crossesIsoWeekYearWithoutRepeatingWeeks() {
    val date = Date.from(LocalDate.of(2020, 12, 31).atStartOfDay(ZoneId.systemDefault()).toInstant())
    assertEquals("2020-W53", WeekUtils.getWeekIdFromDate(date))
    assertEquals("2021-W01", WeekUtils.getNextWeek("2020-W53"))
    assertEquals("2020-W53", WeekUtils.getPreviousWeek("2021-W01"))
    assertEquals(LocalDate.of(2020, 12, 28), WeekUtils.startOfWeek("2020-W53"))
  }

  @Test
  fun buildsWeekIdFromLocalDate() {
    assertEquals("2026-W42", WeekUtils.weekIdFor(LocalDate.of(2026, 10, 17)))
  }

  @Test
  fun showsRangeAcrossYears() {
    assertEquals("28 dic 2020 – 3 ene 2021", WeekUtils.getWeekDisplay("2020-W53"))
    assertEquals("21 – 27 dic 2026", WeekUtils.getWeekDisplay("2026-W52"))
    assertEquals("28 sept – 4 oct 2026", WeekUtils.getWeekDisplay("2026-W40"))
  }

  @Test
  fun invalidWeekIdFallsBackToCurrentMonday() {
    assertEquals(DayOfWeek.MONDAY, WeekUtils.startOfWeek("not-a-week").dayOfWeek)
  }

  @Test
  fun validatesRealIsoWeeks() {
    assertTrue(WeekUtils.isValidWeekId("2026-W43"))
    assertTrue(WeekUtils.isValidWeekId("2020-W53"))
    assertFalse(WeekUtils.isValidWeekId("2021-W53"))
    assertFalse(WeekUtils.isValidWeekId("2026-W00"))
    assertFalse(WeekUtils.isValidWeekId("2026-W54"))
    assertFalse(WeekUtils.isValidWeekId("semana"))
    assertFalse(WeekUtils.isValidWeekId(""))
  }

  @Test
  fun missingWeek53DoesNotRollIntoNextYear() {
    val currentMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    assertEquals(currentMonday, WeekUtils.startOfWeek("2021-W53"))
  }
}

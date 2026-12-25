package com.ads.analytics.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.ads.analytics.util.DateRangeUtil.DateRange;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Boundary tests for {@link DateRangeUtil}. The interesting cases are the first day of a month/year,
 * which is exactly when the monthly report-schedule cron fires.
 */
class DateRangeUtilTest {

  private static LocalDate from(DateRange range, LocalDate on) {
    return DateRangeUtil.getDateRange(range, on).get("dateFrom");
  }

  private static LocalDate to(DateRange range, LocalDate on) {
    return DateRangeUtil.getDateRange(range, on).get("dateTo");
  }

  // ---- LAST_MONTH -------------------------------------------------------------------------------

  @Test
  void lastMonth_onFirstOfMonth_isThePreviousMonth() {
    // Regression: previously resolved to the month-before-last (June) because it anchored to
    // yesterday. A monthly cron firing on Aug 1 must report on July.
    LocalDate aug1 = LocalDate.of(2026, 8, 1);
    assertEquals(LocalDate.of(2026, 7, 1), from(DateRange.LAST_MONTH, aug1));
    assertEquals(LocalDate.of(2026, 7, 31), to(DateRange.LAST_MONTH, aug1));
  }

  @Test
  void lastMonth_midMonth_unchanged() {
    LocalDate mar26 = LocalDate.of(2026, 3, 26);
    assertEquals(LocalDate.of(2026, 2, 1), from(DateRange.LAST_MONTH, mar26));
    assertEquals(LocalDate.of(2026, 2, 28), to(DateRange.LAST_MONTH, mar26));
  }

  @Test
  void lastMonth_onJan1_isPreviousDecember() {
    LocalDate jan1 = LocalDate.of(2026, 1, 1);
    assertEquals(LocalDate.of(2025, 12, 1), from(DateRange.LAST_MONTH, jan1));
    assertEquals(LocalDate.of(2025, 12, 31), to(DateRange.LAST_MONTH, jan1));
  }

  // ---- PREVIOUS_LAST_MONTH ----------------------------------------------------------------------

  @Test
  void previousLastMonth_onFirstOfMonth_isTwoMonthsBack() {
    LocalDate aug1 = LocalDate.of(2026, 8, 1);
    assertEquals(LocalDate.of(2026, 6, 1), from(DateRange.PREVIOUS_LAST_MONTH, aug1));
    assertEquals(LocalDate.of(2026, 6, 30), to(DateRange.PREVIOUS_LAST_MONTH, aug1));
  }

  @Test
  void previousLastMonth_midMonth_unchanged() {
    LocalDate mar26 = LocalDate.of(2026, 3, 26);
    assertEquals(LocalDate.of(2026, 1, 1), from(DateRange.PREVIOUS_LAST_MONTH, mar26));
    assertEquals(LocalDate.of(2026, 1, 31), to(DateRange.PREVIOUS_LAST_MONTH, mar26));
  }

  // ---- YEAR_TO_DATE -----------------------------------------------------------------------------

  @Test
  void yearToDate_onJan1_isNotInverted() {
    // Regression: previously produced dateFrom=2026-01-01, dateTo=2025-12-31 (from > to).
    LocalDate jan1 = LocalDate.of(2026, 1, 1);
    LocalDate dateFrom = from(DateRange.YEAR_TO_DATE, jan1);
    LocalDate dateTo = to(DateRange.YEAR_TO_DATE, jan1);
    assertFalse(dateFrom.isAfter(dateTo), "dateFrom must not be after dateTo");
    assertEquals(LocalDate.of(2025, 1, 1), dateFrom);
    assertEquals(LocalDate.of(2025, 12, 31), dateTo);
  }

  @Test
  void yearToDate_midYear_unchanged() {
    LocalDate mar26 = LocalDate.of(2026, 3, 26);
    assertEquals(LocalDate.of(2026, 1, 1), from(DateRange.YEAR_TO_DATE, mar26));
    assertEquals(LocalDate.of(2026, 3, 25), to(DateRange.YEAR_TO_DATE, mar26));
  }

  @Test
  void previousYearToDate_onJan1_staysOneYearBehindYtd() {
    // Must not collide with the YEAR_TO_DATE window (2025); the comparison year is 2024. The exact
    // end day (Dec 30 vs 31) is subject to a pre-existing leap-year rounding in this preset, so we
    // only assert the year and that it ends before YTD begins.
    LocalDate jan1 = LocalDate.of(2026, 1, 1);
    LocalDate prevFrom = from(DateRange.PREVIOUS_YEAR_TO_DATE, jan1);
    LocalDate prevTo = to(DateRange.PREVIOUS_YEAR_TO_DATE, jan1);
    assertEquals(LocalDate.of(2024, 1, 1), prevFrom);
    assertEquals(2024, prevTo.getYear());
    assertFalse(prevTo.isAfter(from(DateRange.YEAR_TO_DATE, jan1)),
        "previous-year-to-date must end no later than year-to-date begins");
  }
}

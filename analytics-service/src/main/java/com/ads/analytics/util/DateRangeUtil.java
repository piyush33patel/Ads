package com.ads.analytics.util;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class DateRangeUtil {

  public enum DateRange {
    YESTERDAY,
    DAY_BEFORE_YESTERDAY,
    SAME_DAY_LAST_WEEK,
    LAST_7_DAYS,
    LAST_TO_LAST_7_DAYS,
    LAST_14_DAYS,
    LAST_30_DAYS,
    LAST_TO_LAST_30_DAYS,
    MONTH_TO_DATE,
    LAST_MONTH,
    PREVIOUS_MONTH_TO_DATE,
    YEAR_TO_DATE,
    PREVIOUS_YEAR_TO_DATE,
    PREVIOUS_LAST_MONTH
  }
  /**
   * Returns a date range (dateFrom, dateTo) based on the given {@link DateRange} enum value,
   * evaluated relative to today.
   *
   * <p>Examples (assuming today is 2026-03-26, Thursday):
   * <ul>
   *   <li>{@code getDateRange(YESTERDAY)}              → {dateFrom: 2026-03-25, dateTo: 2026-03-25}</li>
   *   <li>{@code getDateRange(DAY_BEFORE_YESTERDAY)}   → {dateFrom: 2026-03-24, dateTo: 2026-03-24}</li>
   *   <li>{@code getDateRange(SAME_DAY_LAST_WEEK)}     → {dateFrom: 2026-03-18, dateTo: 2026-03-18}</li>
   *   <li>{@code getDateRange(LAST_7_DAYS)}            → {dateFrom: 2026-03-19, dateTo: 2026-03-25}</li>
   *   <li>{@code getDateRange(LAST_TO_LAST_7_DAYS)}    → {dateFrom: 2026-03-12, dateTo: 2026-03-18}</li>
   *   <li>{@code getDateRange(LAST_14_DAYS)}           → {dateFrom: 2026-03-12, dateTo: 2026-03-25}</li>
   *   <li>{@code getDateRange(LAST_30_DAYS)}           → {dateFrom: 2026-02-24, dateTo: 2026-03-25}</li>
   *   <li>{@code getDateRange(LAST_TO_LAST_30_DAYS)}   → {dateFrom: 2026-01-25, dateTo: 2026-02-23}</li>
   *   <li>{@code getDateRange(MONTH_TO_DATE)}          → {dateFrom: 2026-03-01, dateTo: 2026-03-25}</li>
   *   <li>{@code getDateRange(LAST_MONTH)}             → {dateFrom: 2026-02-01, dateTo: 2026-02-28}</li>
   *   <li>{@code getDateRange(PREVIOUS_MONTH_TO_DATE)} → {dateFrom: 2026-02-01, dateTo: 2026-02-25}</li>
   *   <li>{@code getDateRange(YEAR_TO_DATE)}           → {dateFrom: 2026-01-01, dateTo: 2026-03-25}</li>
   *   <li>{@code getDateRange(PREVIOUS_YEAR_TO_DATE)}  → {dateFrom: 2025-01-01, dateTo: 2025-03-25}</li>
   *   <li>{@code getDateRange(PREVIOUS_LAST_MONTH)}    → {dateFrom: 2026-01-01, dateTo: 2026-01-31}</li>
   * </ul>
   *
   * <p>Calendar-period presets ({@code LAST_MONTH}, {@code PREVIOUS_LAST_MONTH}, {@code YEAR_TO_DATE})
   * are anchored to the current day, not to yesterday, so they stay correct when evaluated on the
   * first day of a month or year (e.g. a monthly report cron that fires on the 1st).
   *
   * @param duration the {@link DateRange} enum value specifying which range to compute
   * @return a map with keys "dateFrom" and "dateTo" holding the computed {@link LocalDate} values
   * @throws IllegalArgumentException if the duration is not recognized
   */
  public static Map<String, LocalDate> getDateRange(DateRange duration) {
    return getDateRange(duration, LocalDate.now());
  }

  /**
   * Same as {@link #getDateRange(DateRange)} but evaluated relative to an explicit {@code currentDate}
   * instead of {@link LocalDate#now()}. Exposed so boundary behavior (first day of a month/year) can
   * be tested deterministically.
   */
  public static Map<String, LocalDate> getDateRange(DateRange duration, LocalDate currentDate) {
    Map<String, LocalDate> result = new HashMap<>();
    switch (duration) {
      case YESTERDAY:
        result.put("dateFrom", currentDate.minusDays(1));
        result.put("dateTo", currentDate.minusDays(1));
        break;
      case DAY_BEFORE_YESTERDAY:
        result.put("dateFrom", currentDate.minusDays(2));
        result.put("dateTo", currentDate.minusDays(2));
        break;
      case SAME_DAY_LAST_WEEK:
        result.put("dateFrom", currentDate.minusDays(8));
        result.put("dateTo", currentDate.minusDays(8));
        break;
      case LAST_7_DAYS:
        result.put("dateFrom", currentDate.minusDays(7));
        result.put("dateTo", currentDate.minusDays(1));
        break;
      case LAST_TO_LAST_7_DAYS:
        result.put("dateFrom", currentDate.minusDays(14));
        result.put("dateTo", currentDate.minusDays(8));
        break;
      case LAST_14_DAYS:
        result.put("dateFrom", currentDate.minusDays(14));
        result.put("dateTo", currentDate.minusDays(1));
        break;
      case LAST_30_DAYS:
        result.put("dateFrom", currentDate.minusDays(30));
        result.put("dateTo", currentDate.minusDays(1));
        break;
      case LAST_TO_LAST_30_DAYS:
        result.put("dateFrom", currentDate.minusDays(60));
        result.put("dateTo", currentDate.minusDays(31));
        break;
      case MONTH_TO_DATE:
        result.put("dateFrom", currentDate.minusDays(1).withDayOfMonth(1));
        result.put("dateTo", currentDate.minusDays(1));
        break;
      case LAST_MONTH:
        // Anchor to the current month (today), not yesterday: on the 1st of a month, "yesterday"
        // falls in the previous month, which would shift the whole range back an extra month.
        LocalDate firstOfThisMonth = currentDate.withDayOfMonth(1);
        LocalDate lastMonthEnd = firstOfThisMonth.minusDays(1);
        LocalDate lastMonthStart = lastMonthEnd.withDayOfMonth(1);
        result.put("dateFrom", lastMonthStart);
        result.put("dateTo", lastMonthEnd);
        break;
      case PREVIOUS_MONTH_TO_DATE:
        LocalDate yesterday = currentDate.minusDays(1);
        LocalDate previousMonth = yesterday.minusMonths(1);
        LocalDate previousMonthStart = previousMonth.withDayOfMonth(1);
        LocalDate previousMonthToDateEnd = previousMonth.withDayOfMonth(
            Math.min(yesterday.getDayOfMonth(), previousMonth.lengthOfMonth()));
        result.put("dateFrom", previousMonthStart);
        result.put("dateTo", previousMonthToDateEnd);
        break;
      case YEAR_TO_DATE:
        // Anchor the year to yesterday so that on Jan 1 the range is the whole previous year rather
        // than an inverted from>to range (Jan 1 this year .. Dec 31 last year).
        LocalDate ytdEnd = currentDate.minusDays(1);
        result.put("dateFrom", ytdEnd.withDayOfYear(1));
        result.put("dateTo", ytdEnd);
        break;
      case PREVIOUS_YEAR_TO_DATE:
        LocalDate currentYearYesterday = currentDate.minusDays(1);
        int dayOfYear = currentYearYesterday.getDayOfYear();
        LocalDate previousYearStart = LocalDate.of(currentYearYesterday.getYear() - 1, 1, 1);
        LocalDate previousYearToDateEnd = previousYearStart.plusDays(dayOfYear - 1L);
        result.put("dateFrom", previousYearStart);
        result.put("dateTo", previousYearToDateEnd);
        break;
      case PREVIOUS_LAST_MONTH:
        // Month before last, anchored to the current month (today) for the same reason as LAST_MONTH.
        LocalDate lastMonthFirst = currentDate.withDayOfMonth(1).minusMonths(1);
        LocalDate previousLastMonthEnd = lastMonthFirst.minusDays(1);
        LocalDate previousLastMonthStart = previousLastMonthEnd.withDayOfMonth(1);
        result.put("dateFrom", previousLastMonthStart);
        result.put("dateTo", previousLastMonthEnd);
        break;
      default:
        throw new IllegalArgumentException("Invalid duration: " + duration);
    }
    return result;
  }
}

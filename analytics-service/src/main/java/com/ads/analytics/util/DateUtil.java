package com.ads.analytics.util;

import com.ads.analytics.constant.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;

@Slf4j
public class DateUtil {

  public static Date parseDateFromString(String dateStr) {
    try {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      return sdf.parse(dateStr);
    } catch (ParseException e) {
      log.error("Date cannot be parsed={}", ExceptionUtils.getStackTrace(e));
      return new Date();
    }
  }

  public static String formatDateToString(Date date, DateFormat format) {
    if (date == null) {
      return null; // maybe throw error
    }
    log.debug("Date={} and format={}", date, format.toString());
    SimpleDateFormat sdf = new SimpleDateFormat(format.toString());
    return sdf.format(date);
  }

  public static String formatDateToSqlString(Date date, DateFormat format) {
    return String.format("date('%s')", formatDateToString(date, format));
  }

  public static Date toDate(LocalDate localDate) {
    return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
  }

  public static LocalDate toLocalDate(Date date) {
    return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }

  public static LocalDate toLocalDate(String date) {
    return parseDateFromString(date).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }

  public static String formatDateToSqlString(LocalDate date, DateFormat format) {
    if (date == null) {
      return null;
    }
    return String.format("date('%s')", date.format(DateTimeFormatter.ofPattern(format.toString())));
  }
}
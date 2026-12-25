package com.ads.analytics.service.util;

import com.ads.analytics.constant.ReportColumnLabel;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.opencsv.CSVWriter;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Converts analytics report rows into CSV bytes. The CSV column order is the requested dimensions
 * followed by the requested metrics. Column headers use the human-readable labels from
 * {@link ReportColumnLabel}; the {@code date} column is reformatted to {@code MM-dd-yyyy}.
 * {@link AnalyticsRowDto} declares one field per dimension/metric whose name matches the request key
 * exactly, so values are read reflectively by field name.
 */
@Slf4j
@Component
public class ReportCsvWriter {

  private static final String DATE_COLUMN = "date";
  private static final DateTimeFormatter SOURCE_DATE_FORMAT = DateTimeFormatter.ofPattern(
      "yyyy-MM-dd");
  private static final DateTimeFormatter TARGET_DATE_FORMAT = DateTimeFormatter.ofPattern(
      "MM-dd-yyyy");

  public byte[] toCsv(List<AnalyticsRowDto> rows, List<String> dimensions, List<String> metrics) {
    List<String> columns = new ArrayList<>();
    if (dimensions != null) {
      columns.addAll(dimensions);
    }
    if (metrics != null) {
      columns.addAll(metrics);
    }

    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    try (CSVWriter csvWriter = new CSVWriter(
        new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {

      String[] header = new String[columns.size()];
      for (int i = 0; i < columns.size(); i++) {
        header[i] = ReportColumnLabel.labelOf(columns.get(i));
      }
      csvWriter.writeNext(header);

      if (rows != null) {
        for (AnalyticsRowDto row : rows) {
          String[] values = new String[columns.size()];
          for (int i = 0; i < columns.size(); i++) {
            String column = columns.get(i);
            String value = readField(row, column);
            values[i] = DATE_COLUMN.equals(column) ? formatDate(value) : value;
          }
          csvWriter.writeNext(values);
        }
      }

      csvWriter.flush();
    } catch (Exception e) {
      log.error("Failed to build report CSV", e);
    }

    return outputStream.toByteArray();
  }

  /** Reformats a {@code yyyy-MM-dd} date to {@code MM-dd-yyyy}; returns the input unchanged on failure. */
  private String formatDate(String value) {
    if (value == null || value.isBlank()) {
      return value;
    }
    try {
      return LocalDate.parse(value.trim(), SOURCE_DATE_FORMAT).format(TARGET_DATE_FORMAT);
    } catch (Exception e) {
      return value;
    }
  }

  private String readField(AnalyticsRowDto row, String fieldName) {
    try {
      Field field = AnalyticsRowDto.class.getDeclaredField(fieldName);
      field.setAccessible(true);
      Object value = field.get(row);
      return value == null ? "" : value.toString();
    } catch (NoSuchFieldException e) {
      log.warn("Unknown report column={} - emitting empty value", fieldName);
      return "";
    } catch (IllegalAccessException e) {
      log.warn("Could not read report column={}", fieldName, e);
      return "";
    }
  }
}

package com.ads.analytics.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Generic helper class for replication services to reduce code duplication. Handles common
 * operations like DTO conversion, date grouping, and S3 uploads.
 */
@Slf4j
@Component
public class ReplicationHelper {

  private final ParquetUtil parquetUtil;
  private final ObjectMapper objectMapper;

  public ReplicationHelper(ParquetUtil parquetUtil) {
    this.parquetUtil = parquetUtil;
    this.objectMapper = new ObjectMapper();
    this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
  }

  /**
   * Groups records by date and uploads each date's data as a separate Parquet file to S3.
   *
   * @param records    List of records to process
   * @param dtoClass   DTO class for Parquet serialization
   * @param bucketName S3 bucket name
   * @param s3Prefix   S3 key prefix (e.g., "aps-replication")
   * @param fileName   Name of the Parquet file (e.g., "aps-data.parquet")
   * @param <T>        DTO type
   */
  public <T> void groupByDateAndUploadToS3(List<Map<String, Object>> records, Class<T> dtoClass,
      String bucketName, String s3Prefix, String fileName) {

    if (records == null || records.isEmpty()) {
      log.info("No records to upload for {}", fileName);
      return;
    }

    // Group by date
    Map<String, List<Map<String, Object>>> groupedByDate = records.stream()
        .collect(Collectors.groupingBy(row -> (String) row.get("date")));

    log.info("Grouped {} records into {} dates for {}", records.size(), groupedByDate.size(),
        fileName);

    // Upload each date's data
    for (Map.Entry<String, List<Map<String, Object>>> entry : groupedByDate.entrySet()) {
      String dateStr = entry.getKey();
      List<Map<String, Object>> dailyReport = entry.getValue();

      log.info("Processing date={}, records={}", dateStr, dailyReport.size());
      List<T> dtoList = convertToDto(dailyReport, dtoClass);
      uploadToS3(dtoList, dtoClass, bucketName, s3Prefix, fileName, dateStr);
    }
  }

  /**
   * Converts list of maps to list of DTOs.
   */
  public <T> List<T> convertToDto(List<Map<String, Object>> records, Class<T> dtoClass) {
    return records.stream().map(row -> objectMapper.convertValue(row, dtoClass))
        .collect(Collectors.toList());
  }

  /**
   * Uploads DTO list to S3 as Parquet file.
   */
  public <T> void uploadToS3(List<T> dtoList, Class<T> dtoClass, String bucketName, String s3Prefix,
      String fileName, String dateStr) {
    LocalDate reportDate = LocalDate.parse(dateStr);
    String s3KeyPrefix = String.format("%s/%d/%02d/%02d/", s3Prefix, reportDate.getYear(),
        reportDate.getMonthValue(), reportDate.getDayOfMonth());
    log.info("Uploading {} records to S3: {}{}", dtoList.size(), s3KeyPrefix, fileName);
    parquetUtil.write(dtoList, dtoClass, bucketName, s3KeyPrefix, fileName);
  }

  /**
   * Uploads all records to S3 as a single Parquet file without grouping by date. The Parquet schema
   * is derived dynamically from the keys present in the records — only those columns appear in the
   * file, regardless of any DTO definition.
   *
   * @param records    List of records to process
   * @param bucketName S3 bucket name
   * @param s3Prefix   Full S3 key prefix (e.g., "home-storage/2026/03/06/")
   * @param fileName   Name of the Parquet file
   */
  public void uploadToS3(List<Map<String, Object>> records, String bucketName, String s3Prefix,
      String fileName) {
    if (records == null || records.isEmpty()) {
      log.info("No records to upload for {}", fileName);
      return;
    }

    log.info("Uploading {} records to S3: {}{}", records.size(), s3Prefix, fileName);
    parquetUtil.writeDynamic(records, bucketName, s3Prefix, fileName);
  }

  /**
   * Removes unwanted dimension columns from the report.
   */
  public void removeColumns(List<Map<String, Object>> rows, String... columnsToRemove) {
    for (Map<String, Object> row : rows) {
      for (String column : columnsToRemove) {
        row.remove(column);
      }
    }
  }

  /**
   * Adds a constant value column to all rows.
   */
  public void addConstantColumn(List<Map<String, Object>> rows, String columnName, Object value) {
    for (Map<String, Object> row : rows) {
      row.put(columnName, value);
    }
  }
}
package com.ads.analytics.service.util;

import com.ads.analytics.constant.GenericConstants;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Service
@Slf4j
public class S3LogService {

  private static final String BUCKET = GenericConstants.MONITORING_BUCKET;
  private static final String PREFIX = "cron-logs/";
  private static final int RETENTION_DAYS = 30;

  private final S3Client s3Client;
  private final ObjectMapper objectMapper;

  public S3LogService(S3Client s3Client, ObjectMapper objectMapper) {
    this.s3Client = s3Client;
    this.objectMapper = objectMapper;
  }

  public void appendLog(String fileName, String subject, String body) {
    String key = PREFIX + fileName;
    try {
      List<LogEntry> entries = readExistingEntries(key);

      Instant cutoff = Instant.now().minus(RETENTION_DAYS, ChronoUnit.DAYS);
      entries.removeIf(entry -> Instant.parse(entry.timestamp()).isBefore(cutoff));

      entries.add(new LogEntry(Instant.now().toString(), subject, body));

      byte[] data = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(entries);

      PutObjectRequest request = PutObjectRequest.builder().bucket(BUCKET).key(key)
          .contentType("application/json").build();
      s3Client.putObject(request, RequestBody.fromBytes(data));

      log.info("Log entry appended, key={}, subject={}", key, subject);
    } catch (Exception e) {
      log.error("Failed to append log entry, key={}, subject={}, exception={}", key, subject,
          ExceptionUtils.getStackTrace(e));
    }
  }

  public List<LogEntry> getLogEntries(String fileName) {
    return readExistingEntries(PREFIX + fileName);
  }

  private List<LogEntry> readExistingEntries(String key) {
    try {
      GetObjectRequest request = GetObjectRequest.builder().bucket(BUCKET).key(key).build();
      ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(request);
      return objectMapper.readValue(response.asByteArray(), new TypeReference<>() {
      });
    } catch (S3Exception e) {
      if (e.statusCode() == 404) {
        log.debug("No existing log file found, creating new with key={}", key);
      } else {
        log.warn("Failed to read existing log file, key={}, exception={}", key,
            ExceptionUtils.getStackTrace(e));
      }
    } catch (Exception e) {
      log.warn("Failed to parse existing log file, key={}, exception={}", key,
          ExceptionUtils.getStackTrace(e));
    }
    return new ArrayList<>();
  }

  public record LogEntry(String timestamp, String subject, String body) {

  }
}
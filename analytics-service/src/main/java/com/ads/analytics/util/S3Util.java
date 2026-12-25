package com.ads.analytics.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

@Slf4j
@Component
public class S3Util {

  private final S3Client s3Client;

  public S3Util(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  public String getObject(String prefix, String objectName, String bucketName) {
    String key = prefix + objectName;
    try {
      GetObjectRequest request = GetObjectRequest.builder()
          .bucket(bucketName)
          .key(key)
          .build();
      ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(request);
      String content = objectBytes.asUtf8String();
      log.debug("Successfully fetched object from S3. bucket={}, key={}", bucketName, key);
      return content;
    } catch (S3Exception e) {
      log.error("Failed to fetch object from S3. bucket={}, key={} {}", bucketName, key,
          ExceptionUtils.getStackTrace(e));
      return null;
    }
  }

  public void putObject(String prefix, String objectName, byte[] data, String bucketName) {
    String key = prefix + objectName;
    try {
      PutObjectRequest request = PutObjectRequest.builder()
          .bucket(bucketName)
          .key(key)
          .build();
      s3Client.putObject(request, RequestBody.fromBytes(data));
      log.debug("Successfully put object to S3. bucket={}, key={}", bucketName, key);
    } catch (S3Exception e) {
      log.error("Failed to put object to S3. bucket={}, key={} {}", bucketName, key,
          ExceptionUtils.getStackTrace(e));
    }
  }

  public LocalDate getEarliestDate(String bucket, String prefix) {
    ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
        .bucket(bucket)
        .prefix(prefix);

    Instant earliest = null;
    try {
      ListObjectsV2Response response;
      do {
        response = s3Client.listObjectsV2(requestBuilder.build());
        for (S3Object obj : response.contents()) {
          Instant lastModified = obj.lastModified();
          if (earliest == null || lastModified.isBefore(earliest)) {
            earliest = lastModified;
          }
        }
        requestBuilder.continuationToken(response.nextContinuationToken());
      } while (response.isTruncated());
    } catch (S3Exception e) {
      log.error("Failed to list objects from S3. bucket={}, prefix={} {}", bucket, prefix,
          ExceptionUtils.getStackTrace(e));
      return null;
    }

    return earliest == null ? null : earliest.atZone(ZoneOffset.UTC).toLocalDate();
  }

}
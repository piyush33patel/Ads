package com.ads.analytics.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/**
 * Simple helper service that reads/writes a dedicated ads.txt file in S3.
 */
@Service
public class AdsTxtS3Service {

  private final S3Client s3Client;
  private final String BUCKET_NAME = "ads-analytics-files";
  private final String FILE_KEY = "configuration-files/ads.txt";

  public AdsTxtS3Service(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  /**
   * Reads the ads.txt file from S3.
   *
   * @return Optional containing the file content if the key exists, otherwise empty.
   */
  public Optional<String> readFile() {
    try (InputStream inputStream = s3Client.getObject(buildGetRequest(),
        ResponseTransformer.toInputStream())) {
      byte[] bytes = inputStream.readAllBytes();
      return Optional.of(new String(bytes, StandardCharsets.UTF_8));
    } catch (NoSuchKeyException e) {
      return Optional.empty();
    } catch (IOException | S3Exception e) {
      throw new RuntimeException("Failed to read ads.txt from S3", e);
    }
  }

  /**
   * Writes (overwrites) the ads.txt file in S3.
   *
   * @param content File payload to store.
   */
  public void writeFile(String content) {
    if (content == null || content.isBlank()) {
      throw new IllegalArgumentException("content must not be blank");
    }
    try {
      s3Client.putObject(buildPutRequest(),
          RequestBody.fromBytes(content.getBytes(StandardCharsets.UTF_8)));
    } catch (S3Exception e) {
      throw new RuntimeException("Failed to write ads.txt to S3", e);
    }
  }

  private GetObjectRequest buildGetRequest() {
    return GetObjectRequest.builder().bucket(BUCKET_NAME).key(FILE_KEY).build();
  }

  private PutObjectRequest buildPutRequest() {
    return PutObjectRequest.builder().bucket(BUCKET_NAME).key(FILE_KEY).build();
  }
}
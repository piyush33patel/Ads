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
 * Service for managing domain-specific ads.txt files in S3.
 */
@Service
public class ManagedAdsTxtService {

  private final S3Client s3Client;
  private final String BUCKET_NAME = "ads-analytics-files";
  private final String BASE_PATH = "configuration-files/managed-ads-txt/";

  public ManagedAdsTxtService(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  /**
   * Reads the ads.txt file for a specific domain from S3.
   *
   * @param domainDisplayName The domain display name used to construct the file key.
   * @return Optional containing the file content if the key exists, otherwise empty.
   */
  public Optional<String> readFile(String domainDisplayName) {
    String fileKey = buildFileKey(domainDisplayName);
    try (InputStream inputStream = s3Client.getObject(buildGetRequest(fileKey),
        ResponseTransformer.toInputStream())) {
      byte[] bytes = inputStream.readAllBytes();
      return Optional.of(new String(bytes, StandardCharsets.UTF_8));
    } catch (NoSuchKeyException e) {
      return Optional.empty();
    } catch (IOException | S3Exception e) {
      throw new RuntimeException("Failed to read managed ads.txt from S3 for domain: " + domainDisplayName, e);
    }
  }

  /**
   * Writes (overwrites) the ads.txt file for a specific domain in S3.
   *
   * @param domainDisplayName The domain display name used to construct the file key.
   * @param content File payload to store.
   */
  public void writeFile(String domainDisplayName, String content) {
    if (content == null || content.isBlank()) {
      throw new IllegalArgumentException("content must not be blank");
    }
    String fileKey = buildFileKey(domainDisplayName);
    try {
      s3Client.putObject(buildPutRequest(fileKey),
          RequestBody.fromBytes(content.getBytes(StandardCharsets.UTF_8)));
    } catch (S3Exception e) {
      throw new RuntimeException("Failed to write managed ads.txt to S3 for domain: " + domainDisplayName, e);
    }
  }

  private String buildFileKey(String domainDisplayName) {
    return BASE_PATH + domainDisplayName + ".txt";
  }

  private GetObjectRequest buildGetRequest(String fileKey) {
    return GetObjectRequest.builder().bucket(BUCKET_NAME).key(fileKey).build();
  }

  private PutObjectRequest buildPutRequest(String fileKey) {
    return PutObjectRequest.builder().bucket(BUCKET_NAME).key(fileKey).build();
  }
}
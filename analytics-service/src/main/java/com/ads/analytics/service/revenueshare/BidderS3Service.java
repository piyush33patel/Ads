package com.ads.analytics.service.revenueshare;

import com.ads.analytics.dto.BiddersListResponse;
import com.ads.analytics.dto.S3FileVersionInfo;
import com.ads.analytics.service.util.S3VersionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class BidderS3Service {

  private static final String BUCKET_NAME = "ads-analytics-files";
  private static final String FILE_KEY = "configuration-files/all_bidders.json";

  private final S3Client s3Client;
  private final ObjectMapper objectMapper;
  private final S3VersionService s3VersionService;

  @Autowired
  public BidderS3Service(S3Client s3Client, ObjectMapper objectMapper,
      S3VersionService s3VersionService) {
    this.s3Client = s3Client;
    this.objectMapper = objectMapper;
    this.s3VersionService = s3VersionService;
  }

  public List<String> getBidders() {
    try {
      return readBidderFile(buildGetRequest()).bidders();
    } catch (NoSuchKeyException e) {
      throw new IllegalStateException(
          "Bidders configuration file not found in S3. Upload bidders before requesting them.", e);
    }
  }

  public BiddersListResponse getBiddersSnapshot() {
    try {
      ParsedBidderFile current = readBidderFile(buildGetRequest());
      List<S3FileVersionInfo> versions = s3VersionService.listVersions(BUCKET_NAME, FILE_KEY);
      return BiddersListResponse.builder()
          .bidders(current.bidders())
          .versions(versions)
          .build();
    } catch (NoSuchKeyException e) {
      throw new IllegalStateException(
          "Bidders configuration file not found in S3. Upload bidders before requesting them.", e);
    }
  }

  public Optional<BiddersListResponse> getBiddersAtVersion(String versionId) {
    try {
      ParsedBidderFile file = readBidderFile(
          GetObjectRequest.builder().bucket(BUCKET_NAME).key(FILE_KEY).versionId(versionId)
              .build());
      return Optional.of(BiddersListResponse.builder().bidders(file.bidders()).build());
    } catch (NoSuchKeyException e) {
      return Optional.empty();
    }
  }

  public void updateBidders(List<String> bidders) {
    if (bidders == null || bidders.isEmpty()) {
      throw new IllegalArgumentException("Bidders list cannot be null or empty");
    }
    writeBidders(bidders);
  }

  private ParsedBidderFile readBidderFile(GetObjectRequest request) {
    try (ResponseInputStream<GetObjectResponse> ris = s3Client.getObject(request)) {
      GetObjectResponse response = ris.response();
      List<String> bidders = objectMapper.readValue(ris, new TypeReference<>() {});
      return new ParsedBidderFile(response.versionId(), bidders);
    } catch (IOException e) {
      throw new RuntimeException("Failed to read bidders file from S3", e);
    }
  }

  private void writeBidders(List<String> bidders) {
    try {
      String payload = objectMapper.writeValueAsString(bidders);
      s3Client.putObject(buildPutRequest(), RequestBody.fromString(payload));
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to serialize bidders list", e);
    }
  }

  private static GetObjectRequest buildGetRequest() {
    return GetObjectRequest.builder().bucket(BUCKET_NAME).key(FILE_KEY).build();
  }

  private static PutObjectRequest buildPutRequest() {
    return PutObjectRequest.builder().bucket(BUCKET_NAME).key(FILE_KEY).build();
  }

  private record ParsedBidderFile(String fileVersion, List<String> bidders) {}
}

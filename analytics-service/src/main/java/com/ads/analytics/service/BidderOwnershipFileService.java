package com.ads.analytics.service;

import com.ads.analytics.dto.BidderOwnershipFileResponse;
import com.ads.analytics.dto.S3FileVersionInfo;
import com.ads.analytics.dto.WrapperBidderOwnershipCsvDto;
import com.ads.analytics.service.util.S3VersionService;
import com.opencsv.bean.CsvToBeanBuilder;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

@Service
public class BidderOwnershipFileService {

  private static final String BUCKET_NAME = "ads-analytics-files";
  private static final String FILE_KEY = "ownership-file/bidder_ownership.csv";

  private final S3VersionService s3VersionService;

  public BidderOwnershipFileService(S3VersionService s3VersionService) {
    this.s3VersionService = s3VersionService;
  }

  public BidderOwnershipFileResponse getSnapshot() {
    try (ResponseInputStream<GetObjectResponse> ris =
        s3VersionService.getFileContent(BUCKET_NAME, FILE_KEY, null)) {
      String fileVersion = ris.response().versionId();
      List<WrapperBidderOwnershipCsvDto> records = parseCsv(ris);
      List<S3FileVersionInfo> versions = s3VersionService.listVersions(BUCKET_NAME, FILE_KEY);
      return BidderOwnershipFileResponse.builder()
          .fileVersion(fileVersion)
          .records(records)
          .versions(versions)
          .build();
    } catch (NoSuchKeyException e) {
      throw new IllegalStateException(
          "Bidder ownership file not found in S3. Upload the file before requesting it.", e);
    } catch (Exception e) {
      throw new RuntimeException("Failed to read bidder ownership file from S3", e);
    }
  }

  public Optional<BidderOwnershipFileResponse> getAtVersion(String versionId) {
    try (ResponseInputStream<GetObjectResponse> ris =
        s3VersionService.getFileContent(BUCKET_NAME, FILE_KEY, versionId)) {
      String fileVersion = ris.response().versionId();
      List<WrapperBidderOwnershipCsvDto> records = parseCsv(ris);
      return Optional.of(
          BidderOwnershipFileResponse.builder()
              .fileVersion(fileVersion)
              .records(records)
              .build());
    } catch (NoSuchKeyException e) {
      return Optional.empty();
    } catch (Exception e) {
      throw new RuntimeException("Failed to read bidder ownership file from S3", e);
    }
  }

  private List<WrapperBidderOwnershipCsvDto> parseCsv(
      ResponseInputStream<GetObjectResponse> ris) {
    InputStreamReader reader = new InputStreamReader(ris);
    return new CsvToBeanBuilder<WrapperBidderOwnershipCsvDto>(reader)
        .withType(WrapperBidderOwnershipCsvDto.class)
        .build()
        .parse();
  }
}

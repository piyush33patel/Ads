package com.ads.analytics.service.revenueshare;

import com.ads.analytics.dto.PrebidRevenueShareDto;
import com.ads.analytics.dto.RevenueShareFileResponse;
import com.ads.analytics.dto.S3FileVersionInfo;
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
public class RevenueShareFileService {

  private static final String BUCKET_NAME = "ads-analytics-files";
  // Must match PrebidRevenueShareService.FILE_KEY — the admin view reads the same file the app writes.
  private static final String FILE_KEY = "revenue-share-naming-file/revenue_share.csv";

  private final S3VersionService s3VersionService;

  public RevenueShareFileService(S3VersionService s3VersionService) {
    this.s3VersionService = s3VersionService;
  }

  public RevenueShareFileResponse getSnapshot() {
    try (ResponseInputStream<GetObjectResponse> ris =
        s3VersionService.getFileContent(BUCKET_NAME, FILE_KEY, null)) {
      String fileVersion = ris.response().versionId();
      List<PrebidRevenueShareDto> records = parseCsv(ris);
      List<S3FileVersionInfo> versions = s3VersionService.listVersions(BUCKET_NAME, FILE_KEY);
      return RevenueShareFileResponse.builder()
          .fileVersion(fileVersion)
          .records(records)
          .versions(versions)
          .build();
    } catch (NoSuchKeyException e) {
      throw new IllegalStateException(
          "Revenue share file not found in S3. Upload the file before requesting it.", e);
    } catch (Exception e) {
      throw new RuntimeException("Failed to read revenue share file from S3", e);
    }
  }

  public Optional<RevenueShareFileResponse> getAtVersion(String versionId) {
    try (ResponseInputStream<GetObjectResponse> ris =
        s3VersionService.getFileContent(BUCKET_NAME, FILE_KEY, versionId)) {
      String fileVersion = ris.response().versionId();
      List<PrebidRevenueShareDto> records = parseCsv(ris);
      return Optional.of(
          RevenueShareFileResponse.builder()
              .fileVersion(fileVersion)
              .records(records)
              .build());
    } catch (NoSuchKeyException e) {
      return Optional.empty();
    } catch (Exception e) {
      throw new RuntimeException("Failed to read revenue share file from S3", e);
    }
  }

  private List<PrebidRevenueShareDto> parseCsv(ResponseInputStream<GetObjectResponse> ris) {
    InputStreamReader reader = new InputStreamReader(ris);
    return new CsvToBeanBuilder<PrebidRevenueShareDto>(reader)
        .withType(PrebidRevenueShareDto.class)
        .build()
        .parse();
  }
}

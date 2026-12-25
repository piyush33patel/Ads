package com.ads.analytics.service.util;

import com.ads.analytics.dto.S3FileVersionInfo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectVersionsRequest;
import software.amazon.awssdk.services.s3.model.ListObjectVersionsResponse;
import software.amazon.awssdk.services.s3.model.ObjectVersion;

@Service
public class S3VersionService {

  private final S3Client s3Client;

  public S3VersionService(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  public List<S3FileVersionInfo> listVersions(String bucket, String key) {
    List<S3FileVersionInfo> versions = new ArrayList<>();
    String keyMarker = null;
    String versionIdMarker = null;
    ListObjectVersionsResponse resp;
    do {
      ListObjectVersionsRequest.Builder req = ListObjectVersionsRequest.builder()
          .bucket(bucket).prefix(key).maxKeys(1000);
      if (keyMarker != null) {
        req.keyMarker(keyMarker).versionIdMarker(versionIdMarker);
      }
      resp = s3Client.listObjectVersions(req.build());
      for (ObjectVersion ov : resp.versions()) {
        if (key.equals(ov.key())) {
          versions.add(
              S3FileVersionInfo.builder()
                  .versionId(ov.versionId())
                  .isLatest(ov.isLatest())
                  .lastModified(ov.lastModified())
                  .build());
        }
      }
      keyMarker = resp.nextKeyMarker();
      versionIdMarker = resp.nextVersionIdMarker();
    } while (Boolean.TRUE.equals(resp.isTruncated()));

    versions.sort(
        Comparator.comparing(S3FileVersionInfo::getLastModified,
            Comparator.nullsLast(Comparator.naturalOrder())).reversed());
    return versions;
  }

  public ResponseInputStream<GetObjectResponse> getFileContent(
      String bucket, String key, String versionId) {
    GetObjectRequest.Builder req = GetObjectRequest.builder().bucket(bucket).key(key);
    if (versionId != null) {
      req.versionId(versionId);
    }
    return s3Client.getObject(req.build());
  }
}

package com.ads.analytics.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class S3FileVersionInfo {

  private String versionId;
  private Boolean isLatest;
  private Instant lastModified;
}

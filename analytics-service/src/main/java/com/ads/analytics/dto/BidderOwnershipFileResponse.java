package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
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
public class BidderOwnershipFileResponse {

  private String fileVersion;
  private List<WrapperBidderOwnershipCsvDto> records;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private List<S3FileVersionInfo> versions;
}

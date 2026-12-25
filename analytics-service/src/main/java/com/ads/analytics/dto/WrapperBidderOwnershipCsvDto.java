package com.ads.analytics.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WrapperBidderOwnershipCsvDto {

  @CsvBindByName(column = "wrapId")
  private String wrapId;
  @CsvBindByName(column = "bidderCode")
  private String bidderCode;
  @CsvBindByName(column = "domain")
  private String domain;
  @CsvBindByName(column = "isPlatformOwner")
  private Boolean isPlatformOwner;
}

package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdxReplicationDto {

  private String date;
  private String adUnit;
  private String country;
  private String wrapId;
  private String operatingSystem;
  private String browserCategory;
  private String deviceCategory;
  private Long impressions;
  private Double revenue;
  private Long measuredImpressions;
  private Long viewedImpressions;
}
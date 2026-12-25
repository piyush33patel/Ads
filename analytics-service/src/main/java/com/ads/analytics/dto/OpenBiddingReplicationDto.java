package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenBiddingReplicationDto {

  private String date;
  private String adUnit;
  private String country;
  private String wrapId;
  private Long impressions;
  private Double revenue;
}
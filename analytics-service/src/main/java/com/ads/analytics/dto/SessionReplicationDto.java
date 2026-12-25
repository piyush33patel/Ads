package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SessionReplicationDto {

  private String date;
  private String domain;
  private String country;
  private String browserCategory;
  private String deviceCategory;
  private String operatingSystem;
  private Long sessions;
}

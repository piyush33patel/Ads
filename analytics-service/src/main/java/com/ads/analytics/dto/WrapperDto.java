package com.ads.analytics.dto;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WrapperDto {

  private Long id;
  private String displayName;
  private String wrapperId;
  private String networkCode;
  private String client;
  private List<UrlConfig> urls;
  private List<String> accountManagers;
}
package com.ads.analytics.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WrapIdRevenueShareDto {

  private String wrapId;
  private String domain;
  private Float revenueShare;
  private Float saasFee;
}
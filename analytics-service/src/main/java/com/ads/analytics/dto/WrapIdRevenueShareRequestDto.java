package com.ads.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WrapIdRevenueShareRequestDto {

  private String wrapId;
  private String domain;
  private Float revenueShare;
  private Float saasFee;
}
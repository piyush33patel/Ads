package com.ads.analytics.dto;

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
public class WrapperBidderOwnershipResponse {

  private String wrapId;
  private String displayName;
  private String bidderCode;
  private Boolean isPlatformOwner;
}
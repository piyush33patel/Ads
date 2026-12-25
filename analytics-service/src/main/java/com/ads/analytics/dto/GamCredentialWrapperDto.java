  package com.ads.analytics.dto;

import com.ads.analytics.constant.GamConnectionStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GamCredentialWrapperDto {

  private String networkCode;
  private LocalDateTime createdAt;
  private Boolean isConnected;
  private GamConnectionStatus status;
  private List<WrapperBasicDto> wrappers;
}
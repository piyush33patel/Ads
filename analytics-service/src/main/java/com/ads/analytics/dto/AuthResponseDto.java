package com.ads.analytics.dto;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.MDC;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponseDto {

  private String accessToken;
  private String idToken;
  private String refreshToken;
  private String tokenType;
  private Integer expiresIn;

  private boolean success;
  private String message;

  @Builder.Default
  private String correlationId = MDC.get(CORRELATION_ID);
}
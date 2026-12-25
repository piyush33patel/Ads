package com.ads.analytics.dto;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import org.slf4j.MDC;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {

  private String message;
  @Builder.Default
  private String correlationId = MDC.get(CORRELATION_ID);
}
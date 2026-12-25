package com.ads.analytics.dto;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;
import lombok.Data;
import org.slf4j.MDC;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalyticsResponseDto {

  private List<AnalyticsRowDto> data;
  private AnalyticsRowDto totals;
  private String status;
  private String message;
  private String correlationId;
  private Boolean previewTruncated;

  @JsonIgnore
  private Map<String, String> queryExecutionIds;

  public AnalyticsResponseDto(List<AnalyticsRowDto> data, AnalyticsRowDto totals) {
    this.data = data;
    this.totals = totals;
    this.status = "SUCCESS";
    this.correlationId = MDC.get(CORRELATION_ID);
  }

  public AnalyticsResponseDto(List<AnalyticsRowDto> data) {
    this(data, null);
  }

  public AnalyticsResponseDto(String message, String status) {
    this.message = message;
    this.status = status;
  }
} 
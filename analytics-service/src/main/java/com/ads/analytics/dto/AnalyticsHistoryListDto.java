package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalyticsHistoryListDto {

  private String correlationId;
  private String pathEmail;
  private Long timeTakenMs;
  private LocalDateTime createdAt;
  private String queryParamsJson;
  private Integer rowCount;
  private Boolean maxRowThresholdReached;
  private Boolean downloadable;
}

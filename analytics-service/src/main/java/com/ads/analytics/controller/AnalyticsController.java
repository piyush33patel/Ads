package com.ads.analytics.controller;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsHistoryListDto;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.impl.AnalyticsHistoryService;
import com.ads.analytics.service.impl.AnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

  private final AnalyticsService analyticsService;
  private final AnalyticsHistoryService analyticsHistoryService;
  private final ObjectMapper objectMapper;

  public AnalyticsController(AnalyticsService analyticsService,
      AnalyticsHistoryService analyticsHistoryService,
      ObjectMapper objectMapper) {
    this.analyticsService = analyticsService;
    this.analyticsHistoryService = analyticsHistoryService;
    this.objectMapper = objectMapper;
  }

  @Authenticate
  @GetMapping("/{pathEmail}/")
  public ResponseEntity<AnalyticsResponseDto> getResults(@PathVariable String pathEmail,
      @ModelAttribute QueryParams queryParams, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    Boolean isAdmin = (Boolean) request.getAttribute("is_admin");
    log.info("requestEmail={}, isAdmin={}, queryParams={}", requestEmail, isAdmin, queryParams);

    long startTime = System.currentTimeMillis();
    AnalyticsResponseDto response = analyticsService.getResults(requestEmail, isAdmin, pathEmail,
        queryParams);
    long timeTakenMs = System.currentTimeMillis() - startTime;

    String correlationId = MDC.get(CORRELATION_ID);
    if (!queryParams.getReports().contains(ReportType.PREBID_INSIGHTS)) {
      try {
        int rowCount = response.getData() != null ? response.getData().size() : 0;
        Map<String, String> rawQueryParams = new HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
          if (v != null && v.length > 0) {
            rawQueryParams.put(k, String.join(",", v));
          }
        });
        String queryParamsJson = objectMapper.writeValueAsString(rawQueryParams);
        analyticsHistoryService.saveHistory(correlationId, requestEmail, pathEmail, isAdmin,
            queryParamsJson, response.getQueryExecutionIds(), timeTakenMs, rowCount);
      } catch (Exception e) {
        log.error("Failed to save analytics history for correlationId={}", correlationId, e);
      }
    }

    return ResponseEntity.ok(response);
  }

  @Authenticate
  @GetMapping("/history")
    public ResponseEntity<List<AnalyticsHistoryListDto>> getHistory(HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Fetching analytics history for requestEmail={}", requestEmail);
    return ResponseEntity.ok(analyticsHistoryService.getHistoryList(requestEmail));
  }

  @Authenticate
  @GetMapping("/history/{correlationId}")
  public ResponseEntity<AnalyticsResponseDto> getHistoryDetail(
      @PathVariable String correlationId, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Replaying analytics history for correlationId={}, requestEmail={}", correlationId,
        requestEmail);
    return ResponseEntity.ok(analyticsHistoryService.replayReport(correlationId, requestEmail));
  }
}
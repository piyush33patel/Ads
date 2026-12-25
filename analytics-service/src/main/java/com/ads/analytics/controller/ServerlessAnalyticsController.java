package com.ads.analytics.controller;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.DownloadUrlDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.impl.AnalyticsHistoryService;
import com.ads.analytics.service.serverless.ServerlessAnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serverless analytics endpoint. Mirrors {@link AnalyticsController#getResults}'s contract but
 * routes to {@link ServerlessAnalyticsService} (two-stage Athena post-processing). Kept as a
 * separate route so the legacy {@code /api/v1/analytics} path — including Prebid Insights and the
 * publisher/scheduled consumers of {@code AnalyticsService} — is untouched. Restricted to PREBID /
 * ADX / APS / OPEN_BIDDING (enforced in the service, 400 otherwise).
 */
@Slf4j
@RestController
@RequestMapping("/api/v2/analytics")
public class ServerlessAnalyticsController {

  private final ServerlessAnalyticsService serverlessAnalyticsService;
  private final AnalyticsHistoryService analyticsHistoryService;
  private final ObjectMapper objectMapper;
  private final AthenaConfig athenaConfig;

  public ServerlessAnalyticsController(ServerlessAnalyticsService serverlessAnalyticsService,
      AnalyticsHistoryService analyticsHistoryService, ObjectMapper objectMapper,
      AthenaConfig athenaConfig) {
    this.serverlessAnalyticsService = serverlessAnalyticsService;
    this.analyticsHistoryService = analyticsHistoryService;
    this.objectMapper = objectMapper;
    this.athenaConfig = athenaConfig;
  }

  @Authenticate
  @GetMapping("/{pathEmail}/")
  public ResponseEntity<AnalyticsResponseDto> getResults(@PathVariable String pathEmail,
      @ModelAttribute QueryParams queryParams, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    Boolean isAdmin = (Boolean) request.getAttribute("is_admin");
    log.info("serverless requestEmail={}, isAdmin={}, queryParams={}", requestEmail, isAdmin,
        queryParams);

    long startTime = System.currentTimeMillis();
    AnalyticsResponseDto response = serverlessAnalyticsService.getResults(requestEmail, isAdmin,
        pathEmail, queryParams);
    long timeTakenMs = System.currentTimeMillis() - startTime;

    String correlationId = MDC.get(CORRELATION_ID);
    try {
      int rowCount = response.getData() != null ? response.getData().size() : 0;
      boolean maxRowThresholdReached = Boolean.TRUE.equals(response.getPreviewTruncated());
      Map<String, String> rawQueryParams = new HashMap<>();
      request.getParameterMap().forEach((k, v) -> {
        if (v != null && v.length > 0) {
          rawQueryParams.put(k, String.join(",", v));
        }
      });
      String queryParamsJson = objectMapper.writeValueAsString(rawQueryParams);
      analyticsHistoryService.saveHistory(correlationId, requestEmail, pathEmail, isAdmin,
          queryParamsJson, response.getQueryExecutionIds(), timeTakenMs, rowCount,
          maxRowThresholdReached);
    } catch (Exception e) {
      log.error("Failed to save analytics history for correlationId={}", correlationId, e);
    }

    return ResponseEntity.ok(response);
  }

  @Authenticate
  @GetMapping("/{pathEmail}/download/{correlationId}")
  public ResponseEntity<DownloadUrlDto> download(@PathVariable String pathEmail,
      @PathVariable String correlationId, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("serverless CSV download requestEmail={}, correlationId={}", requestEmail,
        correlationId);
    String url = analyticsHistoryService.getServerlessDownloadUrl(correlationId, requestEmail);
    Instant expiryDate = Instant.now()
        .plus(athenaConfig.getDownloadUrlReuseMinutes(), ChronoUnit.MINUTES);
    return ResponseEntity.ok(new DownloadUrlDto(url, expiryDate.toString()));
  }
}

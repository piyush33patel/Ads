package com.ads.analytics.service.impl;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsHistoryListDto;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.entity.AnalyticsQueryHistory;
import com.ads.analytics.repository.AnalyticsQueryHistoryRepository;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingPipeline;
import com.ads.analytics.service.pipeline.handlers.AccessValidatorHandler;
import com.ads.analytics.service.pipeline.handlers.AggregateResultsHandler;
import com.ads.analytics.service.pipeline.handlers.BootstrapValuesHandler;
import com.ads.analytics.service.pipeline.handlers.CountryNamingHandler;
import com.ads.analytics.service.pipeline.handlers.FetchReportsFromHistoryHandler;
import com.ads.analytics.service.pipeline.handlers.FormatResultsHandler;
import com.ads.analytics.service.serverless.ServerlessAnalyticsService;
import com.ads.analytics.service.util.AthenaQueryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
public class AnalyticsHistoryService {

  private final AnalyticsQueryHistoryRepository repository;
  private final ObjectMapper objectMapper;

  private final AccessValidatorHandler accessValidatorHandler;
  private final BootstrapValuesHandler bootstrapValuesHandler;
  private final FetchReportsFromHistoryHandler fetchReportsFromHistoryHandler;
  private final CountryNamingHandler countryNamingHandler;
  private final AggregateResultsHandler aggregateResultsHandler;
  private final FormatResultsHandler formatResultsHandler;
  private final ServerlessAnalyticsService serverlessAnalyticsService;
  private final AthenaQueryService athenaQueryService;

  public AnalyticsHistoryService(AnalyticsQueryHistoryRepository repository,
      ObjectMapper objectMapper, AccessValidatorHandler accessValidatorHandler,
      BootstrapValuesHandler bootstrapValuesHandler,
      FetchReportsFromHistoryHandler fetchReportsFromHistoryHandler,
      CountryNamingHandler countryNamingHandler, AggregateResultsHandler aggregateResultsHandler,
      FormatResultsHandler formatResultsHandler,
      ServerlessAnalyticsService serverlessAnalyticsService,
      AthenaQueryService athenaQueryService) {
    this.repository = repository;
    this.objectMapper = objectMapper;
    this.accessValidatorHandler = accessValidatorHandler;
    this.bootstrapValuesHandler = bootstrapValuesHandler;
    this.fetchReportsFromHistoryHandler = fetchReportsFromHistoryHandler;
    this.countryNamingHandler = countryNamingHandler;
    this.aggregateResultsHandler = aggregateResultsHandler;
    this.formatResultsHandler = formatResultsHandler;
    this.serverlessAnalyticsService = serverlessAnalyticsService;
    this.athenaQueryService = athenaQueryService;
  }

  /**
   * Legacy overload: the {@code /api/v1/analytics} path is row-capped and never serves a truncated
   * preview, so its result count is always the true total. Delegates with the max-row flag unset.
   */
  public void saveHistory(String correlationId, String requestEmail, String pathEmail,
      Boolean isAdmin, String queryParamsJson, Map<String, String> queryExecutionIds,
      long timeTakenMs, int rowCount) {
    saveHistory(correlationId, requestEmail, pathEmail, isAdmin, queryParamsJson, queryExecutionIds,
        timeTakenMs, rowCount, false);
  }

  /**
   * @param maxRowThresholdReached true when {@code rowCount} is a capped preview size (the
   *                               serverless result had more rows than the preview limit);
   *                               persisted so the history UI can render "{rowCount}+" instead of
   *                               implying an exact count.
   */
  public void saveHistory(String correlationId, String requestEmail, String pathEmail,
      Boolean isAdmin, String queryParamsJson, Map<String, String> queryExecutionIds,
      long timeTakenMs, int rowCount, boolean maxRowThresholdReached) {
    AnalyticsQueryHistory history = AnalyticsQueryHistory.builder()
        .correlationId(correlationId)
        .requestEmail(requestEmail)
        .pathEmail(pathEmail)
        .isAdmin(isAdmin)
        .queryParamsJson(queryParamsJson)
        .prebidQeid(queryExecutionIds.get(ReportType.PREBID.name()))
        .adxQeid(queryExecutionIds.get(ReportType.ADX.name()))
        .apsQeid(queryExecutionIds.get(ReportType.APS.name()))
        .openBiddingQeid(queryExecutionIds.get(ReportType.OPEN_BIDDING.name()))
        .totalImpressionsQeid(queryExecutionIds.get(ReportType.TOTAL_IMPRESSIONS.name()))
        .pageViewQeid(queryExecutionIds.get(ReportType.PAGE_VIEW.name()))
        .sessionQeid(queryExecutionIds.get(ReportType.SESSION.name()))
        .adRequestQeid(queryExecutionIds.get(ReportType.AD_REQUEST.name()))
        .serverlessFinalQeid(queryExecutionIds.get(ServerlessAnalyticsService.COMPOSITE_QEID_KEY))
        .timeTakenMs(timeTakenMs)
        .rowCount(rowCount)
        .maxRowThresholdReached(maxRowThresholdReached)
        .build();

    repository.save(history);
    log.info("Saved analytics history for correlationId={}", correlationId);
  }

  public List<AnalyticsHistoryListDto> getHistoryList(String requestEmail) {
    return repository.findByRequestEmailOrderByCreatedAtDesc(requestEmail).stream()
        .map(h -> AnalyticsHistoryListDto.builder()
            .correlationId(h.getCorrelationId())
            .pathEmail(h.getPathEmail())
            .timeTakenMs(h.getTimeTakenMs())
            .createdAt(h.getCreatedAt())
            .queryParamsJson(h.getQueryParamsJson())
            .rowCount(h.getRowCount())
            .maxRowThresholdReached(Boolean.TRUE.equals(h.getMaxRowThresholdReached()))
            .downloadable(h.getServerlessFinalQeid() != null)
            .build())
        .toList();
  }

  public AnalyticsResponseDto replayReport(String correlationId, String requestEmail) {
    AnalyticsQueryHistory history = repository.findByCorrelationId(correlationId).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
            "History not found for correlationId=" + correlationId));

    if (!history.getRequestEmail().equals(requestEmail)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN,
          "You are not authorized to access this history record");
    }

    QueryParams queryParams = deserializeQueryParams(history.getQueryParamsJson());

    // Serverless rows: the per-report qeids are UNLOADs with no fetchable result CSV, so the
    // legacy pipeline below cannot replay them. The stage-2 result is already final — fetch it. The
    // originally-requested metrics drive which projected base columns to strip from the rows.
    if (history.getServerlessFinalQeid() != null) {
      return serverlessAnalyticsService.replayFromFinalResult(history.getServerlessFinalQeid(),
          correlationId, queryParams.getMetrics());
    }

    Map<String, String> executionIds = extractExecutionIds(history);

    DataProcessingContext context = new DataProcessingContext(history.getRequestEmail(),
        history.getIsAdmin(), history.getPathEmail(), queryParams);
    context.setQueryExecutionIds(executionIds);

    DataProcessingPipeline pipeline = new DataProcessingPipeline()
        .addHandler(accessValidatorHandler)
        .addHandler(bootstrapValuesHandler)
        .addHandler(fetchReportsFromHistoryHandler)
        .addHandler(countryNamingHandler)
        .addHandler(aggregateResultsHandler)
        .addHandler(formatResultsHandler);

    pipeline.execute(context);

    AnalyticsResponseDto response = new AnalyticsResponseDto(context.getRows(),
        context.getAggregatedRow());
    // carry the ORIGINAL correlationId (not this replay request's): consumers
    // like the sheets export key history lookups off the id in the response
    response.setCorrelationId(correlationId);
    return response;
  }

  /**
   * Returns a short-lived presigned S3 URL to download the FULL result CSV of a serverless (v2)
   * report, keyed by its correlationId. The on-screen table is only a preview, so this is how users
   * get the complete (potentially &gt;100k-row) report without the JVM ever streaming it.
   * Authorizes against the history record's owner, then presigns the <b>labeled</b> download CSV —
   * a second projection of the stage-2 fusion whose headers are human-readable labels and which
   * omits the ratio base columns. That CSV is generated lazily on the first download and its qeid
   * cached on the history row, so repeat downloads reuse the same S3 object. Only serverless rows
   * (those with a {@code serverlessFinalQeid}) are downloadable — legacy rows have no single final
   * result CSV.
   */
  public String getServerlessDownloadUrl(String correlationId, String requestEmail) {
    AnalyticsQueryHistory history = findOwnedServerlessHistory(correlationId, requestEmail);
    String downloadQeid = getOrBuildDownloadQeid(correlationId, history);
    String filename = "report-" + correlationId + ".csv";
    return athenaQueryService.presignResultCsvUrl(downloadQeid, filename);
  }

  /**
   * The query-execution id of a serverless report's FULL labeled result CSV (built lazily and cached
   * on the history row, shared with {@link #getServerlessDownloadUrl}). The Google-Sheets export
   * streams this CSV's S3 object straight into Drive, so the full report reaches the sheet without
   * the JVM ever materializing the rows. Enforces ownership; only serverless reports are eligible.
   */
  public String getServerlessDownloadQeid(String correlationId, String requestEmail) {
    AnalyticsQueryHistory history = findOwnedServerlessHistory(correlationId, requestEmail);
    return getOrBuildDownloadQeid(correlationId, history);
  }

  /**
   * Total data-row count of a serverless report — the number of rows an export would write — via a
   * lightweight Athena {@code COUNT(*)}. Used to enforce Google Sheets' cell limit before an export
   * so oversized reports are rejected with a clear error instead of failing Drive's conversion.
   * Enforces ownership; only serverless reports are eligible.
   */
  public long getServerlessReportRowCount(String correlationId, String requestEmail) {
    AnalyticsQueryHistory history = findOwnedServerlessHistory(correlationId, requestEmail);
    QueryParams queryParams = deserializeQueryParams(history.getQueryParamsJson());
    return serverlessAnalyticsService.countReportRows(correlationId, queryParams,
        reconstructMainLegs(history), reconstructSuppLegs(history));
  }

  /**
   * Loads the history row for a serverless report after checking it exists, is owned by the caller,
   * and actually has a serverless final result (legacy rows have no single downloadable CSV).
   */
  private AnalyticsQueryHistory findOwnedServerlessHistory(String correlationId,
      String requestEmail) {
    AnalyticsQueryHistory history = repository.findByCorrelationId(correlationId).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
            "History not found for correlationId=" + correlationId));

    if (!history.getRequestEmail().equals(requestEmail)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN,
          "You are not authorized to access this history record");
    }

    if (history.getServerlessFinalQeid() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "This report has no downloadable result (not a serverless report)");
    }
    return history;
  }

  /**
   * Returns the cached labeled-download-CSV qeid, generating it once (and caching on the history row)
   * on first use so repeat downloads/exports reuse the same S3 object.
   */
  private String getOrBuildDownloadQeid(String correlationId, AnalyticsQueryHistory history) {
    String downloadQeid = history.getServerlessDownloadQeid();
    if (downloadQeid == null) {
      QueryParams queryParams = deserializeQueryParams(history.getQueryParamsJson());
      downloadQeid = serverlessAnalyticsService.buildLabeledDownloadCsv(correlationId, queryParams,
          reconstructMainLegs(history), reconstructSuppLegs(history));
      history.setServerlessDownloadQeid(downloadQeid);
      repository.save(history);
      log.info("Generated labeled download CSV for correlationId={}, qeid={}", correlationId,
          downloadQeid);
    }
    return downloadQeid;
  }

  /**
   * The fused report legs that ran, reconstructed from the per-leg qeids persisted on the history
   * row. These drive the download query's {@code report_type IN (...)} filter — the exact set the
   * original fusion read.
   */
  private List<ReportType> reconstructMainLegs(AnalyticsQueryHistory history) {
    List<ReportType> legs = new ArrayList<>();
    if (history.getPrebidQeid() != null) {
      legs.add(ReportType.PREBID);
    }
    if (history.getAdxQeid() != null) {
      legs.add(ReportType.ADX);
    }
    if (history.getApsQeid() != null) {
      legs.add(ReportType.APS);
    }
    if (history.getOpenBiddingQeid() != null) {
      legs.add(ReportType.OPEN_BIDDING);
    }
    return legs;
  }

  /**
   * The supplementary legs (page-view / session / ad-request) that ran, reconstructed from their
   * persisted qeids, or empty when none ran.
   */
  private List<ReportType> reconstructSuppLegs(AnalyticsQueryHistory history) {
    List<ReportType> legs = new ArrayList<>();
    if (history.getPageViewQeid() != null) {
      legs.add(ReportType.PAGE_VIEW);
    }
    if (history.getSessionQeid() != null) {
      legs.add(ReportType.SESSION);
    }
    if (history.getAdRequestQeid() != null) {
      legs.add(ReportType.AD_REQUEST);
    }
    return legs;
  }

  private QueryParams deserializeQueryParams(String json) {
    try {
      Map<String, Object> raw = objectMapper.readValue(json, new TypeReference<>() {
      });
      return QueryParams.builder()
          .reports((String) raw.get("reports"))
          .dateFrom((String) raw.get("dateFrom"))
          .dateTo((String) raw.get("dateTo"))
          .dates(parseList(raw.get("dates")))
          .query((String) raw.get("query"))
          .dimensions(parseList(raw.get("dimensions")))
          .metrics(parseList(raw.get("metrics")))
          .filters((String) raw.get("filters"))
          .timeZone((String) raw.get("timeZone"))
          .build();
    } catch (JsonProcessingException e) {
      log.error("Failed to deserialize QueryParams from JSON", e);
      throw new RuntimeException("Failed to deserialize QueryParams", e);
    }
  }

  @SuppressWarnings("unchecked")
  private List<String> parseList(Object obj) {
    if (obj == null) {
      return null;
    }
    if (obj instanceof List) {
      return new java.util.ArrayList<>((List<String>) obj);
    }
    if (obj instanceof String) {
      return new java.util.ArrayList<>(java.util.Arrays.asList(((String) obj).split(",")));
    }
    return null;
  }

  private Map<String, String> extractExecutionIds(AnalyticsQueryHistory history) {
    Map<String, String> ids = new LinkedHashMap<>();
    putIfNotNull(ids, ReportType.PREBID.name(), history.getPrebidQeid());
    putIfNotNull(ids, ReportType.ADX.name(), history.getAdxQeid());
    putIfNotNull(ids, ReportType.APS.name(), history.getApsQeid());
    putIfNotNull(ids, ReportType.OPEN_BIDDING.name(), history.getOpenBiddingQeid());
    putIfNotNull(ids, ReportType.TOTAL_IMPRESSIONS.name(), history.getTotalImpressionsQeid());
    putIfNotNull(ids, ReportType.PAGE_VIEW.name(), history.getPageViewQeid());
    putIfNotNull(ids, ReportType.SESSION.name(), history.getSessionQeid());
    putIfNotNull(ids, ReportType.AD_REQUEST.name(), history.getAdRequestQeid());
    return ids;
  }

  private void putIfNotNull(Map<String, String> map, String key, String value) {
    if (value != null) {
      map.put(key, value);
    }
  }
}

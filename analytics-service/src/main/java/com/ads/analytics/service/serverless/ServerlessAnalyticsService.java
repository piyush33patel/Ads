package com.ads.analytics.service.serverless;

import static com.ads.analytics.constant.GenericConstants.CORRELATION_ID;

import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.constant.Number;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.impl.AdxReportingService;
import com.ads.analytics.service.impl.ApsReportingService;
import com.ads.analytics.service.impl.OpenBiddingReportingService;
import com.ads.analytics.service.impl.PrebidReportingService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.handlers.AccessValidatorHandler;
import com.ads.analytics.service.pipeline.handlers.AggregateResultsHandler;
import com.ads.analytics.service.pipeline.handlers.BootstrapValuesHandler;
import com.ads.analytics.service.util.AthenaPreviewResult;
import com.ads.analytics.service.util.AthenaQueryService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Runs analytics with a two-stage Athena design that pushes the post-processing down into SQL
 * instead of doing it in the JVM. Exposes the same {@code getResults} signature as
 * {@code AnalyticsService}, so it is a drop-in behind the controller.
 *
 * <p>Stage 1 (fan-out): each in-scope report leg runs as an {@code UNLOAD}, writing its rows as
 * Parquet to a per-request temporary location — all legs in parallel, fail-fast if any leg fails.
 * Stage 2 (fusion): a single SELECT reads those legs back and fuses them, names countries and
 * computes ratios, doing in one query the per-row work the JVM handler chain used to do. The JSON
 * response is a bounded preview; the grand-total row is built in the JVM over that preview and only
 * for small reports (the full result is served from S3 via the CSV download).
 *
 * <p>Scope: PREBID / ADX / APS / OPEN_BIDDING only. PREBID_INSIGHTS / TOTAL_IMPRESSIONS and the
 * supplementary (page-view / session / ad-request) appends still run on the legacy JVM path.
 */
@Slf4j
@Service
public class ServerlessAnalyticsService {

  static final Set<ReportType> SUPPORTED_REPORTS = Set.of(
      ReportType.PREBID, ReportType.ADX, ReportType.APS, ReportType.OPEN_BIDDING);

  /**
   * Key under which the stage-2 fusion query's execution id is reported in
   * {@code queryExecutionIds}; persisted to {@code AnalyticsQueryHistory.serverlessFinalQeid} for
   * replay.
   */
  public static final String COMPOSITE_QEID_KEY = "COMPOSITE";

  private final AccessValidatorHandler accessValidatorHandler;
  private final BootstrapValuesHandler bootstrapValuesHandler;
  private final PrebidReportingService prebidReportingService;
  private final AdxReportingService adxReportingService;
  private final ApsReportingService apsReportingService;
  private final OpenBiddingReportingService openBiddingReportingService;
  private final ServerlessQueryAssembler assembler;
  private final ServerlessSupplementaryLegBuilder supplementaryLegBuilder;
  private final AggregateResultsHandler aggregateResultsHandler;
  private final ServerlessTotalsFormatter totalsFormatter;
  private final AthenaQueryService athenaQueryService;
  private final AthenaConfig athenaConfig;
  private final Executor reportingExecutor;

  public ServerlessAnalyticsService(AccessValidatorHandler accessValidatorHandler,
      BootstrapValuesHandler bootstrapValuesHandler, PrebidReportingService prebidReportingService,
      AdxReportingService adxReportingService, ApsReportingService apsReportingService,
      OpenBiddingReportingService openBiddingReportingService, ServerlessQueryAssembler assembler,
      ServerlessSupplementaryLegBuilder supplementaryLegBuilder,
      AggregateResultsHandler aggregateResultsHandler, ServerlessTotalsFormatter totalsFormatter,
      AthenaQueryService athenaQueryService, AthenaConfig athenaConfig,
      @Qualifier("applicationTaskExecutor") Executor reportingExecutor) {
    this.accessValidatorHandler = accessValidatorHandler;
    this.bootstrapValuesHandler = bootstrapValuesHandler;
    this.prebidReportingService = prebidReportingService;
    this.adxReportingService = adxReportingService;
    this.apsReportingService = apsReportingService;
    this.openBiddingReportingService = openBiddingReportingService;
    this.assembler = assembler;
    this.supplementaryLegBuilder = supplementaryLegBuilder;
    this.aggregateResultsHandler = aggregateResultsHandler;
    this.totalsFormatter = totalsFormatter;
    this.athenaQueryService = athenaQueryService;
    this.athenaConfig = athenaConfig;
    this.reportingExecutor = reportingExecutor;
  }

  /**
   * Entry point: authorizes the request, fans out the report legs (stage 1) and fuses them into the
   * final response (stage 2). The returned response also carries every leg's query-execution id
   * plus the stage-2 id under {@link #COMPOSITE_QEID_KEY}, which is persisted for later replay.
   */
  public AnalyticsResponseDto getResults(String requestEmail, Boolean isAdmin, String pathEmail,
      QueryParams queryParams) {
    DataProcessingContext context = new DataProcessingContext(requestEmail, isAdmin, pathEmail,
        queryParams);

    // Reused JVM handlers: authorize + resolve permitted domains, then rewrite the metric working
    // copy into base columns (leaving originalQueryParams intact for stage-2 projection).
    accessValidatorHandler.handle(context);
    bootstrapValuesHandler.handle(context);

    List<ReportType> legs = validateAndCollectReports(context.getQueryParams());
    List<ServerlessSupplementaryLegBuilder.SupplementaryLeg> suppLegs = supplementaryLegBuilder.build(
        context);
    String correlationId = MDC.get(CORRELATION_ID);

    Map<String, String> executionIds = runStageOne(context, legs, suppLegs, correlationId);
    List<ReportType> suppReportTypes = suppLegs.stream()
        .map(ServerlessSupplementaryLegBuilder.SupplementaryLeg::reportType).toList();
    AthenaPreviewResult<AnalyticsRowDto> fusion = runStageTwo(context, correlationId, legs,
        suppReportTypes);
    executionIds.put(COMPOSITE_QEID_KEY, fusion.queryExecutionId());

    AnalyticsResponseDto response = toPreviewResponse(fusion,
        context.getOriginalQueryParams().getMetrics());
    response.setQueryExecutionIds(executionIds);
    return response;
  }

  /**
   * Rebuilds the response of a past serverless request from its persisted stage-2 execution id. The
   * rows are already fused/named/formatted, so this only re-fetches the result CSV as a preview and
   * rebuilds the JVM totals row (for small results) — no leg re-run.
   */
  public AnalyticsResponseDto replayFromFinalResult(String serverlessFinalQeid,
      String correlationId, List<String> requestedMetrics) {
    AthenaPreviewResult<AnalyticsRowDto> fusion = athenaQueryService.getResultRowsPreview(
        serverlessFinalQeid, AnalyticsRowDto::new, athenaConfig.getServerlessPreviewRowLimit());
    AnalyticsResponseDto response = toPreviewResponse(fusion, requestedMetrics);
    // carry the ORIGINAL correlationId (not this replay request's), matching legacy replay:
    // consumers key history lookups off the id in the response
    response.setCorrelationId(correlationId);
    return response;
  }

  /**
   * Lazily builds the labeled download CSV for a completed serverless report and returns its
   * query-execution id. Re-runs the stage-2 fusion as a second projection whose column headers are
   * the human-readable {@link com.ads.analytics.constant.ReportColumnLabel} labels and which
   * omits the ratio base columns (see {@link ServerlessQueryAssembler#buildDownloadCsvSql}). It
   * reads the same stage-1 legs still staged under {@code correlationId}, so no leg re-run is
   * needed. The caller persists the returned qeid so repeat downloads reuse the resulting S3
   * object.
   *
   * @param queryParams the original request (dimensions + metrics drive the projection)
   * @param mainLegs    the fused report legs that ran (reconstructed from history)
   * @param suppLegs    the supplementary legs that ran, or empty
   */
  public String buildLabeledDownloadCsv(String correlationId, QueryParams queryParams,
      List<ReportType> mainLegs, List<ReportType> suppLegs) {
    DataProcessingContext context = new DataProcessingContext(null, null, null, queryParams);
    String sql = assembler.buildDownloadCsvSql(context, correlationId, mainLegs, suppLegs);
    return athenaQueryService.startAndWait(sql);
  }

  /**
   * Total number of data rows the report's download CSV / Google-Sheets export would contain, via a
   * lightweight {@code COUNT(*)} over the stage-2 fusion. Reads the same staged stage-1 legs (no leg
   * re-run) and materializes nothing in the JVM beyond the single count. Used to enforce Google
   * Sheets' cell limit before exporting.
   *
   * @param queryParams the original request (dimensions drive the grouping the count reflects)
   * @param mainLegs    the fused report legs that ran (reconstructed from history)
   * @param suppLegs    the supplementary legs that ran, or empty
   */
  public long countReportRows(String correlationId, QueryParams queryParams,
      List<ReportType> mainLegs, List<ReportType> suppLegs) {
    DataProcessingContext context = new DataProcessingContext(null, null, null, queryParams);
    String sql = assembler.buildRowCountSql(context, correlationId, mainLegs, suppLegs);
    String qeid = athenaQueryService.startAndWait(sql);
    return athenaQueryService.readScalarLong(qeid);
  }

  /**
   * Builds the response from a bounded stage-2 preview, GAM-style. The Athena query emits no total
   * row; instead a grand-total is computed in the JVM by {@link AggregateResultsHandler} over the
   * preview <b>only when the full result fits within the preview</b> ({@code previewRowLimit} rows
   * or fewer — i.e. {@code hasMore} is false). When the result is larger, {@code previewTruncated}
   * is set, no totals are returned (a partial sum over a truncated preview would be misleading) and
   * the UI points the user at the full-CSV download. Either way the ratio base columns the query
   * projects for the total are stripped from the data rows so the response shows only the requested
   * metrics.
   */
  private AnalyticsResponseDto toPreviewResponse(AthenaPreviewResult<AnalyticsRowDto> fusion,
      List<String> requestedMetrics) {
    List<AnalyticsRowDto> data = fusion.rows();
    boolean truncated = fusion.hasMore();

    AnalyticsRowDto totals = null;
    if (!truncated && !data.isEmpty()) {
      // Small enough to total in the JVM: sum the (full) result, then recompute ratio totals from
      // the summed numerators/denominators.
      totals = aggregateResultsHandler.aggregate(data);
      totalsFormatter.formatTotalsRow(totals);
    }

    // The ratio base columns exist only to build the total; drop them from every returned row so the
    // data rows (and the total) expose just the requested metrics + dimensions.
    List<String> baseColumns = assembler.totalsBaseColumns(
        requestedMetrics == null ? List.of() : requestedMetrics);
    if (!baseColumns.isEmpty()) {
      for (AnalyticsRowDto row : data) {
        totalsFormatter.clearColumns(row, baseColumns);
      }
      if (totals != null) {
        totalsFormatter.clearColumns(totals, baseColumns);
      }
    }

    AnalyticsResponseDto response = new AnalyticsResponseDto(data, totals);
    response.setPreviewTruncated(truncated);
    return response;
  }

  private List<ReportType> validateAndCollectReports(QueryParams queryParams) {
    List<ReportType> requested = queryParams.getReports();
    List<ReportType> legs = new ArrayList<>();
    for (ReportType reportType : requested) {
      if (!SUPPORTED_REPORTS.contains(reportType)) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "Serverless analytics supports only PREBID, ADX, APS, OPEN_BIDDING; got " + reportType);
      }
      legs.add(reportType);
    }
    if (legs.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No supported reports requested");
    }
    return legs;
  }

  /**
   * Stage 1. Runs every leg's UNLOAD in parallel — the main report legs plus any supplementary
   * (page-view / session / ad-request) legs — each written to its own {@code report_type}
   * partition. Any leg failing fails the whole request (fail-fast). Returns each leg's
   * query-execution id keyed by leg name.
   */
  private Map<String, String> runStageOne(DataProcessingContext context, List<ReportType> legs,
      List<ServerlessSupplementaryLegBuilder.SupplementaryLeg> suppLegs, String correlationId) {
    List<WrapperDto> domains = context.getDomainsPermitted();
    QueryParams queryParams = context.getQueryParams();
    Map<String, String> executionIds = new ConcurrentHashMap<>();

    List<CompletableFuture<Void>> futures = new ArrayList<>();
    for (ReportType leg : legs) {
      String legSql = buildLegStatement(leg, domains, queryParams);
      futures.add(unloadLeg(leg, legSql, correlationId, executionIds));
    }
    for (ServerlessSupplementaryLegBuilder.SupplementaryLeg suppLeg : suppLegs) {
      futures.add(unloadLeg(suppLeg.reportType(), suppLeg.sql(), correlationId, executionIds));
    }

    try {
      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
          "A report leg failed; the serverless report is all-or-nothing", e);
    }
    return new LinkedHashMap<>(executionIds);
  }

  /**
   * Wraps one leg's SELECT in UNLOAD and runs it async, recording its qeid under the leg name.
   */
  private CompletableFuture<Void> unloadLeg(ReportType leg, String legSql, String correlationId,
      Map<String, String> executionIds) {
    String unload = assembler.unloadStatement(legSql, assembler.stageTarget(correlationId, leg));
    log.info("Serverless stage-1 UNLOAD for {}", leg);
    return CompletableFuture.runAsync(
        () -> executionIds.put(leg.name(), athenaQueryService.startAndWait(unload)),
        reportingExecutor);
  }

  /**
   * Stage 2. Builds and runs the single fusion SELECT over the legs staged in stage 1, returning a
   * bounded preview of the final rows (one row per dimension key; the totals row, when shown, is
   * built in the JVM — the query itself emits no total).
   */
  private AthenaPreviewResult<AnalyticsRowDto> runStageTwo(DataProcessingContext context,
      String correlationId, List<ReportType> legs, List<ReportType> suppLegs) {
    String fusionSql = assembler.buildFusionSql(context, correlationId, legs, suppLegs);
    // The reader peeks one row past the preview limit to set hasMore, so a report larger than the
    // preview flags truncation (→ no totals) without ever materializing the full result in the JVM.
    return athenaQueryService.executeQueryPreview(fusionSql, true, Number.FOUR * Number.TEN,
        AnalyticsRowDto::new, athenaConfig.getServerlessPreviewRowLimit());
  }

  private String buildLegStatement(ReportType leg, List<WrapperDto> domains,
      QueryParams queryParams) {
    Supplier<String> builder = switch (leg) {
      case PREBID -> () -> prebidReportingService.getFetchStatement(domains, queryParams);
      case ADX -> () -> adxReportingService.getFetchStatement(domains, queryParams);
      case APS -> () -> apsReportingService.getFetchStatement(domains, queryParams);
      case OPEN_BIDDING ->
          () -> openBiddingReportingService.getFetchStatement(domains, queryParams);
      default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "Unsupported serverless leg: " + leg);
    };
    return builder.get();
  }
}

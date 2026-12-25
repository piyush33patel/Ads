package com.ads.analytics.service.serverless;

import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.constant.ReportColumnLabel;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.stereotype.Component;

/**
 * Builds the SQL for the serverless path: the stage-1 leg {@code UNLOAD}s and the stage-2 fusion
 * SELECT ({@code ServerlessAnalyticsService} owns the orchestration).
 *
 * <p>The stage-2 SELECT fuses/appends/names in pure SQL via three CTEs: {@code main} fuses the
 * report legs ({@code GROUP BY} sum), optional {@code supp} covers the page-view / session /
 * ad-request legs, and {@code joined} applies country naming and the main-driven supplementary
 * {@code LEFT JOIN} (supplementary-only dimension keys are dropped, not added, mirroring
 * {@code AnalyticsUtil.addAttribute}). It emits <b>no grand-total row</b> — that is built in the JVM
 * ({@code AggregateResultsHandler}) over the bounded preview, and only for small reports; the outer
 * query projects the ratio base columns (see {@link #totalsBaseColumns}) so the JVM can recompute
 * ratio totals.
 *
 * <p>Parity with the JVM path: two-decimal output is FLOOR-truncation not ROUND, a zero denominator
 * becomes 1 not null, and requested metrics null-fill to 0. Domain display names are resolved inside
 * the legs, so no stage-2 domain lookup is needed.
 */
@Slf4j
@Component
public class ServerlessQueryAssembler {

  private static final String COUNTRY_DIMENSION = "country";
  private static final String OTHERS = "Others";
  private static final String STAGE_ALIAS = "s";
  private static final String MAIN_ALIAS = "m";
  private static final String SUPP_ALIAS = "p";
  private static final String COUNTRY_LOOKUP_ALIAS = "cl";

  // Base columns produced by the supplementary legs (page_view / session / ad_request) rather than
  // the main report legs. Everything a supplementary metric needs that is NOT in this set (e.g.
  // revenue_forPageRpm, impressions) comes from the main legs. Drives which CTE (main vs supp) an
  // outer base-column reference is sourced from.
  private static final Set<String> SUPP_BASE_COLUMNS = Set.of(
      "pageViews", "pageViews_forPageRpm", "pageViews_forNetPageRpm", "pageViews_forPageDensity",
      "sessions", "sessions_forRps", "sessions_forNetRps", "extrapolatedAdRequests",
      "zerothAdRequests");

  private final AthenaConfig athenaConfig;

  public ServerlessQueryAssembler(AthenaConfig athenaConfig) {
    this.athenaConfig = athenaConfig;
  }

  /**
   * A metric whose output is {@code num * scale / max(den, 1)}, floor-truncated to 2 decimals.
   */
  private record Ratio(String numerator, String denominator, int scale) {

  }

  // label -> ratio spec. Mirrors FormatResultsHandler.processXxx exactly.
  private static final Map<String, Ratio> RATIOS = Map.ofEntries(
      Map.entry("cpm", new Ratio("revenue_forCpm", "impressions_forCpm", 1000)),
      Map.entry("netCpm", new Ratio("netRevenue_forNetCpm", "impressions_forNetCpm", 1000)),
      Map.entry("pageRpm", new Ratio("revenue_forPageRpm", "pageViews_forPageRpm", 1000)),
      Map.entry("rps", new Ratio("revenue_forRps", "sessions_forRps", 1000)),
      Map.entry("netPageRpm",
          new Ratio("netRevenue_forNetPageRpm", "pageViews_forNetPageRpm", 1000)),
      Map.entry("netRps", new Ratio("netRevenue_forNetRps", "sessions_forNetRps", 1000)),
      Map.entry("pageDensity",
          new Ratio("impressions_forPageDensity", "pageViews_forPageDensity", 1)),
      Map.entry("viewability",
          new Ratio("viewedImpressions_forViewability", "measuredImpressions_forViewability", 100)),
      Map.entry("fillRate", new Ratio("impressions", "extrapolatedAdRequests", 100)),
      Map.entry("refreshRate", new Ratio("extrapolatedAdRequests", "zerothAdRequests", 100)));

  // Additive metrics projected directly as COALESCE(SUM(col), 0). Everything the user can request
  // that is not a ratio. Ratio base columns (the *_for* helpers) are consumed by RATIOS only and
  // are never projected, matching FormatResultsHandler nulling them out.
  private static final Set<String> ADDITIVE_METRICS = Set.of("revenue", "netRevenue", "impressions",
      "pageViews", "adRequests", "zerothAdRequests", "extrapolatedAdRequests", "bidRequests",
      "bidResponses", "sessions", "userIdSent", "timeToRespond", "avgTimeToRespond",
      "p99TimeToRespond", "p95TimeToRespond", "p90TimeToRespond", "bidDensity", "bidRate",
      "winRate", "saasFees");

  // Additive metrics the JVM path floor-truncates to 2 decimals (AnalyticsRowDto.toTwoDecimals).
  // Integer counts, saasFees and the *TimeToRespond percentiles are NOT floored there, so they stay
  // full precision as a bare SUM.
  private static final Set<String> TWO_DECIMAL_ADDITIVE = Set.of("revenue", "netRevenue",
      "timeToRespond", "winRate", "bidRate", "bidDensity");

  private static final Set<String> TEMPORAL_DIMENSIONS = Set.of("date", "hour", "month");

  /**
   * Lowercase partition value for a report type, e.g. {@code OPEN_BIDDING -> open_bidding}.
   */
  public String partitionValue(ReportType reportType) {
    return reportType.name().toLowerCase(Locale.ROOT);
  }

  /**
   * {@code <serverlessStageLocation>/<correlationId>/<reportTypeLower>/} — the UNLOAD target.
   */
  public String stageTarget(String correlationId, ReportType reportType) {
    String base = athenaConfig.getServerlessStageLocation();
    if (!base.endsWith("/")) {
      base = base + "/";
    }
    return base + correlationId + "/" + partitionValue(reportType) + "/";
  }

  /**
   * Wraps a leg's SELECT in an {@code UNLOAD} writing Parquet to {@code target}. The leg SQL is
   * emitted verbatim — including its own leading {@code WITH} CTEs, which are legal inside
   * {@code UNLOAD(...)} because each leg is its own statement (this is why the two-stage design
   * needs no CTE hoisting).
   */
  public String unloadStatement(String legSql, String target) {
    return "UNLOAD (\n" + legSql + "\n)\nTO '" + target + "'\nWITH (format = 'PARQUET')";
  }

  /**
   * Builds the stage-2 fusion SELECT for the given request. Reads every leg the request wrote under
   * {@code correlationId} from the staging table, fuses the main legs by the requested dimensions,
   * {@code LEFT JOIN}s the supplementary legs on the same dimension key, names countries and
   * recomputes ratios. No grand-total row is emitted — the JVM builds it from the result preview.
   *
   * @param mainLegReportTypes fused report legs (prebid/adx/aps/open_bidding) — the driving set
   * @param suppLegReportTypes supplementary legs that ran (page_view/session/ad_request), or empty
   */
  public String buildFusionSql(DataProcessingContext context, String correlationId,
      List<ReportType> mainLegReportTypes, List<ReportType> suppLegReportTypes) {
    FusionPlan plan = planFusion(context, correlationId, mainLegReportTypes, suppLegReportTypes);

    // Outer aggregation: one row per dimension key. There is NO grand-total row emitted here — the
    // totals row is built in the JVM by AggregateResultsHandler over the (≤ preview-limit) result,
    // and only when the report is small enough to show it. To let the JVM recompute ratio totals
    // (cpm, viewability, …) from summed numerators/denominators, we also project the ratio base
    // columns; the service suppresses them on the data rows (see totalsBaseColumns).
    StringBuilder sb = new StringBuilder(plan.cteBlock());
    List<String> plainDims = plan.dimensions().stream().map(this::plain).toList();
    List<String> baseCols = totalsBaseColumns(requestedMetrics(context));
    sb.append("SELECT\n  ").append(String.join(",\n  ", plainDims));
    for (String metric : plan.metrics()) {
      sb.append(",\n  ").append(metricExpression(metric)).append(" AS ").append(quote(metric));
    }
    for (String baseCol : baseCols) {
      sb.append(",\n  COALESCE(SUM(").append(plain(baseCol)).append("), 0) AS ")
          .append(quote(baseCol));
    }
    sb.append(fromGroupOrder(plan.dimensions()));
    return sb.toString();
  }

  /**
   * Builds the download-ready CSV query for the same report as {@link #buildFusionSql}: identical
   * fusion CTEs, but the outer projection uses the human-readable {@link ReportColumnLabel} labels
   * as column aliases (so the S3 result CSV carries {@code Bidder}, {@code Net CPM}, … as headers,
   * matching the Google-Sheets export) and <b>omits the ratio base columns</b> (they exist only to
   * build the JVM totals row, which the CSV has no need of). Executed lazily on the first CSV
   * download; the result object is presigned for direct S3 download.
   */
  public String buildDownloadCsvSql(DataProcessingContext context, String correlationId,
      List<ReportType> mainLegReportTypes, List<ReportType> suppLegReportTypes) {
    FusionPlan plan = planFusion(context, correlationId, mainLegReportTypes, suppLegReportTypes);

    StringBuilder sb = new StringBuilder(plan.cteBlock());
    List<String> projections = new ArrayList<>();
    for (String dim : plan.dimensions()) {
      projections.add(plain(dim) + " AS " + quote(ReportColumnLabel.labelOf(dim)));
    }
    for (String metric : plan.metrics()) {
      projections.add(metricExpression(metric) + " AS " + quote(ReportColumnLabel.labelOf(metric)));
    }
    sb.append("SELECT\n  ").append(String.join(",\n  ", projections));
    sb.append(fromGroupOrder(plan.dimensions()));
    return sb.toString();
  }

  /**
   * Builds a {@code COUNT(*)} over the same fused, grouped rows as {@link #buildDownloadCsvSql} — the
   * number of data rows the download CSV / Google-Sheets export would contain. Used to enforce Google
   * Sheets' cell limit before an export, without reading the result. Reuses the identical fusion CTEs
   * (so the count matches the export exactly) and drops the outer projection and ORDER BY, counting
   * only the grouped dimension keys.
   */
  public String buildRowCountSql(DataProcessingContext context, String correlationId,
      List<ReportType> mainLegReportTypes, List<ReportType> suppLegReportTypes) {
    FusionPlan plan = planFusion(context, correlationId, mainLegReportTypes, suppLegReportTypes);
    String groupedDims = plan.dimensions().stream().map(this::plain)
        .collect(Collectors.joining(", "));
    return plan.cteBlock()
        + "SELECT COUNT(*) AS row_count FROM (\n  SELECT " + groupedDims
        + "\n  FROM joined\n  GROUP BY " + groupedDims + "\n)";
  }

  /**
   * Shared front half of both stage-2 projections: validates the dimensions, resolves each
   * requested metric's base columns, and builds the {@code WITH main [, supp], joined} CTE block.
   * The two builders ({@link #buildFusionSql} preview/totals, {@link #buildDownloadCsvSql} labeled
   * CSV) differ only in the outer SELECT they append, so keeping the CTEs here guarantees both read
   * exactly the same fused rows.
   */
  private FusionPlan planFusion(DataProcessingContext context, String correlationId,
      List<ReportType> mainLegReportTypes, List<ReportType> suppLegReportTypes) {
    List<String> dimensions = context.getQueryParams().getDimensions();
    if (dimensions == null || dimensions.isEmpty()) {
      // A dimensionless report is a single aggregate row that is simultaneously the only data row
      // and the total; the UI/table model assumes at least one dimension. Deferred.
      throw new UnsupportedOperationException(
          "Serverless path requires at least one dimension (first-cut limitation)");
    }
    boolean hasCountry = dimensions.contains(COUNTRY_DIMENSION);

    // Resolve the base columns each requested metric needs, split by which CTE sources them.
    List<String> metrics = new ArrayList<>();
    Set<String> neededCols = new LinkedHashSet<>();
    for (String metric : requestedMetrics(context)) {
      List<String> cols = baseColumns(metric);
      if (cols == null) {
        log.warn("Unmapped requested metric '{}', skipping in stage-2 projection", metric);
        continue;
      }
      metrics.add(metric);
      neededCols.addAll(cols);
    }
    List<String> mainCols = neededCols.stream().filter(c -> !SUPP_BASE_COLUMNS.contains(c))
        .toList();
    List<String> suppCols = neededCols.stream().filter(SUPP_BASE_COLUMNS::contains).toList();
    boolean hasSupp = !suppLegReportTypes.isEmpty() && !suppCols.isEmpty();

    StringBuilder sb = new StringBuilder();
    sb.append("WITH ")
        .append(legCte("main", correlationId, mainLegReportTypes, dimensions, mainCols));
    if (hasSupp) {
      sb.append(",\n")
          .append(legCte("supp", correlationId, suppLegReportTypes, dimensions, suppCols));
    }
    sb.append(",\n").append(joinedCte(dimensions, mainCols, suppCols, hasCountry, hasSupp));
    return new FusionPlan(dimensions, metrics, sb.toString());
  }

  /**
   * Shared outer tail for both projections: {@code FROM joined}, the dimension {@code GROUP BY},
   * and the temporal {@code ORDER BY}. Ordering by the raw dimension key (the grouped column) is
   * unaffected by whichever alias the projection gives that column.
   */
  private String fromGroupOrder(List<String> dimensions) {
    List<String> plainDims = dimensions.stream().map(this::plain).toList();
    StringBuilder sb = new StringBuilder();
    sb.append("\nFROM joined\n");
    sb.append("GROUP BY ").append(String.join(", ", plainDims)).append("\n");
    List<String> temporalDims = dimensions.stream().filter(TEMPORAL_DIMENSIONS::contains).toList();
    if (!temporalDims.isEmpty()) {
      sb.append("ORDER BY ")
          .append(
              temporalDims.stream().map(d -> quote(d) + " ASC").collect(Collectors.joining(", ")));
    }
    return sb.toString();
  }

  /**
   * The dimensions, projectable metrics and CTE block computed once by {@link #planFusion} and
   * shared by both outer projections.
   */
  private record FusionPlan(List<String> dimensions, List<String> metrics, String cteBlock) {

  }

  /**
   * The ratio base columns (numerators/denominators) the stage-2 query projects <i>only</i> so the
   * JVM can build the grand-total row (summing them, then recomputing each ratio). These are not
   * requested metrics, so the service nulls them out of the response's data rows. Columns that are
   * themselves requested metrics (e.g. {@code impressions} for {@code fillRate}) are excluded —
   * they are already projected as real metrics and must stay.
   */
  public List<String> totalsBaseColumns(List<String> requestedMetrics) {
    Set<String> requested = new LinkedHashSet<>(requestedMetrics);
    Set<String> baseCols = new LinkedHashSet<>();
    for (String metric : requested) {
      Ratio ratio = RATIOS.get(metric);
      if (ratio != null) {
        baseCols.add(ratio.numerator());
        baseCols.add(ratio.denominator());
      }
    }
    baseCols.removeAll(requested);
    return new ArrayList<>(baseCols);
  }

  /**
   * A pre-aggregation CTE over one set of report legs: raw dims + SUM of its base columns.
   */
  private String legCte(String name, String correlationId, List<ReportType> legReportTypes,
      List<String> dimensions, List<String> cols) {
    String reportInList = legReportTypes.stream().map(rt -> "'" + partitionValue(rt) + "'")
        .collect(Collectors.joining(", "));
    List<String> selects = new ArrayList<>();
    for (String dim : dimensions) {
      selects.add(stageCol(dim) + " AS " + quote(dim));
    }
    for (String colName : cols) {
      // The JVM path floor-truncates each leg's revenue/netRevenue to 2 decimals as it builds that
      // leg's DTO, THEN merges legs and rolls up totals by summing those already-floored values
      // (AnalyticsRowDto.toTwoDecimals + AggregateResultsHandler). Floor per staging row here, before
      // this SUM, so a group fed by multiple legs and the grand-total row match the JVM sum-of-floored
      // result rather than the larger floor-of-sum. The *_for* ratio helpers are NOT floored — they
      // stay full precision so the recomputed ratios are unaffected.
      String cell = TWO_DECIMAL_ADDITIVE.contains(colName)
          ? "SUM(" + floorTwoDecimals(stageCol(colName)) + ")"
          : "SUM(" + stageCol(colName) + ")";
      selects.add(cell + " AS " + quote(colName));
    }
    List<String> groupBy = dimensions.stream().map(this::stageCol).toList();
    return name + " AS (\n  SELECT\n    " + String.join(",\n    ", selects)
        + "\n  FROM " + athenaConfig.getServerlessStageTable() + " " + STAGE_ALIAS
        + "\n  WHERE " + STAGE_ALIAS + ".request_id = '" + correlationId + "'"
        + "\n    AND " + STAGE_ALIAS + ".report_type IN (" + reportInList + ")"
        + "\n  GROUP BY " + String.join(", ", groupBy) + "\n)\n";
  }

  /**
   * Applies country naming and stitches the supplementary leg onto the main leg (main-driven LEFT
   * JOIN on the raw dimension key), exposing every dim and base column as a plain column so the
   * outer aggregation is expression-free.
   */
  private String joinedCte(List<String> dimensions, List<String> mainCols, List<String> suppCols,
      boolean hasCountry, boolean hasSupp) {
    List<String> selects = getStrings(dimensions, mainCols, suppCols);

    StringBuilder cte = new StringBuilder();
    cte.append("joined AS (\n  SELECT\n    ").append(String.join(",\n    ", selects))
        .append("\n  FROM main ").append(MAIN_ALIAS).append("\n");
    if (hasSupp) {
      List<String> on = dimensions.stream()
          .map(dim -> alias(MAIN_ALIAS, dim) + " IS NOT DISTINCT FROM " + alias(SUPP_ALIAS, dim))
          .toList();
      cte.append("  LEFT JOIN supp ").append(SUPP_ALIAS).append(" ON ")
          .append(String.join(" AND ", on)).append("\n");
    }
    if (hasCountry) {
      cte.append("  LEFT JOIN ").append(athenaConfig.getCountryLookupTable()).append(" ")
          .append(COUNTRY_LOOKUP_ALIAS).append(" ON ").append(alias(MAIN_ALIAS, COUNTRY_DIMENSION))
          .append(" = ").append(COUNTRY_LOOKUP_ALIAS).append(".code\n");
    }
    cte.append(")\n");
    return cte.toString();
  }

  private @NonNull List<String> getStrings(List<String> dimensions, List<String> mainCols,
      List<String> suppCols) {
    List<String> selects = new ArrayList<>();
    for (String dim : dimensions) {
      if (dim.equals(COUNTRY_DIMENSION)) {
        // CountryNamingHandler: code->name, unknowns bucket into "Others"; the outer GROUP BY
        // re-sums the collapsed rows.
        selects.add("COALESCE(" + COUNTRY_LOOKUP_ALIAS + ".name, '" + OTHERS + "') AS "
            + quote(COUNTRY_DIMENSION));
      } else {
        selects.add(alias(MAIN_ALIAS, dim) + " AS " + quote(dim));
      }
    }
    for (String colName : mainCols) {
      selects.add(alias(MAIN_ALIAS, colName) + " AS " + quote(colName));
    }
    for (String colName : suppCols) {
      selects.add(alias(SUPP_ALIAS, colName) + " AS " + quote(colName));
    }
    return selects;
  }

  /**
   * The metrics to project, keyed off the ORIGINAL request (before BootstrapValuesHandler rewrote
   * the working copy into base columns). This mirrors FormatResultsHandler.processFillEmpty, which
   * null-fills exactly {@code originalQueryParams.getMetrics()}.
   */
  private List<String> requestedMetrics(DataProcessingContext context) {
    List<String> metrics = context.getOriginalQueryParams().getMetrics();
    return metrics == null ? List.of() : new ArrayList<>(new LinkedHashSet<>(metrics));
  }

  /**
   * The base column(s) a requested metric consumes, or null if it maps to no known column/ratio.
   */
  private List<String> baseColumns(String metric) {
    Ratio ratio = RATIOS.get(metric);
    if (ratio != null) {
      return List.of(ratio.numerator(), ratio.denominator());
    }
    if (ADDITIVE_METRICS.contains(metric)) {
      return List.of(metric);
    }
    return null;
  }

  /**
   * Outer-query SQL for one requested metric. Base columns are plain columns of {@code joined} (the
   * main/supp source split already happened there), so this only re-aggregates and formats.
   */
  private String metricExpression(String metric) {
    Ratio ratio = RATIOS.get(metric);
    if (ratio != null) {
      // num * scale / max(den,1), floor-truncated to 2 decimals.
      String num = "SUM(" + plain(ratio.numerator()) + ")";
      String den = "SUM(" + plain(ratio.denominator()) + ")";
      String safeDen = "(CASE WHEN " + den + " = 0 THEN 1 ELSE " + den + " END)";
      String value = floorTwoDecimals(num + " * " + ratio.scale() + ".0 / " + safeDen);
      return "COALESCE(" + value + ", 0)";
    }
    // Additive metrics. Those the JVM path floor-truncates to 2 decimals (AnalyticsRowDto
    // .toTwoDecimals) get the same treatment; integer counts and non-floored metrics stay
    // full precision as a bare SUM.
    String sum = "SUM(" + plain(metric) + ")";
    if (TWO_DECIMAL_ADDITIVE.contains(metric)) {
      return "COALESCE(" + floorTwoDecimals(sum) + ", 0)";
    }
    return "COALESCE(" + sum + ", 0)";
  }

  /**
   * Floor-truncates {@code expr} to two decimals, matching {@code AnalyticsRowDto.toTwoDecimals}.
   * The inner {@code ROUND(..., 6)} strips sub-cent floating-point noise before the {@code FLOOR}:
   * Athena's {@code SUM} aggregation order differs from the JVM's, which can leave a value a hair
   * below a cent boundary (e.g. 57.9999999 vs 58.0) and truncate one cent low without this guard.
   */
  private static String floorTwoDecimals(String expr) {
    return "FLOOR(ROUND((" + expr + ") * 100, 6)) / 100";
  }

  /**
   * Staging-table-qualified, quoted column reference (used inside the leg CTEs).
   */
  private String stageCol(String name) {
    return STAGE_ALIAS + "." + quote(name);
  }

  /**
   * {@code <alias>."name"} — a quoted column reference against a named CTE alias.
   */
  private String alias(String tableAlias, String name) {
    return tableAlias + "." + quote(name);
  }

  /**
   * Unqualified quoted column reference (preserves camelCase against Glue).
   */
  private String plain(String name) {
    return quote(name);
  }

  private String quote(String identifier) {
    return "\"" + identifier + "\"";
  }
}

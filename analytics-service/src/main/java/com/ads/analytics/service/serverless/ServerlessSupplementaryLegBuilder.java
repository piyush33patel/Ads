package com.ads.analytics.service.serverless;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.model.metric.pageview.PageViewMetric;
import com.ads.analytics.model.metric.pageview.PageViewNetPageRpmMetric;
import com.ads.analytics.model.metric.pageview.PageViewPageDensityMetric;
import com.ads.analytics.model.metric.pageview.PageViewPageRpmMetric;
import com.ads.analytics.model.metric.prebidinsights.ExtrapolatedAdRequestMetric;
import com.ads.analytics.model.metric.prebidinsights.ZerothAdRequestMetric;
import com.ads.analytics.model.metric.session.SessionMetric;
import com.ads.analytics.model.metric.session.SessionNetRpsMetric;
import com.ads.analytics.model.metric.session.SessionRpsMetric;
import com.ads.analytics.service.impl.PageViewReportingService;
import com.ads.analytics.service.impl.PrebidInsightsReportingService;
import com.ads.analytics.service.impl.ReplicatedSessionReportingService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.util.DateUtil;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Builds the serverless stage-1 supplementary legs (page-view / session / ad-request) — the SQL
 * equivalents of the legacy {@code Append*MetricsHandler}s. Each leg is one
 * {@code getFetchStatement} SELECT; {@link ServerlessAnalyticsService} UNLOADs it and
 * {@code ServerlessQueryAssembler} joins its metrics back onto the main set.
 *
 * <p>The per-leg metric selection and the {@code QueryParams} shape (formatted dates, raw filters,
 * {@code dates} only for the page-view leg) mirror the three handlers exactly, so the fetched
 * columns match legacy. Which legs run is driven by the {@code HAS_*} context flags
 * {@code BootstrapValuesHandler} sets.
 */
@Component
public class ServerlessSupplementaryLegBuilder {

  /**
   * One supplementary leg: the staging {@link ReportType} partition and the SELECT to UNLOAD.
   */
  public record SupplementaryLeg(ReportType reportType, String sql) {

  }

  private final PageViewMetric pageViewMetric;
  private final PageViewPageRpmMetric pageViewPageRpmMetric;
  private final PageViewNetPageRpmMetric pageViewNetPageRpmMetric;
  private final PageViewPageDensityMetric pageViewPageDensityMetric;
  private final SessionMetric sessionMetric;
  private final SessionRpsMetric sessionRpsMetric;
  private final SessionNetRpsMetric sessionNetRpsMetric;
  private final ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric;
  private final ZerothAdRequestMetric zerothAdRequestMetric;

  private final PageViewReportingService pageViewReportingService;
  private final ReplicatedSessionReportingService sessionReportingService;
  private final PrebidInsightsReportingService prebidInsightsReportingService;

  public ServerlessSupplementaryLegBuilder(PageViewMetric pageViewMetric,
      PageViewPageRpmMetric pageViewPageRpmMetric,
      PageViewNetPageRpmMetric pageViewNetPageRpmMetric,
      PageViewPageDensityMetric pageViewPageDensityMetric, SessionMetric sessionMetric,
      SessionRpsMetric sessionRpsMetric, SessionNetRpsMetric sessionNetRpsMetric,
      ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric,
      ZerothAdRequestMetric zerothAdRequestMetric,
      PageViewReportingService pageViewReportingService,
      ReplicatedSessionReportingService sessionReportingService,
      PrebidInsightsReportingService prebidInsightsReportingService) {
    this.pageViewMetric = pageViewMetric;
    this.pageViewPageRpmMetric = pageViewPageRpmMetric;
    this.pageViewNetPageRpmMetric = pageViewNetPageRpmMetric;
    this.pageViewPageDensityMetric = pageViewPageDensityMetric;
    this.sessionMetric = sessionMetric;
    this.sessionRpsMetric = sessionRpsMetric;
    this.sessionNetRpsMetric = sessionNetRpsMetric;
    this.extrapolatedAdRequestMetric = extrapolatedAdRequestMetric;
    this.zerothAdRequestMetric = zerothAdRequestMetric;
    this.pageViewReportingService = pageViewReportingService;
    this.sessionReportingService = sessionReportingService;
    this.prebidInsightsReportingService = prebidInsightsReportingService;
  }

  /**
   * Returns the supplementary legs the request needs (possibly empty).
   */
  public List<SupplementaryLeg> build(DataProcessingContext context) {
    List<SupplementaryLeg> legs = new ArrayList<>();
    List<WrapperDto> domains = context.getDomainsPermitted();
    QueryParams contextParams = context.getQueryParams();

    // PAGE_VIEW leg — mirrors AppendPageMetricsHandler.
    boolean hasPageViews = flag(context, DataProcessingContext.HAS_PAGE_VIEWS_METRIC);
    boolean hasPageRpm = flag(context, DataProcessingContext.HAS_PAGE_RPM_METRIC);
    boolean hasNetPageRpm = flag(context, DataProcessingContext.HAS_NET_PAGE_RPM_METRIC);
    boolean hasPageDensity = flag(context, DataProcessingContext.HAS_PAGE_DENSITY_METRIC);
    if (hasPageViews || hasPageRpm || hasNetPageRpm || hasPageDensity) {
      List<String> metrics = new ArrayList<>();
      if (hasPageViews) {
        metrics.add(pageViewMetric.getLabel());
      }
      if (hasPageRpm) {
        metrics.add(pageViewPageRpmMetric.getLabel());
      }
      if (hasNetPageRpm) {
        metrics.add(pageViewNetPageRpmMetric.getLabel());
      }
      if (hasPageDensity) {
        metrics.add(pageViewPageDensityMetric.getLabel());
      }
      QueryParams qp = baseParams(contextParams, metrics).dates(formatDates(contextParams)).build();
      legs.add(new SupplementaryLeg(ReportType.PAGE_VIEW,
          pageViewReportingService.getFetchStatement(domains, qp)));
    }

    // SESSION leg — mirrors AppendSessionMetricsHandler (no dates lookup, range only).
    boolean hasSessions = flag(context, DataProcessingContext.HAS_SESSION_METRIC);
    boolean hasRps = flag(context, DataProcessingContext.HAS_RPS_METRIC);
    boolean hasNetRps = flag(context, DataProcessingContext.HAS_NET_RPS_METRIC);
    if (hasSessions || hasRps || hasNetRps) {
      List<String> metrics = new ArrayList<>();
      if (hasSessions) {
        metrics.add(sessionMetric.getLabel());
      }
      if (hasNetRps) {
        metrics.add(sessionNetRpsMetric.getLabel());
      }
      if (hasRps) {
        metrics.add(sessionRpsMetric.getLabel());
      }
      QueryParams qp = baseParams(contextParams, metrics).build();
      legs.add(new SupplementaryLeg(ReportType.SESSION,
          sessionReportingService.getFetchStatement(domains, qp)));
    }

    // AD_REQUEST leg — mirrors AdRequestMetricsHandler (extrapolated always; zeroth for refreshRate).
    boolean hasAdRequests =
        flag(context,
            DataProcessingContext.HAS_EXTRAPOLATED_AD_REQUEST_METRIC_IN_NON_PREBID_INSIGHTS);
    boolean hasFillRate = flag(context, DataProcessingContext.HAS_FILL_RATE_METRIC);
    boolean hasRefreshRate = flag(context, DataProcessingContext.HAS_REFRESH_RATE_METRIC);
    if (hasAdRequests || hasFillRate || hasRefreshRate) {
      List<String> metrics = new ArrayList<>();
      metrics.add(extrapolatedAdRequestMetric.getLabel());
      if (hasRefreshRate) {
        metrics.add(zerothAdRequestMetric.getLabel());
      }
      QueryParams qp = baseParams(contextParams, metrics).build();
      legs.add(new SupplementaryLeg(ReportType.AD_REQUEST,
          prebidInsightsReportingService.getFetchStatement(domains, qp)));
    }

    return legs;
  }

  /**
   * Shared supplementary {@code QueryParams} shape (formatted range, request dims, raw filters).
   */
  private QueryParams.QueryParamsBuilder baseParams(QueryParams contextParams,
      List<String> metrics) {
    return QueryParams.builder()
        .dateFrom(DateUtil.formatDateToString(contextParams.getDateFrom(), DateFormat.DEFAULT))
        .dateTo(DateUtil.formatDateToString(contextParams.getDateTo(), DateFormat.DEFAULT))
        .dimensions(contextParams.getDimensions())
        .metrics(metrics)
        .filters(contextParams.getRawFilters());
  }

  private List<String> formatDates(QueryParams contextParams) {
    return contextParams.getDates() != null
        ? contextParams.getDates().stream()
          .map(d -> DateUtil.formatDateToString(d, DateFormat.DEFAULT)).toList()
        : null;
  }

  private boolean flag(DataProcessingContext context, String key) {
    return (boolean) context.getExtra(key, false);
  }
}

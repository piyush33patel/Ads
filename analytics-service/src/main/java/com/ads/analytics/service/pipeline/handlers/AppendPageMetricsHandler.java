package com.ads.analytics.service.pipeline.handlers;

import static com.ads.analytics.constant.GenericConstants.PAGE_VIEW_REPORTING;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.model.metric.pageview.PageViewMetric;
import com.ads.analytics.model.metric.pageview.PageViewNetPageRpmMetric;
import com.ads.analytics.model.metric.pageview.PageViewPageDensityMetric;
import com.ads.analytics.model.metric.pageview.PageViewPageRpmMetric;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import com.ads.analytics.util.AnalyticsUtil;
import com.ads.analytics.util.DateUtil;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class AppendPageMetricsHandler implements DataProcessingHandler {

  private final PageViewMetric pageViewMetric;
  private final PageViewPageRpmMetric pageViewPageRpmMetric;
  private final PageViewNetPageRpmMetric pageViewNetPageRpmMetric;
  private final PageViewPageDensityMetric pageViewPageDensityMetric;
  private final IReportingService pageViewReportingService;
  private final AnalyticsUtil analyticsUtil;

  public AppendPageMetricsHandler(
      PageViewMetric pageViewMetric, PageViewPageRpmMetric pageViewPageRpmMetric,
      PageViewNetPageRpmMetric pageViewNetPageRpmMetric,
      PageViewPageDensityMetric pageViewPageDensityMetric,
      @Qualifier(PAGE_VIEW_REPORTING) IReportingService pageViewReportingService,
      AnalyticsUtil analyticsUtil) {
    this.pageViewMetric = pageViewMetric;
    this.pageViewPageRpmMetric = pageViewPageRpmMetric;
    this.pageViewNetPageRpmMetric = pageViewNetPageRpmMetric;
    this.pageViewPageDensityMetric = pageViewPageDensityMetric;
    this.pageViewReportingService = pageViewReportingService;
    this.analyticsUtil = analyticsUtil;
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> currentRows = context.getRows();
    if (currentRows == null || currentRows.isEmpty()) {
      return;
    }

    boolean hasPageRpm = (Boolean) context.getExtra(DataProcessingContext.HAS_PAGE_RPM_METRIC,
        false);
    boolean hasNetPageRpm = (Boolean) context.getExtra(
        DataProcessingContext.HAS_NET_PAGE_RPM_METRIC,
        false);
    boolean hasPageViews = (Boolean) context.getExtra(DataProcessingContext.HAS_PAGE_VIEWS_METRIC,
        false);
    boolean hasPageDensity = (Boolean) context.getExtra(
        DataProcessingContext.HAS_PAGE_DENSITY_METRIC,
        false);

    if (!hasPageViews && !hasPageRpm && !hasPageDensity && !hasNetPageRpm) {
      return;
    }

    QueryParams contextParams = context.getQueryParams();
    QueryParams queryParams = QueryParams.builder()
        .dateFrom(DateUtil.formatDateToString(contextParams.getDateFrom(), DateFormat.DEFAULT))
        .dateTo(DateUtil.formatDateToString(contextParams.getDateTo(), DateFormat.DEFAULT))
        .dates(contextParams.getDates() != null
            ? contextParams.getDates().stream()
                .map(d -> DateUtil.formatDateToString(d, DateFormat.DEFAULT)).toList()
            : null)
        .dimensions(contextParams.getDimensions())
        .metrics(new ArrayList<>())
        .filters(contextParams.getRawFilters())
        .build();

    if (hasPageViews) {
      queryParams.getMetrics().add(pageViewMetric.getLabel());
    }
    if (hasPageRpm) {
      queryParams.getMetrics().add(pageViewPageRpmMetric.getLabel());
    }
    if (hasNetPageRpm) {
      queryParams.getMetrics().add(pageViewNetPageRpmMetric.getLabel());
    }
    if (hasPageDensity) {
      queryParams.getMetrics().add(pageViewPageDensityMetric.getLabel());
    }

    ReportFetchResult fetchResult = pageViewReportingService.fetchReport(
        context.getDomainsPermitted(), queryParams);
    analyticsUtil.addAttribute(currentRows, fetchResult.rows());
    context.addQueryExecutionId(ReportType.PAGE_VIEW.name(), fetchResult.queryExecutionId());

  }
}
package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.model.metric.prebidinsights.ExtrapolatedAdRequestMetric;
import com.ads.analytics.model.metric.prebidinsights.ZerothAdRequestMetric;
import com.ads.analytics.service.impl.PrebidInsightsReportingService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import com.ads.analytics.util.AnalyticsUtil;
import com.ads.analytics.util.DateUtil;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AdRequestMetricsHandler implements DataProcessingHandler {

  private final ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric;
  private final ZerothAdRequestMetric zerothAdRequestMetric;
  private final PrebidInsightsReportingService prebidInsightsReportingService;
  private final AnalyticsUtil analyticsUtil;

  public AdRequestMetricsHandler(ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric,
      ZerothAdRequestMetric zerothAdRequestMetric,
      PrebidInsightsReportingService prebidInsightsReportingService, AnalyticsUtil analyticsUtil) {
    this.extrapolatedAdRequestMetric = extrapolatedAdRequestMetric;
    this.zerothAdRequestMetric = zerothAdRequestMetric;
    this.prebidInsightsReportingService = prebidInsightsReportingService;
    this.analyticsUtil = analyticsUtil;
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> currentRows = context.getRows();
    if (currentRows == null || currentRows.isEmpty()) {
      return;
    }

    boolean hasAdRequests = (Boolean) context.getExtra(
        DataProcessingContext.HAS_EXTRAPOLATED_AD_REQUEST_METRIC_IN_NON_PREBID_INSIGHTS, false);
    boolean hasFillRate = (Boolean) context.getExtra(DataProcessingContext.HAS_FILL_RATE_METRIC,
        false);
    boolean hasRefreshRate = (Boolean) context.getExtra(
        DataProcessingContext.HAS_REFRESH_RATE_METRIC, false);

    if (!hasAdRequests && !hasFillRate && !hasRefreshRate) {
      // Hence, this handler gets skipped in case of prebid_insights
      return;
    }

    QueryParams contextParams = context.getQueryParams();
    QueryParams queryParams = QueryParams.builder()
        .dateFrom(DateUtil.formatDateToString(contextParams.getDateFrom(), DateFormat.DEFAULT))
        .dateTo(DateUtil.formatDateToString(contextParams.getDateTo(), DateFormat.DEFAULT))
        .dimensions(contextParams.getDimensions())
        .metrics(new ArrayList<>())
        .filters(contextParams.getRawFilters())
        .build();

    queryParams.getMetrics().add(extrapolatedAdRequestMetric.getLabel());
    if(hasRefreshRate) {
      queryParams.getMetrics().add(zerothAdRequestMetric.getLabel());
    }

    ReportFetchResult fetchResult = prebidInsightsReportingService.fetchReport(
        context.getDomainsPermitted(), queryParams);
    analyticsUtil.addAttribute(currentRows, fetchResult.rows());
    context.addQueryExecutionId(ReportType.AD_REQUEST.name(), fetchResult.queryExecutionId());
  }
}
package com.ads.analytics.service.pipeline.handlers;

import static com.ads.analytics.constant.GenericConstants.REPLICATED_SESSION_REPORTING;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.model.metric.session.SessionMetric;
import com.ads.analytics.model.metric.session.SessionNetRpsMetric;
import com.ads.analytics.model.metric.session.SessionRpsMetric;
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
public class AppendSessionMetricsHandler implements DataProcessingHandler {

  private final SessionMetric sessionMetric;
  private final SessionRpsMetric sessionRpsMetric;
  private final SessionNetRpsMetric sessionNetRpsMetric;
  private final IReportingService sessionReportingService;
  private final AnalyticsUtil analyticsUtil;

  public AppendSessionMetricsHandler(SessionMetric sessionMetric, SessionRpsMetric sessionRpsMetric,
      SessionNetRpsMetric sessionNetRpsMetric, AnalyticsUtil analyticsUtil,
      @Qualifier(REPLICATED_SESSION_REPORTING) IReportingService sessionReportingService) {
    this.sessionMetric = sessionMetric;
    this.sessionRpsMetric = sessionRpsMetric;
    this.sessionNetRpsMetric = sessionNetRpsMetric;
    this.sessionReportingService = sessionReportingService;
    this.analyticsUtil = analyticsUtil;
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> currentRows = context.getRows();
    if (currentRows == null || currentRows.isEmpty()) {
      return;
    }

    boolean hasSessions = (Boolean) context.getExtra(DataProcessingContext.HAS_SESSION_METRIC,
        false);
    boolean hasNetRps = (Boolean) context.getExtra(DataProcessingContext.HAS_NET_RPS_METRIC, false);
    boolean hasRps = (Boolean) context.getExtra(DataProcessingContext.HAS_RPS_METRIC, false);

    if (!hasSessions && !hasNetRps && !hasRps) {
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

    if (hasSessions) {
      queryParams.getMetrics().add(sessionMetric.getLabel());
    }
    if (hasNetRps) {
      queryParams.getMetrics().add(sessionNetRpsMetric.getLabel());
    }
    if (hasRps) {
      queryParams.getMetrics().add(sessionRpsMetric.getLabel());
    }

    ReportFetchResult fetchResult = sessionReportingService.fetchReport(
        context.getDomainsPermitted(), queryParams);
    analyticsUtil.addAttribute(currentRows, fetchResult.rows());
    context.addQueryExecutionId(ReportType.SESSION.name(), fetchResult.queryExecutionId());

  }
}
package com.ads.analytics.service.impl;

import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingPipeline;
import com.ads.analytics.service.pipeline.handlers.AccessValidatorHandler;
import com.ads.analytics.service.pipeline.handlers.AdRequestMetricsHandler;
import com.ads.analytics.service.pipeline.handlers.AggregateResultsHandler;
import com.ads.analytics.service.pipeline.handlers.AppendPageMetricsHandler;
import com.ads.analytics.service.pipeline.handlers.AppendSessionMetricsHandler;
import com.ads.analytics.service.pipeline.handlers.BootstrapValuesHandler;
import com.ads.analytics.service.pipeline.handlers.CountryNamingHandler;
import com.ads.analytics.service.pipeline.handlers.FetchReportsHandler;
import com.ads.analytics.service.pipeline.handlers.FormatResultsHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AnalyticsService {

  private final AccessValidatorHandler accessValidatorHandler;
  private final BootstrapValuesHandler bootstrapValuesHandler;
  private final FetchReportsHandler fetchReportsHandler;
  private final CountryNamingHandler countryNamingHandler;
  private final AppendPageMetricsHandler appendPageMetricsHandler;
  private final AppendSessionMetricsHandler appendSessionMetricsHandler;
  private final AdRequestMetricsHandler adRequestMetricsHandler;
  private final AggregateResultsHandler aggregateResultsHandler;
  private final FormatResultsHandler formatResultsHandler;

  public AnalyticsService(AccessValidatorHandler accessValidatorHandler,
      BootstrapValuesHandler bootstrapValuesHandler,
      FetchReportsHandler fetchReportsHandler, CountryNamingHandler countryNamingHandler,
      AppendPageMetricsHandler appendPageMetricsHandler,
      AppendSessionMetricsHandler appendSessionMetricsHandler,
      AdRequestMetricsHandler adRequestMetricsHandler,
      AggregateResultsHandler aggregateResultsHandler,
      FormatResultsHandler formatResultsHandler) {
    this.accessValidatorHandler = accessValidatorHandler;
    this.bootstrapValuesHandler = bootstrapValuesHandler;
    this.fetchReportsHandler = fetchReportsHandler;
    this.countryNamingHandler = countryNamingHandler;
    this.appendPageMetricsHandler = appendPageMetricsHandler;
    this.appendSessionMetricsHandler = appendSessionMetricsHandler;
    this.adRequestMetricsHandler = adRequestMetricsHandler;
    this.aggregateResultsHandler = aggregateResultsHandler;
    this.formatResultsHandler = formatResultsHandler;
  }

  public AnalyticsResponseDto getResults(String requestEmail, Boolean isAdmin, String pathEmail,
      QueryParams queryParams) {

    DataProcessingPipeline pipeline = new DataProcessingPipeline()
        .addHandler(accessValidatorHandler)
        .addHandler(bootstrapValuesHandler)
        .addHandler(fetchReportsHandler)
        .addHandler(appendPageMetricsHandler)
        .addHandler(appendSessionMetricsHandler)
        .addHandler(adRequestMetricsHandler)
        .addHandler(countryNamingHandler)
        .addHandler(aggregateResultsHandler)
        .addHandler(formatResultsHandler);

    DataProcessingContext context = new DataProcessingContext(requestEmail, isAdmin, pathEmail,
        queryParams);
    pipeline.execute(context);

    AnalyticsResponseDto response = new AnalyticsResponseDto(context.getRows(), context.getAggregatedRow());
    response.setQueryExecutionIds(context.getQueryExecutionIds());
    return response;
  }
}
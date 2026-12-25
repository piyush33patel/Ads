package com.ads.analytics.service;

import static com.ads.analytics.constant.GenericConstants.ADX_REPORTING;
import static com.ads.analytics.constant.GenericConstants.APS_REPORTING;
import static com.ads.analytics.constant.GenericConstants.OPEN_BIDDING_REPORTING;
import static com.ads.analytics.constant.GenericConstants.PREBID_INSIGHTS_REPORTING;
import static com.ads.analytics.constant.GenericConstants.PREBID_REPORTING;
import static com.ads.analytics.constant.GenericConstants.TOTAL_IMPRESSIONS_REPORTING;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.CompositeFetchResult;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.util.AnalyticsUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ReportComposite {

  private final IReportingService prebidReporting;
  private final IReportingService adxReporting;
  private final IReportingService apsReporting;
  private final IReportingService obReporting;
  private final IReportingService prebidInsightsReporting;
  private final IReportingService totalImpressionReporting;
  private final AnalyticsUtil util;

  public ReportComposite(@Qualifier(PREBID_REPORTING) IReportingService prebidReporting,
      @Qualifier(ADX_REPORTING) IReportingService adxReporting,
      @Qualifier(APS_REPORTING) IReportingService apsReporting,
      @Qualifier(OPEN_BIDDING_REPORTING) IReportingService obReporting,
      @Qualifier(PREBID_INSIGHTS_REPORTING) IReportingService prebidInsightsReporting,
      @Qualifier(TOTAL_IMPRESSIONS_REPORTING) IReportingService totalImpressionReporting,
      AnalyticsUtil util) {
    this.prebidReporting = prebidReporting;
    this.adxReporting = adxReporting;
    this.apsReporting = apsReporting;
    this.obReporting = obReporting;
    this.prebidInsightsReporting = prebidInsightsReporting;
    this.totalImpressionReporting = totalImpressionReporting;
    this.util = util;
  }

  public CompositeFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    List<AnalyticsRowDto> result = new ArrayList<>();
    Map<String, String> executionIds = new LinkedHashMap<>();
    log.info("Composite reports are={}", queryParams.getReports());
    if (queryParams.getReports().contains(ReportType.PREBID)) {
      log.info("Composite Prebid reporting is getting fetched");
      ReportFetchResult fetchResult = prebidReporting.fetchReport(domains, queryParams);
      result = util.fuseReports(result, fetchResult.rows());
      executionIds.put(ReportType.PREBID.name(), fetchResult.queryExecutionId());
    }
    if (queryParams.getReports().contains(ReportType.ADX)) {
      log.info("Composite Adx reporting is getting fetched");
      ReportFetchResult fetchResult = adxReporting.fetchReport(domains, queryParams);
      result = util.fuseReports(result, fetchResult.rows());
      executionIds.put(ReportType.ADX.name(), fetchResult.queryExecutionId());
    }
    if (queryParams.getReports().contains(ReportType.APS)) {
      log.info("Composite Aps reporting is getting fetched");
      ReportFetchResult fetchResult = apsReporting.fetchReport(domains, queryParams);
      result = util.fuseReports(result, fetchResult.rows());
      executionIds.put(ReportType.APS.name(), fetchResult.queryExecutionId());
    }
    if (queryParams.getReports().contains(ReportType.OPEN_BIDDING)) {
      log.info("Composite Open Bidding reporting is getting fetched");
      ReportFetchResult fetchResult = obReporting.fetchReport(domains, queryParams);
      result = util.fuseReports(result, fetchResult.rows());
      executionIds.put(ReportType.OPEN_BIDDING.name(), fetchResult.queryExecutionId());
    }
    if (queryParams.getReports().contains(ReportType.PREBID_INSIGHTS)) {
      log.info("Composite Prebid Insights reporting is getting fetched");
      ReportFetchResult fetchResult = prebidInsightsReporting.fetchReport(domains, queryParams);
      result = util.fuseReports(result, fetchResult.rows());
      executionIds.put(ReportType.PREBID_INSIGHTS.name(), fetchResult.queryExecutionId());
    }
    if (queryParams.getReports().contains(ReportType.TOTAL_IMPRESSIONS)) {
      log.info("Composite Total Impressions reporting is getting fetched");
      ReportFetchResult fetchResult = totalImpressionReporting.fetchReport(domains, queryParams);
      result = util.fuseReports(result, fetchResult.rows());
      executionIds.put(ReportType.TOTAL_IMPRESSIONS.name(), fetchResult.queryExecutionId());
    }
    return new CompositeFetchResult(result, executionIds);
  }
}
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
import com.ads.analytics.exception.TooManyRowsException;
import com.ads.analytics.util.AnalyticsUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ReportCompositeAsync {

  private final IReportingService prebidReporting;
  private final IReportingService adxReporting;
  private final IReportingService apsReporting;
  private final IReportingService obReporting;
  private final IReportingService prebidInsightsReporting;
  private final IReportingService totalImpressionReporting;
  private final AnalyticsUtil util;
  private final Executor reportingExecutor;

  public ReportCompositeAsync(
      @Qualifier("applicationTaskExecutor") Executor reportingExecutor,
      @Qualifier(PREBID_REPORTING) IReportingService prebidReporting,
      @Qualifier(ADX_REPORTING) IReportingService adxReporting,
      @Qualifier(APS_REPORTING) IReportingService apsReporting,
      @Qualifier(OPEN_BIDDING_REPORTING) IReportingService obReporting,
      @Qualifier(PREBID_INSIGHTS_REPORTING) IReportingService prebidInsightsReporting,
      @Qualifier(TOTAL_IMPRESSIONS_REPORTING) IReportingService totalImpressionReporting,
      AnalyticsUtil util) {
    this.reportingExecutor = reportingExecutor;
    this.prebidReporting = prebidReporting;
    this.adxReporting = adxReporting;
    this.apsReporting = apsReporting;
    this.obReporting = obReporting;
    this.prebidInsightsReporting = prebidInsightsReporting;
    this.totalImpressionReporting = totalImpressionReporting;
    this.util = util;
  }

  public CompletableFuture<CompositeFetchResult> fetchReportAsync(
      List<WrapperDto> domains, QueryParams queryParams) {
    List<CompletableFuture<ReportFetchResult>> reportFutures = new ArrayList<>();
    Map<Integer, String> indexToReportType = new LinkedHashMap<>();
    int index = 0;

    if (queryParams.getReports().contains(ReportType.PREBID)) {
      indexToReportType.put(index++, ReportType.PREBID.name());
      reportFutures.add(
          fetchAsync("Prebid", () -> prebidReporting.fetchReport(domains, queryParams)));
    }
    if (queryParams.getReports().contains(ReportType.ADX)) {
      indexToReportType.put(index++, ReportType.ADX.name());
      reportFutures.add(fetchAsync("Adx", () -> adxReporting.fetchReport(domains, queryParams)));
    }
    if (queryParams.getReports().contains(ReportType.APS)) {
      indexToReportType.put(index++, ReportType.APS.name());
      reportFutures.add(fetchAsync("Aps", () -> apsReporting.fetchReport(domains, queryParams)));
    }
    if (queryParams.getReports().contains(ReportType.OPEN_BIDDING)) {
      indexToReportType.put(index++, ReportType.OPEN_BIDDING.name());
      reportFutures.add(
          fetchAsync("Open Bidding", () -> obReporting.fetchReport(domains, queryParams)));
    }
    if (queryParams.getReports().contains(ReportType.PREBID_INSIGHTS)) {
      indexToReportType.put(index++, ReportType.PREBID_INSIGHTS.name());
      reportFutures.add(fetchAsync("Prebid Insights",
          () -> prebidInsightsReporting.fetchReport(domains, queryParams)));
    }
    if (queryParams.getReports().contains(ReportType.TOTAL_IMPRESSIONS)) {
      indexToReportType.put(index++, ReportType.TOTAL_IMPRESSIONS.name());
      reportFutures.add(fetchAsync("Total Impressions",
          () -> totalImpressionReporting.fetchReport(domains, queryParams)));
    }

    if (reportFutures.isEmpty()) {
      return CompletableFuture.completedFuture(
          new CompositeFetchResult(Collections.emptyList(), Collections.emptyMap()));
    }

    CompletableFuture<?>[] futuresArray = reportFutures.toArray(new CompletableFuture[0]);
    return CompletableFuture.allOf(futuresArray)
        .thenApply(ignored -> mergeReports(reportFutures, indexToReportType));
  }

  private CompletableFuture<ReportFetchResult> fetchAsync(String reportName,
      Supplier<ReportFetchResult> supplier) {
    return CompletableFuture.supplyAsync(() -> {
      log.info("Async {} reporting fetch started", reportName);
      return supplier.get();
    }, reportingExecutor).exceptionally(throwable -> {
      // A row-cap breach is a client-actionable signal that must reach the
      // controller (and the frontend) instead of being hidden as empty data, so
      // re-throw it. supplyAsync wraps the supplier's exception in a
      // CompletionException, hence the unwrap. Every other per-report failure
      // stays swallowed so one failing report doesn't sink the whole composite.
      Throwable cause = throwable instanceof CompletionException && throwable.getCause() != null
          ? throwable.getCause() : throwable;
      if (cause instanceof TooManyRowsException tooManyRows) {
        throw tooManyRows;
      }
      log.error("Async {} reporting fetch failed", reportName, throwable);
      return new ReportFetchResult(Collections.emptyList(), null);
    });
  }

  private CompositeFetchResult mergeReports(
      List<CompletableFuture<ReportFetchResult>> reportFutures,
      Map<Integer, String> indexToReportType) {
    List<AnalyticsRowDto> merged = new ArrayList<>();
    Map<String, String> executionIds = new ConcurrentHashMap<>();
    for (int i = 0; i < reportFutures.size(); i++) {
      ReportFetchResult fetchResult = reportFutures.get(i).join();
      merged = util.fuseReports(merged, fetchResult.rows());
      if (fetchResult.queryExecutionId() != null) {
        executionIds.put(indexToReportType.get(i), fetchResult.queryExecutionId());
      }
    }
    return new CompositeFetchResult(merged, executionIds);
  }
}


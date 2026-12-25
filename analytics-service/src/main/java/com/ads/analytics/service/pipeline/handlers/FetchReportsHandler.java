package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.dto.CompositeFetchResult;
import com.ads.analytics.service.ReportComposite;
import com.ads.analytics.service.ReportCompositeAsync;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FetchReportsHandler implements DataProcessingHandler {

  private final ReportComposite reportComposite;
  private final ReportCompositeAsync reportCompositeAsync;
  // true for async/parallel or false for sync/sequential.
  private static final boolean ASYNC_ENABLED = true;

  public FetchReportsHandler(ReportComposite reportComposite,
      ReportCompositeAsync reportCompositeAsync) {
    this.reportComposite = reportComposite;
    this.reportCompositeAsync = reportCompositeAsync;
  }

  @Override
  public void handle(DataProcessingContext context) {
    CompositeFetchResult fetchResult;
    if (ASYNC_ENABLED) {
      log.info("Fetching reports asynchronously");
      fetchResult = reportCompositeAsync.fetchReportAsync(context.getDomainsPermitted(),
          context.getQueryParams()).join();
    } else {
      log.info("Fetching reports synchronously");
      fetchResult = reportComposite.fetchReport(context.getDomainsPermitted(),
          context.getQueryParams());
    }
    context.setRows(fetchResult.rows());
    fetchResult.queryExecutionIds().forEach(context::addQueryExecutionId);
  }
}

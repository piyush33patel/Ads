package com.ads.analytics.service;

import com.ads.analytics.constant.CachePrefix;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingPipeline;
import com.ads.analytics.service.pipeline.handlers.AccessValidatorHandler;
import com.ads.analytics.service.pipeline.handlers.AppendSaasFeeHandler;
import com.ads.analytics.service.pipeline.handlers.BootstrapValuesHandler;
import com.ads.analytics.service.pipeline.handlers.FormatResultsHandler;
import com.ads.analytics.service.pipeline.handlers.PaymentsFetchReportsHandler;
import com.ads.analytics.service.pipeline.handlers.PaymentsInclusionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentsService {

  private final AccessValidatorHandler accessValidatorHandler;
  private final BootstrapValuesHandler bootstrapValuesHandler;
  private final PaymentsFetchReportsHandler paymentsFetchReportsHandler;
  private final PaymentsInclusionHandler paymentsInclusionHandler;
  private final AppendSaasFeeHandler appendSaasFeeHandler;
  private final FormatResultsHandler formatResultsHandler;

  public PaymentsService(AccessValidatorHandler accessValidatorHandler,
      BootstrapValuesHandler bootstrapValuesHandler,
      PaymentsFetchReportsHandler paymentsFetchReportsHandler,
      PaymentsInclusionHandler paymentsInclusionHandler, AppendSaasFeeHandler appendSaasFeeHandler,
      FormatResultsHandler formatResultsHandler) {
    this.accessValidatorHandler = accessValidatorHandler;
    this.bootstrapValuesHandler = bootstrapValuesHandler;
    this.paymentsFetchReportsHandler = paymentsFetchReportsHandler;
    this.paymentsInclusionHandler = paymentsInclusionHandler;
    this.appendSaasFeeHandler = appendSaasFeeHandler;
    this.formatResultsHandler = formatResultsHandler;
  }

  public AnalyticsResponseDto getResults(String requestEmail, Boolean isAdmin, String pathEmail,
      QueryParams queryParams) {
    log.info("Triggering payments pipeline for {}", queryParams);

    DataProcessingPipeline pipeline = new DataProcessingPipeline()
        .addHandler(accessValidatorHandler)
        .addHandler(bootstrapValuesHandler)
        .addHandler(paymentsFetchReportsHandler)
        .addHandler(paymentsInclusionHandler)
        .addHandler(appendSaasFeeHandler)
        .addHandler(formatResultsHandler);

    DataProcessingContext context = new DataProcessingContext(requestEmail, isAdmin,
        pathEmail, queryParams);
    setCacheKey(context, pathEmail, queryParams.getDateFrom().toString(),
        queryParams.getDateTo().toString());
    pipeline.execute(context);
    return new AnalyticsResponseDto(context.getRows());
  }

  private void setCacheKey(DataProcessingContext context, String pathEmail, String dateFrom,
      String dateTo) {
    context.putExtra(DataProcessingContext.PAYMENTS_CONTEXT_CACHE_KEY,
        CachePrefix.PAYMENTS(pathEmail, dateFrom, dateTo));
  }

}
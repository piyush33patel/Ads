package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.CompositeFetchResult;
import com.ads.analytics.service.RedisService;
import com.ads.analytics.service.ReportCompositeAsync;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PaymentsFetchReportsHandler implements DataProcessingHandler {

  private final ReportCompositeAsync reportCompositeAsync;
  private final RedisService redisService;

  public PaymentsFetchReportsHandler(ReportCompositeAsync reportCompositeAsync,
      RedisService redisService) {
    this.reportCompositeAsync = reportCompositeAsync;
    this.redisService = redisService;
  }

  @Override
  public void handle(DataProcessingContext context) {
    log.info("Checking the cache before querying the payments query");
    String redisCacheKey = context.getExtra(DataProcessingContext.PAYMENTS_CONTEXT_CACHE_KEY, null)
        .toString();
    log.info("Payments redisCacheKey={}", redisCacheKey);
    List<AnalyticsRowDto> cacheValue = null;
    if (Objects.nonNull(redisCacheKey)) {
      Optional<List<AnalyticsRowDto>> value = redisService.get(redisCacheKey);
      if (value.isPresent()) {
        cacheValue = value.get();
      }
    }
    if (Objects.nonNull(cacheValue)) {
      log.info("Reading from the payments report data in cache cacheKey={}", redisCacheKey);
      context.setRows(cacheValue);
      return;
    }

    CompositeFetchResult fetchResult = reportCompositeAsync
        .fetchReportAsync(context.getDomainsPermitted(), context.getQueryParams())
        .join();
    context.setRows(fetchResult.rows());
    if (Objects.nonNull(redisCacheKey)) {
      log.info("Setting the payments report data in cache cacheKey={}", redisCacheKey);
      // Cache it for 1 day
      redisService.set(redisCacheKey, fetchResult.rows(), Duration.ofDays(1));
    }
  }
}
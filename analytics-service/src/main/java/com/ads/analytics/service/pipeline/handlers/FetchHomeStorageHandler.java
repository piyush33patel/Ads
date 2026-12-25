package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.service.RedisService;
import com.ads.analytics.service.impl.HomeStorageReportingService;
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
public class FetchHomeStorageHandler implements DataProcessingHandler {

  private final HomeStorageReportingService reportingService;
  private final RedisService redisService;

  public FetchHomeStorageHandler(HomeStorageReportingService reportingService,
      RedisService redisService) {
    this.reportingService = reportingService;
    this.redisService = redisService;
  }

  @Override
  public void handle(DataProcessingContext context) {
    // Check if the redis cache key has been constructed by the service class
    // if key has been set only then query and write to redis
    log.info("Checking the cache before querying the home storage");
    String redisCacheKey = context.getExtra(DataProcessingContext.HOME_STORAGE_CONTEXT_CACHE_KEY,
        null).toString();
    log.info("Home Storage redisCacheKey={}", redisCacheKey);
    List<AnalyticsRowDto> cacheValue = null;
    if (Objects.nonNull(redisCacheKey)) {
      Optional<List<AnalyticsRowDto>> value = redisService.get(redisCacheKey);
      if (value.isPresent()) {
        cacheValue = value.get();
      }
    }
    if (Objects.nonNull(cacheValue)) {
      log.info("Reading from the home report data in cache cacheKey={}", redisCacheKey);
      context.setRows(cacheValue);
      return;
    }

    List<AnalyticsRowDto> fused = reportingService.fetchReport(context.getDomainsPermitted(),
        context.getQueryParams()).rows();
    context.setRows(fused);
    if (Objects.nonNull(redisCacheKey)) {
      log.info("Setting the home report data in cache cacheKey={}", redisCacheKey);
      // Cache it for 4 hours when fetched via UI, update via cron every 3 hour
      redisService.set(redisCacheKey, fused, Duration.ofHours(4));
    }
  }
}
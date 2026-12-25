package com.ads.analytics.service;

import com.ads.analytics.config.StorageConfig;
import com.ads.analytics.constant.CachePrefix;
import com.ads.analytics.constant.HomeStorageType;
import com.ads.analytics.constant.SecretMetric;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingPipeline;
import com.ads.analytics.service.pipeline.handlers.AccessValidatorHandler;
import com.ads.analytics.service.pipeline.handlers.FetchHomeStorageHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class HomeStorageService {

  private final AccessValidatorHandler accessValidatorHandler;
  private final FetchHomeStorageHandler fetchHomeStorageHandler;
  private final StorageConfig storageConfig;

  public HomeStorageService(AccessValidatorHandler accessValidatorHandler,
      FetchHomeStorageHandler fetchHomeStorageHandler, StorageConfig storageConfig) {
    this.accessValidatorHandler = accessValidatorHandler;
    this.fetchHomeStorageHandler = fetchHomeStorageHandler;
    this.storageConfig = storageConfig;
  }

  public AnalyticsResponseDto getResults(String requestEmail, Boolean isAdmin, String pathEmail,
      String dateRange, String chartType) {
    log.info("Triggering pipeline for dateRange={}, chartType={}", dateRange, chartType);

    DataProcessingPipeline pipeline = new DataProcessingPipeline()
        .addHandler(accessValidatorHandler)
        .addHandler(fetchHomeStorageHandler);

    DataProcessingContext context = new DataProcessingContext(requestEmail, isAdmin,
        pathEmail, constructQueryParams(dateRange, chartType, isAdmin, requestEmail));
    setCacheKey(context, pathEmail, dateRange, chartType);
    pipeline.execute(context);
    return new AnalyticsResponseDto(context.getRows());
  }

  public QueryParams constructQueryParams(String dateRange, String type, Boolean isAdmin,
      String requestEmail) {
    QueryParams qp = storageConfig.getStorageQueryParams(HomeStorageType.valueOf(type)).clone();
    String filterStr =
        "[{\"dimension\":\"homeStorageType\",\"operator\":\"contains\",\"pattern\":\"%s\"},"
            + "{\"dimension\":\"homeStorageDuration\",\"operator\":\"contains\",\"pattern\":\"%s\"}]";
    qp.setFilters(String.format(filterStr, type, dateRange));

    if (Boolean.FALSE.equals(isAdmin)) {
      List<String> filteredMetrics = new ArrayList<>();
      for (String metric : qp.getMetrics()) {
        if (Arrays.stream(SecretMetric.values())
            .anyMatch(secret -> secret.getValue().equals(metric))) {
          log.error("Publisher is requesting secret values, requestEmail={} and metric={}",
              requestEmail, metric);
        } else {
          filteredMetrics.add(metric);
        }
      }
      qp.setMetrics(filteredMetrics);
    }

    return qp;
  }

  private void setCacheKey(DataProcessingContext context, String pathEmail, String duration,
      String storageType) {
    context.putExtra(DataProcessingContext.HOME_STORAGE_CONTEXT_CACHE_KEY,
        CachePrefix.HOME_STORAGE(pathEmail, duration, storageType));
  }

}
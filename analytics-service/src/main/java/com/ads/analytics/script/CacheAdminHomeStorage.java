package com.ads.analytics.script;

import static com.ads.analytics.constant.HomeStorageType.OVERALL_PERFORMANCE;

import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.constant.CachePrefix;
import com.ads.analytics.constant.HomeStorageType;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.config.AthenaWorkGroupContext;
import com.ads.analytics.service.HomeStorageService;
import com.ads.analytics.service.RedisService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.impl.HomeStorageReportingService;
import com.ads.analytics.util.DateRangeUtil.DateRange;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CacheAdminHomeStorage {

  public final static String ADMIN = "admin";
  private final HomeStorageService storageService;
  private final HomeStorageReportingService reportingService;
  private final RedisService redisService;
  private final WrapperService wrapperService;


  public CacheAdminHomeStorage(RedisService redisService, HomeStorageService storageService,
      HomeStorageReportingService reportingService, WrapperService wrapperService) {
    this.storageService = storageService;
    this.reportingService = reportingService;
    this.redisService = redisService;
    this.wrapperService = wrapperService;
  }

  public void runCachingJob() {
    if (!redisService.isAvailable()) {
      log.error("No redis available, dropping the job");
      return;
    }
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    try {
      executeJob(ADMIN, wrappers);
    } catch (Exception e) {
      log.error("Job failed email={} and exception={}", ADMIN, ExceptionUtils.getStackTrace(e));
    }
  }

  public void executeJob(String email, List<WrapperDto> wrappersPermitted) {
    for (DateRange dateRange : NewHomeStorage.DATE_RANGES) {
      List<CompletableFuture<Void>> futures = new ArrayList<>();
      for (HomeStorageType storage : NewHomeStorage.STORAGE_TYPES) {
        QueryParams qp = storageService.constructQueryParams(dateRange.name(), storage.name(),
            true, email);
        String key = CachePrefix.HOME_STORAGE(email, dateRange.name(), storage.name());
        log.info("Submitting fetch for email={}, storageType={}, duration={}, key={}", email,
            storage,
            dateRange, key);
        CompletableFuture<Void> future = CompletableFuture
            .supplyAsync(() -> {
              try {
                AthenaWorkGroupContext.setWorkGroup(AthenaConfig.CACHE_CRON_WORKGROUP);
                return reportingService.fetchReport(wrappersPermitted, qp).rows();
              } finally {
                AthenaWorkGroupContext.clear();
              }
            })
            .thenAccept(rows -> {
              redisService.set(key, rows);
            });
        futures.add(future);
      }
      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    for (DateRange dateRange : NewHomeStorage.COMPARISON_DATE_RANGES) {
      List<CompletableFuture<Void>> futures = new ArrayList<>();
      QueryParams qp = storageService.constructQueryParams(dateRange.name(),
          OVERALL_PERFORMANCE.name(), true, email);
      String key = CachePrefix.HOME_STORAGE(email, dateRange.name(), OVERALL_PERFORMANCE.name());
      log.info("Submitting fetch for comparison email={}, duration={}, key={}", email, dateRange,
          key);
      CompletableFuture<Void> future = CompletableFuture
          .supplyAsync(() -> {
            try {
              AthenaWorkGroupContext.setWorkGroup(AthenaConfig.CACHE_CRON_WORKGROUP);
              return reportingService.fetchReport(wrappersPermitted, qp).rows();
            } finally {
              AthenaWorkGroupContext.clear();
            }
          })
          .thenAccept(rows -> {
            redisService.set(key, rows);
          });
      futures.add(future);
      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }
  }

}
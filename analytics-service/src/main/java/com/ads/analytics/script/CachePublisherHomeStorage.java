package com.ads.analytics.script;

import static com.ads.analytics.constant.HomeStorageType.OVERALL_PERFORMANCE;

import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.constant.CachePrefix;
import com.ads.analytics.constant.HomeStorageType;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.config.AthenaWorkGroupContext;
import com.ads.analytics.service.EmailDomainService;
import com.ads.analytics.service.HomeStorageService;
import com.ads.analytics.service.RedisService;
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
public class CachePublisherHomeStorage {

  private final EmailDomainService emailDomainService;
  private final HomeStorageService storageService;
  private final HomeStorageReportingService reportingService;
  private final RedisService redisService;


  public CachePublisherHomeStorage(EmailDomainService emailDomainService, RedisService redisService,
      HomeStorageService storageService, HomeStorageReportingService reportingService) {
    this.storageService = storageService;
    this.reportingService = reportingService;
    this.emailDomainService = emailDomainService;
    this.redisService = redisService;
  }

  public void runCachingJob() {
    if (!redisService.isAvailable()) {
      log.error("No redis available, dropping the job");
      return;
    }
    List<String> emails = emailDomainService.getAllDistinctEmails();
    // first create for publishers
    for (String email : emails) {
      List<WrapperDto> wrappers = emailDomainService.getWrapperByEmail(email);
      try {
        executeJob(email, wrappers);
      } catch (Exception e) {
        log.error("Job failed email={} and exception={}", email, ExceptionUtils.getStackTrace(e));
      }
    }
  }

  public void executeJob(String publisherEmail, List<WrapperDto> wrappersPermitted) {
    for (DateRange dateRange : NewHomeStorage.DATE_RANGES) {
      List<CompletableFuture<Void>> futures = new ArrayList<>();

      for (HomeStorageType storage : NewHomeStorage.STORAGE_TYPES) {
        QueryParams qp = storageService.constructQueryParams(dateRange.name(), storage.name(),
            false, publisherEmail);
        String key = CachePrefix.HOME_STORAGE(publisherEmail, dateRange.name(), storage.name());
        log.info("Submitting fetch for publisherEmail={}, storageType={}, duration={}",
            publisherEmail, storage, dateRange);
        CompletableFuture<Void> future = CompletableFuture
            .supplyAsync(() -> {
              try {
                AthenaWorkGroupContext.setWorkGroup(AthenaConfig.CACHE_CRON_WORKGROUP);
                return reportingService.fetchReport(wrappersPermitted, qp).rows();
              } finally {
                AthenaWorkGroupContext.clear();
              }
            })
            .thenAccept(rows -> redisService.set(key, rows));
        futures.add(future);
      }
      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    for (DateRange dateRange : NewHomeStorage.COMPARISON_DATE_RANGES) {
      List<CompletableFuture<Void>> futures = new ArrayList<>();
      QueryParams qp = storageService.constructQueryParams(dateRange.name(),
          OVERALL_PERFORMANCE.name(), false, publisherEmail);
      String key = CachePrefix.HOME_STORAGE(publisherEmail, dateRange.name(),
          OVERALL_PERFORMANCE.name());
      log.info("Submitting fetch for comparison publisherEmail={}, duration={}", publisherEmail,
          dateRange);
      CompletableFuture<Void> future = CompletableFuture.supplyAsync(
              () -> {
                try {
                  AthenaWorkGroupContext.setWorkGroup(AthenaConfig.CACHE_CRON_WORKGROUP);
                  return reportingService.fetchReport(wrappersPermitted, qp).rows();
                } finally {
                  AthenaWorkGroupContext.clear();
                }
              })
          .thenAccept(rows -> redisService.set(key, rows));
      futures.add(future);
      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }
  }

}
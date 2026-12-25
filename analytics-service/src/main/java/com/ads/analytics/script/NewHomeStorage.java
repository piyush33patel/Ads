package com.ads.analytics.script;

import static com.ads.analytics.constant.GenericConstants.HOME_STORAGE_REPLICATION;
import static com.ads.analytics.constant.HomeStorageType.AD_UNIT_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.BROWSER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.COUNTRY_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DATE_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DEVICE_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DOMAIN_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.OS_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.OVERALL_PERFORMANCE;
import static com.ads.analytics.constant.HomeStorageType.REFRESH_BREAKDOWN;

import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.config.AthenaWorkGroupContext;
import com.ads.analytics.config.StorageConfig;
import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.HomeStorageType;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.IReplicationService;
import com.ads.analytics.util.DateRangeUtil;
import com.ads.analytics.util.DateRangeUtil.DateRange;
import com.ads.analytics.util.DateUtil;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NewHomeStorage {

  public static final List<HomeStorageType> STORAGE_TYPES = Arrays.asList(
      OVERALL_PERFORMANCE,
      DATE_BIDDER_BREAKDOWN,
      BIDDER_BREAKDOWN,
      AD_UNIT_BREAKDOWN,
      DOMAIN_BREAKDOWN,
//      DOMAIN_BIDDER_BREAKDOWN,
      COUNTRY_BREAKDOWN,
//      COUNTRY_BIDDER_BREAKDOWN,
      DEVICE_BREAKDOWN,
//      DEVICE_BIDDER_BREAKDOWN,
      BROWSER_BREAKDOWN,
//      BROWSER_BIDDER_BREAKDOWN,
      OS_BREAKDOWN,
//      OS_BIDDER_BREAKDOWN
      REFRESH_BREAKDOWN
  );
  public static final List<DateRange> DATE_RANGES = Arrays.asList(
      DateRange.YESTERDAY,
      DateRange.LAST_7_DAYS,
      DateRange.LAST_30_DAYS,
      DateRange.LAST_MONTH,
      DateRange.MONTH_TO_DATE
//      DateRange.YEAR_TO_DATE
  );
  public static final List<DateRange> COMPARISON_DATE_RANGES = Arrays.asList(
      DateRange.SAME_DAY_LAST_WEEK,
      DateRange.LAST_TO_LAST_7_DAYS,
      DateRange.LAST_TO_LAST_30_DAYS,
      DateRange.PREVIOUS_LAST_MONTH,
      DateRange.PREVIOUS_MONTH_TO_DATE
//      DateRange.PREVIOUS_YEAR_TO_DATE
  );

  private final StorageConfig storageConfig;
  private final IReplicationService replicationService;

  public NewHomeStorage(StorageConfig storageConfig,
      @Qualifier(HOME_STORAGE_REPLICATION) IReplicationService replicationService) {
    this.storageConfig = storageConfig;
    this.replicationService = replicationService;
  }

  public void executeJob() {
    for (DateRange dateRange : DATE_RANGES) {
      Map<String, LocalDate> range = DateRangeUtil.getDateRange(dateRange);
      String dateFrom = DateUtil.formatDateToString(DateUtil.toDate(range.get("dateFrom")),
          DateFormat.DEFAULT);
      String dateTo = DateUtil.formatDateToString(DateUtil.toDate(range.get("dateTo")),
          DateFormat.DEFAULT);

      List<CompletableFuture<Void>> futures = new ArrayList<>();

      for (HomeStorageType storage : STORAGE_TYPES) {
        QueryParams qp = storageConfig.getStorageQueryParams(storage).clone();
        qp.setDateFrom(dateFrom);
        qp.setDateTo(dateTo);

        log.info("Submitting for home storage type={}, query params={}", storage, qp);

        CompletableFuture<Void> future = CompletableFuture
            .runAsync(() -> {
              try {
                AthenaWorkGroupContext.setWorkGroup(AthenaConfig.HOME_STORAGE_WORKGROUP);
                replicationService.replicate(qp, dateRange.name(), storage.name());
              } finally {
                AthenaWorkGroupContext.clear();
              }
            });

        futures.add(future);
      }

      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }

    for (DateRange dateRange : COMPARISON_DATE_RANGES) {
      Map<String, LocalDate> range = DateRangeUtil.getDateRange(dateRange);
      String dateFrom = DateUtil.formatDateToString(DateUtil.toDate(range.get("dateFrom")),
          DateFormat.DEFAULT);
      String dateTo = DateUtil.formatDateToString(DateUtil.toDate(range.get("dateTo")),
          DateFormat.DEFAULT);
      List<CompletableFuture<Void>> futures = new ArrayList<>();
      QueryParams qp = storageConfig.getStorageQueryParams(OVERALL_PERFORMANCE).clone();
      qp.setDateFrom(dateFrom);
      qp.setDateTo(dateTo);
      log.info("Submitting for comparison home storage type={}, query params={}", OVERALL_PERFORMANCE, qp);
      CompletableFuture<Void> future = CompletableFuture
          .runAsync(() -> {
            try {
              AthenaWorkGroupContext.setWorkGroup(AthenaConfig.HOME_STORAGE_WORKGROUP);
              replicationService.replicate(qp, dateRange.name(), OVERALL_PERFORMANCE.name());
            } finally {
              AthenaWorkGroupContext.clear();
            }
          });

      futures.add(future);

      CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }
  }

}
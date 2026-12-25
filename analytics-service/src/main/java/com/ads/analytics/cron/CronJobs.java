package com.ads.analytics.cron;

import static com.ads.analytics.constant.GenericConstants.ADX_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.APS_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.OPEN_BIDDING_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.SESSION_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.TOTAL_IMPRESSIONS_REPLICATION;

import com.ads.analytics.constant.Number;
import com.ads.analytics.constant.S3LogFile;
import com.ads.analytics.repository.AnalyticsQueryHistoryRepository;
import com.ads.analytics.script.CacheAdminHomeStorage;
import com.ads.analytics.script.CachePublisherHomeStorage;
import com.ads.analytics.script.NewHomeStorage;
import com.ads.analytics.service.IReplicationService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.miscellaneous.PartitionQueryService;
import com.ads.analytics.service.util.S3LogService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CronJobs {

  private final S3LogService s3LogService;
  private final NewHomeStorage newHomeStorage;
  private final CacheAdminHomeStorage cacheAdminHomeStorage;
  private final CachePublisherHomeStorage cachePublisherHomeStorage;
  private final IReplicationService adxReplicationService;
  private final IReplicationService apsReplicationService;
  private final IReplicationService obReplicationService;
  private final IReplicationService impressionReplicationService;
  private final IReplicationService sessionReplicationService;
  private final PartitionQueryService partitionQueryService;
  private final WrapperService wrapperService;
  private final AnalyticsQueryHistoryRepository analyticsQueryHistoryRepository;

  private static final int ANALYTICS_QUERY_HISTORY_RETENTION_DAYS = 14;

  public CronJobs(S3LogService s3LogService, NewHomeStorage newHomeStorage,
      CacheAdminHomeStorage cacheAdminHomeStorage,
      CachePublisherHomeStorage cachePublisherHomeStorage,
      @Qualifier(ADX_REPLICATION) IReplicationService adxReplicationService,
      @Qualifier(APS_REPLICATION) IReplicationService apsReplicationService,
      @Qualifier(OPEN_BIDDING_REPLICATION) IReplicationService obReplicationService,
      @Qualifier(TOTAL_IMPRESSIONS_REPLICATION) IReplicationService impressionReplicationService,
      @Qualifier(SESSION_REPLICATION) IReplicationService sessionReplicationService,
      PartitionQueryService partitionQueryService, WrapperService wrapperService,
      AnalyticsQueryHistoryRepository analyticsQueryHistoryRepository) {
    this.s3LogService = s3LogService;
    this.newHomeStorage = newHomeStorage;
    this.cacheAdminHomeStorage = cacheAdminHomeStorage;
    this.cachePublisherHomeStorage = cachePublisherHomeStorage;
    this.adxReplicationService = adxReplicationService;
    this.apsReplicationService = apsReplicationService;
    this.obReplicationService = obReplicationService;
    this.impressionReplicationService = impressionReplicationService;
    this.sessionReplicationService = sessionReplicationService;
    this.partitionQueryService = partitionQueryService;
    this.wrapperService = wrapperService;
    this.analyticsQueryHistoryRepository = analyticsQueryHistoryRepository;
  }

  public void runNewHomeStorageJob() {
    long start = Instant.now().toEpochMilli();
    newHomeStorage.executeJob();
    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | New Home Storage";
    String message = String.format("Cron Job took %s seconds", (end - start) / Number.ONE_THOUSAND);
    s3LogService.appendLog(S3LogFile.CRON_HOME_STORAGE.toString(), subject, message);
  }


  public void runCacheNewHomeStorageJob() {
    long start = Instant.now().toEpochMilli();
    cacheAdminHomeStorage.runCachingJob();
    cachePublisherHomeStorage.runCachingJob();
    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | Cache New Home Storage";
    String message = String.format("Cron Job took %s seconds", (end - start) / Number.ONE_THOUSAND);
    s3LogService.appendLog(S3LogFile.CRON_HOME_STORAGE.toString(), subject, message);
  }

  public void runAdxReplicationJob() {
    LocalDate dateTo = LocalDate.now();
    LocalDate dateFrom = dateTo.minusDays(3);
    long start = Instant.now().toEpochMilli();

    StringBuilder logBuilder = new StringBuilder();
    LocalDate currentDate = dateFrom;
    while (!currentDate.isAfter(dateTo)) {
      try {
        adxReplicationService.replicate(currentDate, currentDate);
        logBuilder.append(
            String.format("Successfully replicated Adx for date: %s.\n ", currentDate));
      } catch (Exception e) {
        logBuilder.append(
            String.format("Failed to replicate Adx for date: %s with error: %s.\n ", currentDate,
                e.getMessage()));
      }
      currentDate = currentDate.plusDays(1);
    }

    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | Adx Replication";
    String message = String.format("Cron Job took %s seconds for duration=%s and %s. Details: %s",
        (end - start) / Number.ONE_THOUSAND, dateFrom, dateTo, logBuilder.toString());
    s3LogService.appendLog(S3LogFile.CRON_REPLICATION.toString(), subject, message);
  }

  public void runApsReplicationJob() {
    LocalDate dateTo = LocalDate.now();
    LocalDate dateFrom = dateTo.minusDays(4);
    long start = Instant.now().toEpochMilli();
    apsReplicationService.replicate(dateFrom, dateTo);
    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | Aps Replication";
    String message = String.format("Cron Job took %s seconds for duration=%s and %s ",
        (end - start) / Number.ONE_THOUSAND, dateFrom, dateTo);
    s3LogService.appendLog(S3LogFile.CRON_REPLICATION.toString(), subject, message);
  }

  public void runOpenBiddingReplicationJob() {
    LocalDate dateTo = LocalDate.now();
    LocalDate dateFrom = dateTo.minusDays(4);
    long start = Instant.now().toEpochMilli();
    obReplicationService.replicate(dateFrom, dateTo);
    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | Open Bidding Replication";
    String message = String.format("Cron Job took %s seconds for duration=%s and %s ",
        (end - start) / Number.ONE_THOUSAND, dateFrom, dateTo);
    s3LogService.appendLog(S3LogFile.CRON_REPLICATION.toString(), subject, message);
  }

  public void runTotalImpressionReplicationJob() {
    LocalDate dateTo = LocalDate.now();
    LocalDate dateFrom = dateTo.minusDays(4);
    long start = Instant.now().toEpochMilli();
    impressionReplicationService.replicate(dateFrom, dateTo);
    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | Impression Replication";
    String message = String.format("Cron Job took %s seconds for duration=%s and %s ",
        (end - start) / Number.ONE_THOUSAND, dateFrom, dateTo);
    s3LogService.appendLog(S3LogFile.CRON_REPLICATION.toString(), subject, message);
  }

  public void runSessionReplicationForYesterdayJob() {
    replicateSessionForDate(LocalDate.now().minusDays(1), "Yesterday");
  }

  public void runSessionReplicationForTodayJob() {
    replicateSessionForDate(LocalDate.now(), "Today");
  }

  public void runSessionReplicationForDateRange(LocalDate dateFrom, LocalDate dateTo) {
    long start = Instant.now().toEpochMilli();

    StringBuilder logBuilder = new StringBuilder();
    LocalDate currentDate = dateFrom;
    while (!currentDate.isAfter(dateTo)) {
      try {
        sessionReplicationService.replicate(currentDate, currentDate);
        logBuilder.append(
            String.format("Successfully replicated Session for date: %s.\n ", currentDate));
      } catch (Exception e) {
        logBuilder.append(
            String.format("Failed to replicate Session for date: %s with error: %s.\n ",
                currentDate, e.getMessage()));
      }
      currentDate = currentDate.plusDays(1);
    }

    long end = Instant.now().toEpochMilli();
    String subject = "Cron Job | Session Replication (Backfill)";
    String message = String.format("Cron Job took %s seconds for duration=%s and %s. Details: %s",
        (end - start) / Number.ONE_THOUSAND, dateFrom, dateTo, logBuilder.toString());
    s3LogService.appendLog(S3LogFile.CRON_REPLICATION.toString(), subject, message);
  }

  private void replicateSessionForDate(LocalDate date, String label) {
    long start = Instant.now().toEpochMilli();
    String detail;
    try {
      sessionReplicationService.replicate(date, date);
      detail = String.format("Successfully replicated Session for %s.", date);
    } catch (Exception e) {
      detail = String.format("Failed to replicate Session for %s, error=%s.", date, e.getMessage());
    }
    long end = Instant.now().toEpochMilli();
    String subject = String.format("Cron Job | Session Replication (%s)", label);
    String message = String.format("Cron Job took %s seconds for date=%s. Details: %s",
        (end - start) / Number.ONE_THOUSAND, date, detail);
    s3LogService.appendLog(S3LogFile.CRON_REPLICATION.toString(), subject, message);
  }

  public void runPartitionJob() {
    List<String> domains = WrapperService.getHostsFromWrapper(wrapperService.getAllWrappers());
    LocalDate dateFrom = LocalDate.now();
    LocalDate dateTo = dateFrom.plusDays(2);
    partitionQueryService.queryPageViewPartitions(domains, dateFrom, dateTo);
    partitionQueryService.queryBidWonPartitions(domains, dateFrom, dateTo);
    partitionQueryService.queryAuctionEndPartitions(domains, dateFrom, dateTo);
    String subject = "Cron Job | Partitions";
    String message = String.format("The partition job has ran for duration=%s and %s ", dateFrom,
        dateTo);
    s3LogService.appendLog(S3LogFile.CRON_PARTITION.toString(), subject, message);
  }

  /**
   * Single retention-cleanup job that purges every DB table with a time-based retention policy.
   * Add future table cleanups here so all DB cleanup stays in one cron and one log entry.
   */
  public void runDatabaseCleanupJob() {
    long start = Instant.now().toEpochMilli();

    LocalDateTime analyticsCutoff =
        LocalDateTime.now().minusDays(ANALYTICS_QUERY_HISTORY_RETENTION_DAYS);
    int analyticsDeleted = analyticsQueryHistoryRepository.deleteByCreatedAtBefore(analyticsCutoff);

    long end = Instant.now().toEpochMilli();

    String subject = "Cron Job | Database Cleanup";
    String message = String.format(
        "Cron Job took %s seconds.%n"
            + "analytics_query_history: deleted %s rows created before %s (retention=%s days).",
        (end - start) / Number.ONE_THOUSAND,
        analyticsDeleted, analyticsCutoff, ANALYTICS_QUERY_HISTORY_RETENTION_DAYS);
    s3LogService.appendLog(S3LogFile.CRON_CLEANUP.toString(), subject, message);
  }

}
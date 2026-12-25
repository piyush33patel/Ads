package com.ads.analytics.config;

import com.ads.analytics.cron.CronJobs;
import com.ads.analytics.cron.ReportScheduleJob;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;

/**
 * Wires every cron job onto an explicit thread pool so the two job families never block each other.
 * The whole configuration is gated by the {@code scheduling.enabled} property.
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "scheduling.enabled", havingValue = "true")
public class SchedulingConfig implements SchedulingConfigurer {

  private final CronJobs cronJobs;
  private final ReportScheduleJob reportScheduleJob;
  private final TaskScheduler defaultCronPool;
  private final TaskScheduler reportSchedulePool;

  private static final String PRIMARY_CRON_POOL = "PRIMARY_CRON_POOL";
  private static final String SECONDARY_CRON_POOL = "SECONDARY_CRON_POOL";

  public SchedulingConfig(CronJobs cronJobs, ReportScheduleJob reportScheduleJob) {
    this.cronJobs = cronJobs;
    this.reportScheduleJob = reportScheduleJob;
    this.defaultCronPool = buildPool(PRIMARY_CRON_POOL);
    this.reportSchedulePool = buildPool(SECONDARY_CRON_POOL);
  }

  @Bean(name = PRIMARY_CRON_POOL, destroyMethod = "shutdown")
  public TaskScheduler defaultCronPool() {
    return defaultCronPool;
  }

  @Bean(name = SECONDARY_CRON_POOL, destroyMethod = "shutdown")
  public TaskScheduler reportSchedulePool() {
    return reportSchedulePool;
  }

  @Override
  public void configureTasks(ScheduledTaskRegistrar registrar) {
    registrar.setScheduler(defaultCronPool);
    registrar.addCronTask(cronJobs::runNewHomeStorageJob, "0 0 4 * * *");
    registrar.addCronTask(cronJobs::runCacheNewHomeStorageJob, "0 0 */6 * * *");
    registrar.addCronTask(cronJobs::runAdxReplicationJob, "0 0 1,13,19 * * *");
    registrar.addCronTask(cronJobs::runApsReplicationJob, "0 15 2,14,20 * * *");
    registrar.addCronTask(cronJobs::runOpenBiddingReplicationJob, "0 25 2,14,20 * * *");
    registrar.addCronTask(cronJobs::runTotalImpressionReplicationJob, "0 40 2,14,20 * * *");
    registrar.addCronTask(cronJobs::runSessionReplicationForYesterdayJob, "0 30 3 * * *");
    registrar.addCronTask(cronJobs::runPartitionJob, "0 30 8 * * *");
    registrar.addCronTask(cronJobs::runDatabaseCleanupJob, "0 15 3 * * *");

    // Today's sessions refreshed 5 times per 24h at fixed 288-minute-apart
    registrar.addCronTask(cronJobs::runSessionReplicationForTodayJob, "0 0 0 * * *");
    registrar.addCronTask(cronJobs::runSessionReplicationForTodayJob, "0 48 4 * * *");
    registrar.addCronTask(cronJobs::runSessionReplicationForTodayJob, "0 36 9 * * *");
    registrar.addCronTask(cronJobs::runSessionReplicationForTodayJob, "0 24 14 * * *");
    registrar.addCronTask(cronJobs::runSessionReplicationForTodayJob, "0 12 19 * * *");

    // scheduled directly since the registrar binds to a single scheduler
    reportSchedulePool.schedule(reportScheduleJob::runDueReportSchedules,
        new CronTrigger("0 0,30 * * * *"));
  }

  private static ThreadPoolTaskScheduler buildPool(String threadNamePrefix) {
    ThreadPoolTaskScheduler pool = new ThreadPoolTaskScheduler();
    pool.setPoolSize(1);
    pool.setThreadNamePrefix(threadNamePrefix);
    pool.setWaitForTasksToCompleteOnShutdown(true);
    pool.initialize();
    return pool;
  }
}

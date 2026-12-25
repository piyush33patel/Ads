package com.ads.analytics.cron;

import com.ads.analytics.constant.Number;
import com.ads.analytics.constant.S3LogFile;
import com.ads.analytics.entity.ReportSchedule;
import com.ads.analytics.service.ReportExecutionResult;
import com.ads.analytics.service.ReportScheduleExecutionService;
import com.ads.analytics.service.ReportScheduleService;
import com.ads.analytics.service.util.S3LogService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportScheduleJob {

  private final ReportScheduleService reportScheduleService;
  private final ReportScheduleExecutionService executionService;
  private final S3LogService s3LogService;

  public void runDueReportSchedules() {
    Instant now = Instant.now();
    long start = now.toEpochMilli();
    log.info("Starting report schedule job at={}", now);

    String subject = "Cron Job | Scheduled Reports";

    List<ReportSchedule> schedules = reportScheduleService.getAllReportSchedules();
    if (schedules == null || schedules.isEmpty()) {
      log.info("No report schedules to evaluate");
      s3LogService.appendLog(S3LogFile.CRON_REPORT_SCHEDULE.toString(), subject,
          "No report schedules to evaluate.");
      return;
    }

    int succeeded = 0;
    int partial = 0;
    int failed = 0;
    StringBuilder logBuilder = new StringBuilder();
    for (ReportSchedule schedule : schedules) {
      if (!executionService.isDue(schedule, now)) {
        continue;
      }
      try {
        ReportExecutionResult result = executionService.execute(schedule);
        // The report generated, so stamp the run to avoid resending to recipients who did receive
        // it every tick within the period; delivery outcomes are recorded per recipient below.
        schedule.setLastRunAt(Instant.now());
        reportScheduleService.save(schedule);

        if (result.allDelivered()) {
          succeeded++;
          log.info("Executed report id={} name={} - delivered to all {} recipient(s)",
              schedule.getId(), schedule.getName(), result.deliveredCount());
          logBuilder.append(String.format(
              "[SUCCESS] id=%s name=%s - delivered to all %d recipient(s).%n", schedule.getId(),
              schedule.getName(), result.deliveredCount()));
        } else {
          partial++;
          log.warn("Executed report id={} name={} - delivered {}/{} recipient(s); see details",
              schedule.getId(), schedule.getName(), result.deliveredCount(),
              result.deliveredCount() + result.failedRecipientCount());
          logBuilder.append(String.format(
              "[PARTIAL] id=%s name=%s - report generated but %d recipient(s) failed:%n",
              schedule.getId(), schedule.getName(), result.failedRecipientCount()));
        }
        logBuilder.append(result.render());
      } catch (Exception e) {
        // Report generation failed before any email was sent: leave lastRunAt un-stamped so the run
        // retries on the next tick within the period.
        failed++;
        log.error("Failed to execute report id={} name={} exception={}", schedule.getId(),
            schedule.getName(), ExceptionUtils.getStackTrace(e));
        logBuilder.append(
            String.format("[FAILED] id=%s name=%s - report generation failed: %s.%n",
                schedule.getId(), schedule.getName(), e.getMessage()));
      }
    }

    long end = Instant.now().toEpochMilli();
    log.info(
        "Report schedule job completed - evaluated={}, succeeded={}, partial={}, failed={}",
        schedules.size(), succeeded, partial, failed);

    String message = String.format(
        "Cron Job took %s seconds. Evaluated=%s, succeeded=%s, partial=%s, failed=%s.%s",
        (end - start) / Number.ONE_THOUSAND, schedules.size(), succeeded, partial, failed,
        logBuilder.isEmpty() ? " No schedules were due." : String.format("%n%s", logBuilder));
    s3LogService.appendLog(S3LogFile.CRON_REPORT_SCHEDULE.toString(), subject, message);
  }
}

package com.ads.analytics.service;

import com.ads.analytics.entity.ReportSchedule;
import com.ads.analytics.repository.ReportScheduleRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ReportScheduleService {

  // Maximum number of schedules a single request email may have at one time.
  static final int MAX_SCHEDULES_PER_USER = 5;

  // Maximum number of recipient emails allowed on a single schedule.
  static final int MAX_RECIPIENTS_PER_SCHEDULE = 10;

  // Date-range presets allowed for scheduled reports (normalized to the underscore form).
  static final Set<String> ALLOWED_DATE_RANGES = Set.of("yesterday", "last_7_days", "last_14_days",
      "month_to_date", "last_30_days", "last_month");

  private final ReportScheduleRepository reportScheduleRepository;
  private final ReportScheduleExecutionService executionService;

  public ReportScheduleService(ReportScheduleRepository reportScheduleRepository,
      ReportScheduleExecutionService executionService) {
    this.reportScheduleRepository = reportScheduleRepository;
    this.executionService = executionService;
  }

  public ReportSchedule createReportSchedule(ReportSchedule reportSchedule) {
    validateForCreate(reportSchedule);
    return reportScheduleRepository.save(reportSchedule);
  }

  private void validateForCreate(ReportSchedule reportSchedule) {
    long existing = reportScheduleRepository.countByRequestEmail(reportSchedule.getRequestEmail());
    if (existing >= MAX_SCHEDULES_PER_USER) {
      throw new IllegalArgumentException(String.format(
          "You can create a maximum of %d scheduled reports. Please delete an existing schedule "
              + "before adding a new one.", MAX_SCHEDULES_PER_USER));
    }

    List<String> emails = reportSchedule.getEmails();
    if (emails != null && emails.size() > MAX_RECIPIENTS_PER_SCHEDULE) {
      throw new IllegalArgumentException(String.format(
          "A maximum of %d recipient emails are allowed per schedule.",
          MAX_RECIPIENTS_PER_SCHEDULE));
    }

    String preset = reportSchedule.getDateRange();
    String normalized = preset == null ? "" : preset.trim().toLowerCase().replace('-', '_');
    if (!ALLOWED_DATE_RANGES.contains(normalized)) {
      throw new IllegalArgumentException(
          "The selected date range is not allowed for scheduled reports. Allowed ranges: "
              + "Yesterday, Last 7 days, Last 14 days, Month-to-date, Last 30 days, Last month.");
    }
  }

  public ReportSchedule save(ReportSchedule reportSchedule) {
    return reportScheduleRepository.save(reportSchedule);
  }

  /**
   * Replaces the recipient email list of an existing schedule. Enforces the same recipient-count
   * bounds as schedule creation.
   */
  public ReportSchedule updateRecipients(Long id, List<String> emails) {
    if (emails == null || emails.isEmpty()) {
      throw new IllegalArgumentException("At least one recipient email is required.");
    }
    if (emails.size() > MAX_RECIPIENTS_PER_SCHEDULE) {
      throw new IllegalArgumentException(String.format(
          "A maximum of %d recipient emails are allowed per schedule.",
          MAX_RECIPIENTS_PER_SCHEDULE));
    }
    ReportSchedule schedule = reportScheduleRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Report schedule not found for id=" + id));
    schedule.setEmails(emails);
    return reportScheduleRepository.save(schedule);
  }

  public List<ReportSchedule> getAllReportSchedules() {
    return reportScheduleRepository.findAll();
  }

  public List<ReportSchedule> getReportSchedulesByEmail(String requestEmail) {
    return reportScheduleRepository.findByRequestEmailOrderByCreatedAtDesc(requestEmail);
  }

  public Optional<ReportSchedule> getReportScheduleById(Long id) {
    return reportScheduleRepository.findById(id);
  }

  public void deleteReportSchedule(Long id) {
    reportScheduleRepository.deleteById(id);
  }

  /**
   * Forces a report schedule to run immediately, bypassing the due-time check used by the cron job.
   * On success the {@code lastRunAt} is stamped with the current UTC time so the record reflects
   * that an actual run has occurred, exactly as the cron path does.
   */
  public ReportSchedule triggerReportScheduleNow(Long id) throws Exception {
    ReportSchedule schedule = reportScheduleRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Report schedule not found for id=" + id));

    log.info("Manually triggering report id={} name={}", schedule.getId(), schedule.getName());
    ReportExecutionResult result = executionService.execute(schedule);

    // Stamp last run so the record looks like a normal, completed scheduled run.
    schedule.setLastRunAt(Instant.now());
    ReportSchedule saved = reportScheduleRepository.save(schedule);
    log.info("Trigger completed with id={} lastRunAt={}", saved.getId(), saved.getLastRunAt());

    // The report was generated but is too large to email; recipients were notified to use the
    // dashboard. Surface this to whoever triggered the run rather than reporting a clean success.
    if (result.isTooHeavy()) {
      throw new IllegalStateException(
          "The report was generated but is too large to send by email. Recipients were notified to "
              + "run it from the dashboard instead.");
    }

    // The report generated, but surface any delivery failure
    if (result.hasFailures()) {
      throw new IllegalStateException(String.format(
          "Report generated but delivery failed for %d of %d recipient(s):%n%s",
          result.failedRecipientCount(), result.deliveredCount() + result.failedRecipientCount(),
          result.render()));
    }
    return saved;
  }
}

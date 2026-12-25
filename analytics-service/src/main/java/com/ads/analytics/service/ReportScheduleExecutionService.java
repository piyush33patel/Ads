package com.ads.analytics.service;

import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.entity.ReportSchedule;
import com.ads.analytics.exception.TooManyRowsException;
import com.ads.analytics.service.impl.AnalyticsService;
import com.ads.analytics.service.impl.CognitoService;
import com.ads.analytics.service.util.EmailService;
import com.ads.analytics.service.util.ReportCsvWriter;
import com.ads.analytics.service.util.ReportEmailTemplate;
import com.ads.analytics.util.DateRangeUtil;
import com.ads.analytics.util.DateRangeUtil.DateRange;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Decides whether a stored {@link ReportSchedule} is due to run and, when it is, regenerates the
 * report through the analytics pipeline and emails it as a CSV attachment.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportScheduleExecutionService {

  private static final String ADMIN = "admin";

  // SES caps a full message at 40 MB measured AFTER base64 encoding. Base64 inflates bytes by ~4/3,
  // and the message also carries the HTML body plus MIME headers, so we cap the raw attachment well
  // below 40 MB. 28 MB raw encodes to ~37.3 MB, leaving headroom for the rest of the message.
  private static final long MAX_EMAIL_ATTACHMENT_BYTES = 28L * 1024 * 1024;

  private static final String REASON_TOO_MANY_ROWS = "it has too many rows to attach to an email";
  private static final String REASON_ATTACHMENT_TOO_LARGE =
      "the generated file is too large to attach to an email";

  private final AnalyticsService analyticsService;
  private final CognitoService cognitoService;
  private final EmailService emailService;
  private final ReportCsvWriter reportCsvWriter;
  private final ObjectMapper objectMapper;

  /**
   * Returns true if, at {@code now}, the schedule's configured occurrence has reached its run time
   * for the current period and that period has not already been executed.
   */
  public boolean isDue(ReportSchedule schedule, Instant now) {
    if (schedule.getScheduleTime() == null || schedule.getOccurrence() == null) {
      return false;
    }

    ZoneId zone = resolveZone(schedule.getTimeZone());
    ZonedDateTime nowLocal = now.atZone(zone);

    LocalTime target;
    try {
      target = LocalTime.parse(schedule.getScheduleTime());
    } catch (Exception e) {
      log.warn("Invalid scheduleTime={} for scheduleId={}", schedule.getScheduleTime(),
          schedule.getId());
      return false;
    }

    if (!isEligibleDay(schedule, nowLocal, zone)) {
      return false;
    }

    // Not yet reached today's scheduled time.
    if (nowLocal.toLocalTime().isBefore(target)) {
      return false;
    }

    Instant scheduledInstant = nowLocal.toLocalDate().atTime(target).atZone(zone).toInstant();
    Instant lastRun = schedule.getLastRunAt();

    return lastRun == null || lastRun.isBefore(scheduledInstant);
  }

  private boolean isEligibleDay(ReportSchedule schedule, ZonedDateTime nowLocal, ZoneId zone) {
    String occurrence = schedule.getOccurrence().toLowerCase();
    return switch (occurrence) {
      case "daily" -> true;
      case "weekly" -> matchesSelectedDay(schedule, nowLocal.getDayOfWeek());
      case "biweekly" ->
          matchesSelectedDay(schedule, nowLocal.getDayOfWeek()) && isOnBiweeklyWeek(schedule,
              nowLocal, zone);
      case "monthly" -> nowLocal.getDayOfMonth() == 1;
      default -> {
        log.warn("Unknown occurrence={} for scheduleId={}", occurrence, schedule.getId());
        yield false;
      }
    };
  }

  private boolean matchesSelectedDay(ReportSchedule schedule, DayOfWeek today) {
    if (schedule.getSelectedDays() == null) {
      return false;
    }
    for (String day : schedule.getSelectedDays()) {
      try {
        if (DayOfWeek.valueOf(day.trim().toUpperCase()) == today) {
          return true;
        }
      } catch (IllegalArgumentException ignored) {
        log.warn("Invalid selected day={} for scheduleId={}", day, schedule.getId());
      }
    }
    return false;
  }

  /**
   * an even number of (Sunday-started) weeks must have elapsed between the schedule's creation week
   * and the current week, evaluated in the schedule's timezone.
   */
  private boolean isOnBiweeklyWeek(ReportSchedule schedule, ZonedDateTime nowLocal, ZoneId zone) {
    if (schedule.getCreatedAt() == null) {
      return true;
    }
    LocalDate local = schedule.getCreatedAt().toInstant(ZoneOffset.UTC).atZone(zone).toLocalDate();
    LocalDate startOfWeek = startOfSundayWeek(local);
    LocalDate nowStartOfWeek = startOfSundayWeek(nowLocal.toLocalDate());
    long diffWeeks = ChronoUnit.WEEKS.between(startOfWeek, nowStartOfWeek);
    return diffWeeks % 2 == 0;
  }

  private LocalDate startOfSundayWeek(LocalDate date) {
    // Sunday=0, Monday=1 ... Saturday=6
    int sundayBasedIndex = date.getDayOfWeek().getValue() % 7;
    return date.minusDays(sundayBasedIndex);
  }

  public ReportExecutionResult execute(ReportSchedule schedule) throws Exception {
    ReportExecutionResult result = new ReportExecutionResult();

    JsonNode config;
    try {
      config = objectMapper.readTree(schedule.getQueryParamsJson());
      result.addStep("Parse query params", ReportExecutionResult.Status.OK, null);
    } catch (Exception e) {
      result.addStep("Parse query params", ReportExecutionResult.Status.FAILED, e.getMessage());
      throw e;
    }

    List<String> dimensions = toStringList(config.get("dimensions"));
    List<String> metrics = toStringList(config.get("metrics"));
    String reports = String.join(",", toStringList(config.get("reports")));
    String filters =
        config.has("filters") && !config.get("filters").isNull() ? config.get("filters").toString()
            : "[]";

    String[] dateRange = resolveDateRange(schedule, config);
    result.addStep("Resolve date range", ReportExecutionResult.Status.OK,
        String.format("preset=%s from=%s to=%s", schedule.getDateRange(), dateRange[0],
            dateRange[1]));

    String displayFrom = formatDisplayDate(dateRange[0]);
    String displayTo = formatDisplayDate(dateRange[1]);
    String[] recipients =
        schedule.getEmails() == null ? new String[0] : schedule.getEmails().toArray(new String[0]);

    // The analytics pipeline mutates the dimensions/metrics lists in place
    // pass independent copies so the originally requested columns survive for the CSV.
    QueryParams queryParams = QueryParams.builder().reports(reports)
        .dimensions(new ArrayList<>(dimensions)).metrics(new ArrayList<>(metrics)).filters(filters)
        .dateFrom(dateRange[0]).dateTo(dateRange[1]).build();

    String requestEmail = schedule.getRequestEmail();
    boolean isAdmin = cognitoService.getAdminUsers().contains(requestEmail);
    String pathEmail = isAdmin ? ADMIN : requestEmail;

    log.info("Executing scheduleId={} name={} requestEmail={} isAdmin={} dateFrom={} dateTo={}",
        schedule.getId(), schedule.getName(), requestEmail, isAdmin, dateRange[0], dateRange[1]);

    AnalyticsResponseDto response;
    try {
      response = analyticsService.getResults(requestEmail, isAdmin, pathEmail, queryParams);
      int rows = response.getData() == null ? 0 : response.getData().size();
      result.addStep("Run report", ReportExecutionResult.Status.OK, rows + " row(s)");
    } catch (Exception e) {
      result.addStep("Run report", ReportExecutionResult.Status.FAILED, e.getMessage());
      // A too-many-rows failure means the report can never fit in an email; rather than failing
      // silently (and retrying every tick), notify the recipients to run it from the dashboard.
      if (hasCause(e, TooManyRowsException.class)) {
        notifyTooHeavy(schedule, result, recipients, displayFrom, displayTo, REASON_TOO_MANY_ROWS);
        return result;
      }
      throw e;
    }

    byte[] csv;
    String fileName = String.format("%s_%s.csv", sanitize(schedule.getName()), dateRange[1]);
    try {
      csv = reportCsvWriter.toCsv(response.getData(), dimensions, metrics);
      result.addStep("Build CSV", ReportExecutionResult.Status.OK, fileName);
    } catch (Exception e) {
      result.addStep("Build CSV", ReportExecutionResult.Status.FAILED, e.getMessage());
      throw e;
    }

    // Even within the row cap a wide report can exceed the SES message size; notify instead of
    // letting SES reject the send with an opaque error.
    if (csv.length > MAX_EMAIL_ATTACHMENT_BYTES) {
      result.addStep("Check attachment size", ReportExecutionResult.Status.FAILED,
          String.format("%.1f MB exceeds the %d MB email limit", csv.length / (1024.0 * 1024.0),
              MAX_EMAIL_ATTACHMENT_BYTES / (1024 * 1024)));
      notifyTooHeavy(schedule, result, recipients, displayFrom, displayTo,
          REASON_ATTACHMENT_TOO_LARGE);
      return result;
    }

    String subject = ReportEmailTemplate.subject(schedule.getName());
    String body = ReportEmailTemplate.html(schedule.getName(), displayFrom, displayTo, fileName);

    result.addRecipientResults(
        emailService.sendEmailWithAttachment(subject, body, recipients, csv, fileName, "text/csv"));

    return result;
  }

  /**
   * Emails recipients that the report was generated but is too large to send as an attachment,
   * pointing them to the dashboard, and flags the result as too-heavy so callers can react.
   */
  private void notifyTooHeavy(ReportSchedule schedule, ReportExecutionResult result,
      String[] recipients, String displayFrom, String displayTo, String reason) {
    result.markTooHeavy();
    result.addStep("Notify recipients (report too heavy)", ReportExecutionResult.Status.OK, reason);
    String subject = ReportEmailTemplate.tooHeavySubject(schedule.getName());
    String body = ReportEmailTemplate.tooHeavyHtml(schedule.getName(), displayFrom, displayTo,
        reason);
    result.addRecipientResults(emailService.sendHtmlEmail(subject, body, recipients));
  }

  /** True if {@code t} or any exception in its cause chain is an instance of {@code type}. */
  private boolean hasCause(Throwable t, Class<? extends Throwable> type) {
    for (Throwable current = t; current != null; current = current.getCause()) {
      if (type.isInstance(current)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Resolves the schedule's stored date-range preset into concrete {dateFrom, dateTo} strings
   * (yyyy-MM-dd), recomputed relative to the current run. Unknown or custom presets fall back to
   * the dateFrom/dateTo stored in the query params at save time.
   */
  private String[] resolveDateRange(ReportSchedule schedule, JsonNode config) {
    String preset = schedule.getDateRange();
    String storedFrom = config.has("dateFrom") ? config.get("dateFrom").asText(null) : null;
    String storedTo = config.has("dateTo") ? config.get("dateTo").asText(null) : null;

    if (preset == null || preset.isBlank()) {
      return new String[]{storedFrom, storedTo};
    }

    // normalize to the underscore form (e.g. "last-to-last-month") used by the DateRange enum.
    String normalized = preset.trim().toLowerCase().replace('-', '_');

    if ("today".equals(normalized)) {
      String today = LocalDate.now().toString();
      return new String[]{today, today};
    }
    if ("custom_date_range".equals(normalized)) {
      return new String[]{storedFrom, storedTo};
    }

    DateRange range;
    if ("last_to_last_month".equals(normalized)) {
      // UI label differs from the enum name.
      range = DateRange.PREVIOUS_LAST_MONTH;
    } else {
      try {
        range = DateRange.valueOf(normalized.toUpperCase());
      } catch (IllegalArgumentException e) {
        log.warn("Unmapped date range preset={} for scheduleId={}", preset, schedule.getId());
        return new String[]{storedFrom, storedTo};
      }
    }

    Map<String, LocalDate> resolved = DateRangeUtil.getDateRange(range);
    return new String[]{resolved.get("dateFrom").toString(), resolved.get("dateTo").toString()};
  }

  private List<String> toStringList(JsonNode node) {
    List<String> values = new ArrayList<>();
    if (node != null && node.isArray()) {
      node.forEach(element -> values.add(element.asText()));
    }
    return values;
  }

  private ZoneId resolveZone(String timeZone) {
    if (timeZone == null || timeZone.isBlank()) {
      return ZoneOffset.UTC;
    }
    try {
      return ZoneId.of(timeZone);
    } catch (Exception e) {
      log.warn("Invalid timeZone={} - defaulting to UTC", timeZone);
      return ZoneOffset.UTC;
    }
  }

  /**
   * Formats a stored {@code yyyy-MM-dd} date to {@code MM-dd-yyyy} for email display.
   */
  private String formatDisplayDate(String value) {
    if (value == null || value.isBlank()) {
      return value;
    }
    try {
      return LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd"))
          .format(DateTimeFormatter.ofPattern("MM-dd-yyyy"));
    } catch (Exception e) {
      return value;
    }
  }

  private String sanitize(String name) {
    if (name == null) {
      return "report";
    }
    return name.trim().replaceAll("[^a-zA-Z0-9-_]+", "_");
  }
}

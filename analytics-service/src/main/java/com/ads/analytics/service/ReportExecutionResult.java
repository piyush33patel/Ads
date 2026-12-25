package com.ads.analytics.service;

import java.util.ArrayList;
import java.util.List;

/**
 * Accumulates a step-by-step trace of a single {@link ReportSchedule} execution so the cron job can
 * report exactly how far a run got and what, if anything, failed. Each generation phase (config
 * parse, analytics fetch, CSV build) is recorded as a {@link Step}, and every recipient gets an
 * individual {@link RecipientResult} so a partial email delivery is never reported as a clean
 * success.
 */
public class ReportExecutionResult {

  public enum Status {
    OK, FAILED
  }

  public record Step(String name, Status status, String detail) {

  }

  public record RecipientResult(String email, boolean delivered, String error) {

  }

  private final List<Step> steps = new ArrayList<>();
  private final List<RecipientResult> recipients = new ArrayList<>();

  // True when the report was generated/queried but is too large to deliver by email, so recipients
  // were instead notified to run it from the dashboard.
  private boolean tooHeavy;

  public void addStep(String name, Status status, String detail) {
    steps.add(new Step(name, status, detail));
  }

  public void markTooHeavy() {
    this.tooHeavy = true;
  }

  public boolean isTooHeavy() {
    return tooHeavy;
  }

  public void addRecipientResult(String email, boolean delivered, String error) {
    recipients.add(new RecipientResult(email, delivered, error));
  }

  public void addRecipientResults(List<RecipientResult> results) {
    recipients.addAll(results);
  }

  public long deliveredCount() {
    return recipients.stream().filter(RecipientResult::delivered).count();
  }

  public long failedRecipientCount() {
    return recipients.stream().filter(r -> !r.delivered()).count();
  }

  public boolean hasRecipients() {
    return !recipients.isEmpty();
  }

  /** True only when every recipient received the email (and there was at least one recipient). */
  public boolean allDelivered() {
    return hasRecipients() && recipients.stream().allMatch(RecipientResult::delivered);
  }

  /** True when at least one recipient failed, or there were no recipients to send to. */
  public boolean hasFailures() {
    return !hasRecipients() || recipients.stream().anyMatch(r -> !r.delivered());
  }

  /**
   * Renders the full trace into a human-readable block for the S3 cron log: every generation step
   * with its status, followed by the per-recipient delivery outcome.
   */
  public String render() {
    StringBuilder sb = new StringBuilder();
    for (Step step : steps) {
      sb.append(String.format("    [%s] %s%s%n", step.status(), step.name(),
          step.detail() == null || step.detail().isBlank() ? "" : " - " + step.detail()));
    }
    if (hasRecipients()) {
      sb.append(String.format("    Email delivery (%d/%d delivered):%n", deliveredCount(),
          recipients.size()));
      for (RecipientResult r : recipients) {
        if (r.delivered()) {
          sb.append(String.format("      [OK] %s%n", r.email()));
        } else {
          sb.append(String.format("      [FAILED] %s - %s%n", r.email(), r.error()));
        }
      }
    } else {
      sb.append(String.format("    [FAILED] No recipients configured for this schedule.%n"));
    }
    return sb.toString();
  }
}

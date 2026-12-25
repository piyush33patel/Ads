package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.entity.ReportSchedule;
import com.ads.analytics.service.ReportScheduleService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/report-schedules")
public class ReportScheduleController {

  private final ReportScheduleService reportScheduleService;

  public ReportScheduleController(ReportScheduleService reportScheduleService) {
    this.reportScheduleService = reportScheduleService;
  }

  @AdminOnly
  @PostMapping
  public ResponseEntity<ReportSchedule> createReportSchedule(
      @RequestBody ReportSchedule reportSchedule, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    reportSchedule.setRequestEmail(requestEmail);
    log.info("Creating report schedule for user: {}", requestEmail);
    ReportSchedule created = reportScheduleService.createReportSchedule(reportSchedule);
    return ResponseEntity.ok(created);
  }

  @AdminOnly
  @GetMapping
  public ResponseEntity<List<ReportSchedule>> getReportSchedules(HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Fetching report schedules for user: {}", requestEmail);
    List<ReportSchedule> schedules = reportScheduleService.getReportSchedulesByEmail(requestEmail);
    return ResponseEntity.ok(schedules);
  }

  @AdminOnly
  @PutMapping("/{id}/recipients")
  public ResponseEntity<ReportSchedule> updateRecipients(@PathVariable Long id,
      @RequestBody List<String> emails, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Updating recipients for report schedule id={} requested by user: {}", id, requestEmail);
    ReportSchedule updated = reportScheduleService.updateRecipients(id, emails);
    return ResponseEntity.ok(updated);
  }

  @AdminOnly
  @PostMapping("/trigger/{id}")
  public ResponseEntity<ReportSchedule> triggerReportSchedule(@PathVariable Long id,
      HttpServletRequest request) throws Exception {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Manually triggering report schedule id={} requested by user: {}", id, requestEmail);
    ReportSchedule triggered = reportScheduleService.triggerReportScheduleNow(id);
    return ResponseEntity.ok(triggered);
  }

  @AdminOnly
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteReportSchedule(@PathVariable Long id,
      HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Deleting report schedule id={} for user: {}", id, requestEmail);
    reportScheduleService.deleteReportSchedule(id);
    return ResponseEntity.noContent().build();
  }
}

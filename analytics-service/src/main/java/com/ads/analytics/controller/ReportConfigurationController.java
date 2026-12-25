package com.ads.analytics.controller;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.entity.ReportConfiguration;
import com.ads.analytics.service.ReportConfigurationService;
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
@RequestMapping("/api/report-configurations")
public class ReportConfigurationController {

  private final ReportConfigurationService reportConfigurationService;

  public ReportConfigurationController(ReportConfigurationService reportConfigurationService) {
    this.reportConfigurationService = reportConfigurationService;
  }

  @Authenticate
  @PostMapping
  public ResponseEntity<ReportConfiguration> createReportConfiguration(
      @RequestBody ReportConfiguration reportConfiguration, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    reportConfiguration.setRequestEmail(requestEmail);
    log.info("Creating report configuration for user: {}", requestEmail);
    ReportConfiguration created = reportConfigurationService.createReportConfiguration(reportConfiguration);
    return ResponseEntity.ok(created);
  }

  @Authenticate
  @GetMapping
  public ResponseEntity<List<ReportConfiguration>> getMyReportConfigurations(HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Fetching report configurations for user: {}", requestEmail);
    List<ReportConfiguration> configs = reportConfigurationService.getReportConfigurationsByEmail(requestEmail);
    return ResponseEntity.ok(configs);
  }

  @Authenticate
  @PutMapping("/{id}")
  public ResponseEntity<ReportConfiguration> updateReportConfiguration(
      @PathVariable Long id, @RequestBody ReportConfiguration reportConfiguration, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    reportConfiguration.setRequestEmail(requestEmail);
    log.info("Updating report configuration id={} for user: {}", id, requestEmail);
    ReportConfiguration updated = reportConfigurationService.updateReportConfiguration(id, reportConfiguration);
    return ResponseEntity.ok(updated);
  }

  @Authenticate
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteReportConfiguration(@PathVariable Long id, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    log.info("Deleting report configuration id={} for user: {}", id, requestEmail);
    reportConfigurationService.deleteReportConfiguration(id);
    return ResponseEntity.noContent().build();
  }
}

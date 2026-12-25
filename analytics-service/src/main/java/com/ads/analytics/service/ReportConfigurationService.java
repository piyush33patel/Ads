package com.ads.analytics.service;

import com.ads.analytics.entity.ReportConfiguration;
import com.ads.analytics.repository.ReportConfigurationRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class ReportConfigurationService {

  private final ReportConfigurationRepository reportConfigurationRepository;

  public ReportConfigurationService(ReportConfigurationRepository reportConfigurationRepository) {
    this.reportConfigurationRepository = reportConfigurationRepository;
  }

  public ReportConfiguration createReportConfiguration(ReportConfiguration reportConfiguration) {
    return reportConfigurationRepository.save(reportConfiguration);
  }

  public List<ReportConfiguration> getAllReportConfigurations() {
    return reportConfigurationRepository.findAll();
  }

  public List<ReportConfiguration> getReportConfigurationsByEmail(String requestEmail) {
    return reportConfigurationRepository.findByRequestEmailOrderByCreatedAtDesc(requestEmail);
  }

  public Optional<ReportConfiguration> getReportConfigurationById(Long id) {
    return reportConfigurationRepository.findById(id);
  }

  public ReportConfiguration updateReportConfiguration(Long id, ReportConfiguration updatedConfiguration) {
    return reportConfigurationRepository.findById(id).map(existingConfig -> {
      existingConfig.setName(updatedConfiguration.getName());
      existingConfig.setQueryParamsJson(updatedConfiguration.getQueryParamsJson());
      existingConfig.setRequestEmail(updatedConfiguration.getRequestEmail());
      existingConfig.setDateRange(updatedConfiguration.getDateRange());
      return reportConfigurationRepository.save(existingConfig);
    }).orElseThrow(() -> new RuntimeException("Report Configuration not found with id " + id));
  }

  public void deleteReportConfiguration(Long id) {
    reportConfigurationRepository.deleteById(id);
  }
}

package com.ads.analytics.repository;

import com.ads.analytics.entity.ReportConfiguration;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportConfigurationRepository extends JpaRepository<ReportConfiguration, Long> {

  List<ReportConfiguration> findByRequestEmailOrderByCreatedAtDesc(String requestEmail);
  
}

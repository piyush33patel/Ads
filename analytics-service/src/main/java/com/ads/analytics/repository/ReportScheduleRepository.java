package com.ads.analytics.repository;

import com.ads.analytics.entity.ReportSchedule;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportScheduleRepository extends JpaRepository<ReportSchedule, Long> {

  List<ReportSchedule> findByRequestEmailOrderByCreatedAtDesc(String requestEmail);

  long countByRequestEmail(String requestEmail);

}

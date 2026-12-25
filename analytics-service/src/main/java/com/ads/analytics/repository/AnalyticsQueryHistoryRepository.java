package com.ads.analytics.repository;

import com.ads.analytics.entity.AnalyticsQueryHistory;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface AnalyticsQueryHistoryRepository extends
    JpaRepository<AnalyticsQueryHistory, Long> {

  List<AnalyticsQueryHistory> findByRequestEmailOrderByCreatedAtDesc(String requestEmail);

  Optional<AnalyticsQueryHistory> findByCorrelationId(String correlationId);

  @Modifying
  @Transactional
  @Query("DELETE FROM AnalyticsQueryHistory a WHERE a.createdAt < :cutoff")
  int deleteByCreatedAtBefore(@Param("cutoff") LocalDateTime cutoff);
}

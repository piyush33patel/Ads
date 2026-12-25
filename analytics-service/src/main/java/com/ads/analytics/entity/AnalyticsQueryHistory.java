package com.ads.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "analytics_query_history", indexes = {
    @Index(name = "idx_correlation_id", columnList = "correlation_id", unique = true),
    @Index(name = "idx_request_email", columnList = "request_email")
})
public class AnalyticsQueryHistory extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "correlation_id", nullable = false, length = 36)
  private String correlationId;

  @Column(name = "request_email", nullable = false)
  private String requestEmail;

  @Column(name = "path_email")
  private String pathEmail;

  @Column(name = "is_admin")
  private Boolean isAdmin;

  @Column(name = "query_params_json", columnDefinition = "TEXT")
  private String queryParamsJson;

  @Column(name = "prebid_qeid", length = 64)
  private String prebidQeid;

  @Column(name = "adx_qeid", length = 64)
  private String adxQeid;

  @Column(name = "aps_qeid", length = 64)
  private String apsQeid;

  @Column(name = "open_bidding_qeid", length = 64)
  private String openBiddingQeid;

  @Column(name = "prebid_insights_qeid", length = 64)
  private String prebidInsightsQeid;

  @Column(name = "total_impressions_qeid", length = 64)
  private String totalImpressionsQeid;

  @Column(name = "page_view_qeid", length = 64)
  private String pageViewQeid;

  @Column(name = "session_qeid", length = 64)
  private String sessionQeid;

  @Column(name = "ad_request_qeid", length = 64)
  private String adRequestQeid;

  // Serverless Stage-2 fusion query id. When set, replay reads its final result directly
  // instead of re-running the pipeline over the per-report qeids (UNLOAD have no result CSV).
  @Column(name = "serverless_final_qeid", length = 64)
  private String serverlessFinalQeid;

  @Column(name = "serverless_download_qeid", length = 64)
  private String serverlessDownloadQeid;

  @Column(name = "time_taken_ms")
  private Long timeTakenMs;

  @Column(name = "row_count", nullable = false)
  private Integer rowCount;

  @Column(name = "max_row_threshold_reached")
  private Boolean maxRowThresholdReached;
}

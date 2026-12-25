package com.ads.analytics.entity;

import com.ads.analytics.util.StringListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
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
@Table(name = "report_schedules")
public class ReportSchedule extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "name")
  private String name;

  @Column(name = "occurrence")
  private String occurrence;

  @Column(name = "selected_days")
  @Convert(converter = StringListConverter.class)
  private List<String> selectedDays;

  @Column(name = "schedule_time")
  private String scheduleTime;

  @Column(name = "emails")
  @Convert(converter = StringListConverter.class)
  private List<String> emails;

  @Column(name = "time_zone")
  private String timeZone;

  @Column(name = "request_email", nullable = false)
  private String requestEmail;

  @Column(name = "query_params_json", columnDefinition = "TEXT")
  private String queryParamsJson;

  @Column(name = "date_range")
  private String dateRange;

  @Column(name = "last_run_at")
  private Instant lastRunAt;
}

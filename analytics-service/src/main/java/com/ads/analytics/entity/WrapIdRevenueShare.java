package com.ads.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "revenue_wrap_id_share", uniqueConstraints = @UniqueConstraint(columnNames = {
    "wrapId"}))
@Getter
@Setter
@NoArgsConstructor
public class WrapIdRevenueShare extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(length = 100, nullable = false, unique = true)
  private String wrapId;

  @NotNull
  @Min(0)
  @Max(100)
  @Column(nullable = false)
  private Float revenueShare;

  @Min(0)
  @Column(nullable = false, columnDefinition = "FLOAT DEFAULT 0.0")
  private Float saasFee = 0.0f;
}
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
@Table(name = "revenue_bidder_wrap_id_share", uniqueConstraints = @UniqueConstraint(columnNames = {"wrapId",
    "bidderCode"}))
@Getter
@Setter
@NoArgsConstructor
public class BidderWrapIdRevenueShare extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(length = 100, nullable = false)
  private String wrapId;

  @NotNull
  @Column(length = 100, nullable = false)
  private String bidderCode;

  @NotNull
  @Min(0)
  @Max(100)
  @Column(nullable = false)
  private Float revenueShare;
}
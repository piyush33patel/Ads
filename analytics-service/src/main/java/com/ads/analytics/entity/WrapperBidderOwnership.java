package com.ads.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wrapper_bidder_ownerships", uniqueConstraints = @UniqueConstraint(columnNames = {
    "wrapper_id", "bidder_code"}))
@Getter
@Setter
@NoArgsConstructor
public class WrapperBidderOwnership extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(name = "wrapper_id", nullable = false, length = 100)
  private String wrapId;

  @NotNull
  @Column(name = "bidder_code", nullable = false, length = 100)
  private String bidderCode;

  @NotNull
  @Column(name = "is_platform_owner", nullable = false)
  private Boolean isPlatformOwner;
}
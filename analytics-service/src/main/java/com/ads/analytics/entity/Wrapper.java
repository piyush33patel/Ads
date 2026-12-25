package com.ads.analytics.entity;

import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.util.UrlConfigListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wrappers", uniqueConstraints = @UniqueConstraint(columnNames = {"wrapper_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Wrapper extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(name = "display_name", nullable = false)
  private String displayName;

  @NotNull
  @Column(name = "wrapper_id", nullable = false, unique = true)
  private String wrapperId;

  @Column(name = "network_code")
  private String networkCode;

  @Column(name = "client")
  private String client;

  @NotNull
  @Column(name = "urls", columnDefinition = "json")
  @Convert(converter = UrlConfigListConverter.class)
  private List<UrlConfig> urls;
}
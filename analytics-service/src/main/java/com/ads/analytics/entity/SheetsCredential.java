package com.ads.analytics.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sheets_credentials")
@Getter
@Setter
@NoArgsConstructor
public class SheetsCredential extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // unique keeps one row per app user; the upsert in SheetsAuthService relies on it
  @Column(name = "request_email", nullable = false, unique = true)
  private String requestEmail;

  @Column(name = "google_email")
  private String googleEmail;

  @Column(name = "access_token", columnDefinition = "TEXT")
  private String accessToken;

  @Column(name = "refresh_token", columnDefinition = "TEXT")
  private String refreshToken;

  @Column(name = "token_expiry")
  private LocalDateTime tokenExpiry;

}

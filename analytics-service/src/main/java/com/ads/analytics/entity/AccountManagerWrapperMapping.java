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
@Table(
    name = "account_manager_wrapper_mapping",
    uniqueConstraints = @UniqueConstraint(columnNames = {"email", "wrapper_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class AccountManagerWrapperMapping extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(length = 100, nullable = false)
  private String email;

  @NotNull
  @Column(length = 100, nullable = false)
  private String name;

  @NotNull
  @Column(name = "wrapper_id", nullable = false)
  private String wrapperId;
}
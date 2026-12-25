package com.ads.analytics.constant;

import lombok.Getter;

@Getter
public enum SecretDimension {
  ACCOUNT_MANAGER("accountManager"),
  CLIENT("client");

  private final String value;

  SecretDimension(String value) {
    this.value = value;
  }
}
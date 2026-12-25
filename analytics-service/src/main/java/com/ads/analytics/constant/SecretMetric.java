package com.ads.analytics.constant;

import lombok.Getter;

@Getter
public enum SecretMetric {
  CPM("cpm"),
  PAGE_RPM("pageRpm"),
  REVENUE("revenue"),
  SESSION_RPS("rps"),
  TIME_TO_RESPOND("timeToRespond"),
  FILL_RATE("fillRate"),
  EXTRAPOLATED_AD_REQUESTS("extrapolatedAdRequests");

  private final String value;

  SecretMetric(String value) {
    this.value = value;
  }
}
package com.ads.analytics.constant;

import lombok.Getter;

@Getter
public enum DeviceCategory {
  DESKTOP("Desktop"),
  SMARTPHONE("Smartphone"),
  TABLET("Tablet"),
  CONNECTED_TV("Connected TV"),
  OTHERS("Others");

  private final String value;

  DeviceCategory(String value) {
    this.value = value;
  }
}

package com.ads.analytics.constant;

public enum DateFormat {

  DEFAULT("yyyy-MM-dd");

  private final String value;

  DateFormat(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return value;
  }
}

package com.ads.analytics.constant;

import lombok.Getter;

@Getter
public enum FilterType {
  IS("is"),
  NOT("not"),
  BETWEEN("between"),
  IS_ANY_OF("isAnyOf"),
  IS_NONE_OF("isNoneOf"),
  CONTAINS("contains"),
  DOES_NOT_CONTAINS("doesNotContains");

  private final String value;

  FilterType(String value) {
    this.value = value;
  }

  public static FilterType fromValue(String value) {
    for (FilterType type : values()) {
      if (type.getValue().equalsIgnoreCase(value)) {
        return type;
      }
    }
    throw new IllegalArgumentException("Unknown FilterType: " + value);
  }
}
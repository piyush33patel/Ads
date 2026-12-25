package com.ads.analytics.model.metric;

import com.ads.analytics.model.Field;
import java.util.Map;
import java.util.Objects;


public class Metric extends Field {

  public String toSelect() {
    if (Objects.nonNull(tableAlias)) {
      return String.format("%s.%s AS \"%s\"", tableAlias, definition, label);
    }
    return String.format("%s AS \"%s\"", definition, label);
  }

  public String toSelect(Map<String, Object> params) {
    return toSelect();
  }

  public Metric withSuffix(String suffix) {
    this.label = this.label + suffix;
    return this;
  }
} 
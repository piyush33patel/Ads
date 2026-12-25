package com.ads.analytics.model.filter;


import com.ads.analytics.constant.FilterType;
import com.ads.analytics.constant.ReportType;
import java.util.List;
import java.util.Map;
import lombok.Getter;

public class Filter {

  @Getter
  private final String dimension;
  private final FilterType filterType;
  private final Map<String, Object> params;

  public Filter(ReportType reportType, String dimensionLabel, FilterType filterType,
      Map<String, Object> params) {
    this.dimension = dimensionLabel;
    this.filterType = filterType;
    this.params = params;
  }

  public String toSql() {
    return switch (filterType) {
      case IS -> String.format("(%s = '%s')", dimension, params.get("pattern"));
      case NOT -> String.format("NOT (%s = '%s')", dimension, params.get("pattern"));
      case BETWEEN -> String.format("(%s BETWEEN %s AND %s)", dimension, params.get("lowerBound"),
          params.get("upperBound"));
      case IS_ANY_OF -> formatIn(true);
      case IS_NONE_OF -> formatIn(false);
      case CONTAINS -> String.format("(%s LIKE '%%%s%%')", dimension, params.get("pattern"));
      case DOES_NOT_CONTAINS ->
          String.format("NOT (%s LIKE '%%%s%%')", dimension, params.get("pattern"));
    };
  }

  @SuppressWarnings("unchecked")
  private String formatIn(boolean inclusive) {
    List<String> list = (List<String>) params.getOrDefault("values", List.of());
    String formatted = String.join(", ", list.stream().map(s -> "'" + s + "'").toList());
    if (dimension.contains("date")) {
      formatted = String.join(", ", list);
    }
    return String.format("(%s %s IN (%s))", dimension, inclusive ? "" : "NOT", formatted);
  }
} 
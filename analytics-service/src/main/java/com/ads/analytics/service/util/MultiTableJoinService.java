package com.ads.analytics.service.util;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.factory.MetricFactory;
import com.ads.analytics.model.metric.Metric;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MultiTableJoinService {

  @Autowired
  private MetricFactory metricFactory;

  public String generateMultiTableJoinQuery(List<String> tableNames, List<String> dimensions, List<String> metrics, ReportType reportType, List<String> labelOnlyMetrics) {
    if (tableNames == null || tableNames.isEmpty()) {
      throw new IllegalArgumentException("Table names cannot be null or empty");
    }

    if (dimensions == null || dimensions.isEmpty()) {
      throw new IllegalArgumentException("Dimensions cannot be null or empty");
    }
    
    List<String> metricsAsLabels = (labelOnlyMetrics != null) ? labelOnlyMetrics : Collections.emptyList();

    StringBuilder queryBuilder = new StringBuilder();

    List<String> selectColumns = new ArrayList<>();
    String firstTableAlias = "table_A";

    for (String dimension : dimensions) {
      selectColumns.add(firstTableAlias + "." + dimension);
    }

    for (String metricName : metrics) {
      if (metricsAsLabels.contains(metricName)) {
        selectColumns.add(metricName);
      } else {
        try {
          Metric metric = (Metric) metricFactory.getReportTypeFieldInstance(metricName, reportType);
          Map<String, Object> params = new HashMap<>();
          selectColumns.add(metric.toSelect(params));
        } catch (Exception e) {
          log.warn("Could not resolve metric '{}' for report type '{}', using as-is.", metricName,
              reportType);
          selectColumns.add(metricName);
        }
      }
    }

    String selectClause = String.join(", ", selectColumns);
    queryBuilder.append("SELECT ").append(selectClause).append("\n");

    queryBuilder.append("FROM ").append(tableNames.get(0)).append(" AS ").append(firstTableAlias)
        .append("\n");

    for (int i = 1; i < tableNames.size(); i++) {
      String currentTableAlias = "table_" + (char) ('A' + i);
      queryBuilder.append("LEFT JOIN ").append(tableNames.get(i)).append(" AS ")
          .append(currentTableAlias);

      List<String> joinConditions = new ArrayList<>();
      for (String dimension : dimensions) {
        joinConditions.add(
            firstTableAlias + "." + dimension + " = " + currentTableAlias + "." + dimension);
      }

      queryBuilder.append(" ON ").append(String.join(" AND ", joinConditions)).append("\n");
    }

    String finalQuery = queryBuilder.toString().trim();
    log.info("Generated multi-table join query: {}", finalQuery);

    return finalQuery;
  }
}

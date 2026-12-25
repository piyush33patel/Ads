package com.ads.analytics.service.util;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.FilterType;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.factory.DimensionFactory;
import com.ads.analytics.factory.MetricFactory;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.model.filter.Filter;
import com.ads.analytics.model.metric.Metric;
import com.ads.analytics.util.DateUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@Scope(PROTOTYPE)
public class QueryBuilderService {

  /**
   * 1. Every Service should have an interface 2. Will be querying on only one table in this service
   * 3. Future QueryBuilderService will have joins and CTEs 4. So this will have: i) List of Filters
   * ii) Filter Object iii) List of Dimensions iv) Dimension Object v) Single Table vi) List of
   * Group By vii) Group By object(if actually needed)
   */

  @Autowired
  private DimensionFactory dimensionFactory;

  @Autowired
  private MetricFactory metricFactory;

  private ReportType reportType;
  private String table;
  private List<String> domains;
  private String idxStr = "";
  private String ctePrefix = "";

  private final List<Dimension> selectDimensions = new ArrayList<>();
  private final List<Metric> selectMetrics = new ArrayList<>();
  private final List<Filter> whereClauses = new ArrayList<>();
  private final List<String> leftJoins = new ArrayList<>();

  public QueryBuilderService init(ReportType reportType, String table, List<String> domains) {
    this.reportType = reportType;
    this.table = table;
    this.domains = domains;
    addDomainFilter();
    return this;
  }

  private void addDomainFilter() {
    Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance("domain",
        reportType);
    Map<String, Object> map = new HashMap<>();
    map.put("values", domains); // here domains can be hosts or wrapperIds
    whereClauses.add(new Filter(reportType, dimension.getDefinition(), FilterType.IS_ANY_OF, map));
  }

  public QueryBuilderService addEventFilter(String event) {
    Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance("event",
        reportType);
    Map<String, Object> map = new HashMap<>();
    map.put("pattern", event);
    whereClauses.add(new Filter(reportType, dimension.getDefinition(), FilterType.IS, map));
    return this;
  }

  public QueryBuilderService addIndexStr(String idxStr) {
    this.idxStr = idxStr;
    return this;
  }

  /**
   * Sets a leading {@code WITH ... AS (...)} CTE prefix, emitted before the SELECT. Used to attach the
   * name-resolution lookup for single-table reports that have no CTE of their own.
   */
  public QueryBuilderService withCtePrefix(String ctePrefix) {
    this.ctePrefix = ctePrefix;
    return this;
  }

  /** Adds a JOIN clause, emitted after {@code FROM <table>} and before the WHERE clause. */
  public QueryBuilderService addLeftJoin(String joinClause) {
    this.leftJoins.add(joinClause);
    return this;
  }

  public QueryBuilderService addDimensionList(List<String> dimensionNames) {
    for (String name : dimensionNames) {
      Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance(name,
          reportType);
      selectDimensions.add(dimension);
    }
    return this;
  }

  public QueryBuilderService addDimensionObject(Dimension dimension) {
    selectDimensions.add(dimension);
    return this;
  }

  public QueryBuilderService addMetrics(List<String> metricNames) {
    for (String name : metricNames) {
      Metric metric = (Metric) metricFactory.getReportTypeFieldInstance(name, reportType);
      selectMetrics.add(metric);
    }
    return this;
  }

  public QueryBuilderService addDateRangeFilter(Date dateFrom, Date dateTo) {
    Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance("date",
        reportType);
    Map<String, Object> map = new HashMap<>();
    map.put("lowerBound", DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT));
    map.put("upperBound", DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT));
    whereClauses.add(new Filter(reportType, dimension.getDefinition(), FilterType.BETWEEN, map));
    return this;
  }

  public QueryBuilderService addDateLookupFilter(List<Date> dates) {
    Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance("date",
        reportType);
    Map<String, Object> map = new HashMap<>();
    List<String> selectedList = new ArrayList<>();
    for (Date date : dates) {
      selectedList.add(DateUtil.formatDateToSqlString(date, DateFormat.DEFAULT));
    }
    map.put("values", selectedList);
    whereClauses.add(new Filter(reportType, dimension.getDefinition(), FilterType.IS_ANY_OF, map));
    return this;
  }

  public QueryBuilderService addPartitionDateFilter(Date dateFrom, Date dateTo) {
    Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance("partition_date",
        reportType);
    dateFrom = DateUtil.toDate(DateUtil.toLocalDate(dateFrom).minusDays(1));
    dateTo = DateUtil.toDate(DateUtil.toLocalDate(dateTo).plusDays(1));
    Map<String, Object> map = new HashMap<>();
    map.put("lowerBound", DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT));
    map.put("upperBound", DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT));
    whereClauses.add(new Filter(reportType, dimension.getDefinition(), FilterType.BETWEEN, map));
    return this;
  }

  public QueryBuilderService addFilterList(
      List<com.ads.analytics.dto.Filter> filters) {
    if (filters == null) {
      return this;
    }
    for (com.ads.analytics.dto.Filter dtoFilter : filters) {
      Dimension dimension = (Dimension) dimensionFactory.getReportTypeFieldInstance(
          dtoFilter.getDimension(), reportType);
      FilterType filterType = FilterType.fromValue(dtoFilter.getFilterType());
      Map<String, Object> params = new HashMap<>();
      if (dtoFilter.getPattern() != null) {
        params.put("pattern", dtoFilter.getPattern());
      }
      if (dtoFilter.getSelectFromList() != null && !dtoFilter.getSelectFromList().isEmpty()) {
        params.put("values", dtoFilter.getSelectFromList());
      }
      whereClauses.add(new Filter(reportType, dimension.getDefinition(), filterType, params));
    }
    return this;
  }

  public QueryBuilderService addFilterObject(Filter filter) {
    whereClauses.add(filter);
    return this;
  }

  public QueryBuilderService addGroupBy() {
    // group by dimensions already selected
    return this;
  }

  public String build() {
    Map<String, Object> params = new HashMap<>();
    params.put("domains", this.domains);

    String selectClause = String.join(", ",
        selectDimensions.stream().map(d -> d.toSelect(params)).toList())
        + (selectMetrics.isEmpty() ? "" : (selectDimensions.isEmpty() ? "" : ", ") +
        String.join(", ", selectMetrics.stream().map(m -> m.toSelect(params)).toList()));

    StringBuilder sb = new StringBuilder();

    sb.append(ctePrefix);
    sb.append("SELECT ").append(selectClause).append(" FROM ").append(table).append(" ")
        .append(idxStr).append(" ");
    for (String join : leftJoins) {
      sb.append(join).append(" ");
    }
    if (!whereClauses.isEmpty()) {
      sb.append("WHERE ")
          .append(String.join(" AND ", whereClauses.stream().map(Filter::toSql).toList()))
          .append(" ");
    }
    // Group by clause includes dimension groupBys only
    if (!selectDimensions.isEmpty()) {
      String groupBy = String.join(", ",
          selectDimensions.stream().map(Dimension::toGroupBy).toList());
      sb.append("GROUP BY ").append(groupBy);
    }
    // Order by clause for temporal dimensions (date, hour, month)
    if (!selectDimensions.isEmpty()) {
      List<Dimension> temporalDimensions = selectDimensions.stream().filter(
          d -> d.getLabel() != null && (d.getLabel().equals("date") || d.getLabel().equals("hour")
              || d.getLabel().equals("month"))).toList();
      if (!temporalDimensions.isEmpty()) {
        String orderBy = String.join(", ",
            temporalDimensions.stream().map(d -> d.getLabel() + " ASC").toList());
        sb.append(" ORDER BY ").append(orderBy);
      }
    }
    return sb.toString().trim();
  }
} 
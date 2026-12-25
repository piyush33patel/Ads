package com.ads.analytics.dto;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.util.DateUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QueryParams {

  private String reports;
  private String dateFrom;
  private String dateTo;
  private List<String> dates;
  private String query;
  private List<String> dimensions;
  private List<String> metrics;
  private String filters;
  private String timeZone;

  public List<ReportType> getReports() {
    if (reports == null || reports.isEmpty()) {
      return List.of();
    }
    return Arrays.stream(reports.split(","))
        .map(String::toUpperCase)
        .map(ReportType::valueOf)
        .toList();
  }

  public List<Filter> getFilters() {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      return objectMapper.readValue(filters, new TypeReference<>() {
      });
    } catch (JsonProcessingException e) {
      return null;
    }
  }

  public String getRawFilters() {
    return this.filters;
  }

  public Date getDateFrom() {
    if (Objects.nonNull(dateFrom)) {
      return DateUtil.parseDateFromString(dateFrom);
    }
    return null;
  }

  public Date getDateTo() {
    if (Objects.nonNull(dateTo)) {
      return DateUtil.parseDateFromString(dateTo);
    }
    return null;
  }

  public List<Date> getDates() {
    if (Objects.isNull(this.dates)) {
      return null;
    }
    List<Date> dates = new ArrayList<>();
    for (String date : this.dates) {
      dates.add(DateUtil.parseDateFromString(date));
    }
    return dates;
  }

  @Override
  public QueryParams clone() {
    return QueryParams.builder()
        .reports(this.reports)
        .dateFrom(this.dateFrom)
        .dateTo(this.dateTo)
        .dates(this.dates)
        .query(this.query)
        .dimensions(this.dimensions != null ? new ArrayList<>(this.dimensions) : null)
        .metrics(this.metrics != null ? new ArrayList<>(this.metrics) : null)
        .filters(this.filters)
        .timeZone(this.timeZone)
        .build();
  }

  @Override
  public String toString() {
    return "QueryParams(" +
        "reports=" + getReports() +
        ", dateFrom=" + dateFrom +
        ", dateTo=" + dateTo +
        ", query='" + query + '\'' +
        ", dimensions=" + dimensions +
        ", metrics=" + metrics +
        ", filters=" + getFilters() +
        ", timeZone='" + timeZone + '\'' +
        ')';
  }

}
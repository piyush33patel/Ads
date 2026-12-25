package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GlueTable.QUERY_BID_WON;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.factory.DimensionFactory;
import com.ads.analytics.factory.MetricFactory;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.model.dimension.aps.ClientDimension;
import com.ads.analytics.model.dimension.prebid.AccountManagerDimension;
import com.ads.analytics.model.dimension.prebid.BidderCodeDimension;
import com.ads.analytics.model.dimension.prebid.DateDimension;
import com.ads.analytics.model.dimension.prebid.DomainDimension;
import com.ads.analytics.model.dimension.prebid.HourDimension;
import com.ads.analytics.model.dimension.prebid.MonthDimension;
import com.ads.analytics.model.metric.Metric;
import com.ads.analytics.util.DateUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PrebidBaseStatementService {

  public static final String BASE_TABLE = "cte_" + QUERY_BID_WON;

  private static final String BASE_CTE_STRING = """
      WITH %s AS (
       SELECT
          datetime,
          won.domain AS "domain",
          rev.domain_display_name AS "domain_display_name",
          rev.client AS "client",
          rev.account_manager AS "account_manager",
          won.bidderCode "bidderCode",
          COALESCE((100-revenueShare)/100, 1.0) AS "multiplier"
          %s
       FROM query_bid_won AS won
          LEFT JOIN query_revenue_share_naming AS rev
            ON won.domain = rev.domain
          AND won.bidderCode = rev.bidderCode
          LEFT JOIN query_bidder_wrapper_ownership AS own
            ON won.domain = own.domain
          AND won.bidderCode = own.bidderCode
       WHERE won.domain IN (%s)
      		AND date(datetime) BETWEEN %s AND %s
      		AND partition_date BETWEEN %s AND %s
          AND won.event = 'bid_won'
       )""";

  @Autowired
  private ApplicationContext applicationContext;

  @Autowired
  private DimensionFactory dimensionFactory;

  @Autowired
  private MetricFactory metricFactory;

  public String getCteQueryStatement(List<String> domains, Date dateFrom, Date dateTo, List<Date> dates, List<String> dimensions, List<Filter> filters, List<String> metrics) {
    List<String> filterDimensions = getCteFilterDimensions(filters);
    List<String> cteDimensions = new ArrayList<>(getCteDimensions(dimensions));
    cteDimensions.addAll(filterDimensions);
    cteDimensions = cteDimensions.stream().distinct().toList();

    List<String> cteMetrics = getCteMetrics(metrics);
    String cteSelectClause = String.join(", ",
        Stream.concat(cteDimensions.stream(), cteMetrics.stream()).toList());

    if (!cteDimensions.isEmpty() || !cteMetrics.isEmpty()) {
      cteSelectClause = String.format(", %s", cteSelectClause);
    }
    String domain = domains.stream()
        .map(s -> "'" + s + "'")
        .collect(Collectors.joining(","));
    return getCteQueryString(cteSelectClause, domain, dateFrom, dateTo, dates);
  }

  private List<String> getCteFilterDimensions(List<Filter> filters) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(MonthDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DateDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(HourDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(BidderCodeDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(ClientDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(AccountManagerDimension.class).getLabel().toLowerCase()
    );
    List<String> remainingDimensions = new ArrayList<>();
    for (Filter filter : filters) {
      String dimension = filter.getDimension();
      if (alreadyPresentDimensions.contains(dimension.toLowerCase())) {
        continue;
      }
      Dimension dimensionObj = (Dimension) dimensionFactory.getReportTypeFieldInstance(dimension,
          ReportType.PREBID);
      remainingDimensions.add(dimensionObj.getColumn());
    }
    return remainingDimensions.stream().distinct().toList();
  }

  private List<String> getCteDimensions(List<String> dimensions) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(MonthDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DateDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(HourDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(BidderCodeDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(ClientDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(AccountManagerDimension.class).getLabel().toLowerCase()
    );
    List<String> remainingDimensions = new ArrayList<>();
    for (String dimension : dimensions) {
      if (alreadyPresentDimensions.contains(dimension.toLowerCase())) {
        continue;
      }
      Dimension dimensionObj = (Dimension) dimensionFactory.getReportTypeFieldInstance(dimension,
          ReportType.PREBID);
      remainingDimensions.add(dimensionObj.getColumn());
    }
    return remainingDimensions.stream().distinct().toList();
  }

  private List<String> getCteMetrics(List<String> metrics) {
    List<String> finalMetrics = new ArrayList<>();
    for (String metric : metrics) {
      Metric metricObj = (Metric) metricFactory.getReportTypeFieldInstance(metric,
          ReportType.PREBID);
      if (Objects.nonNull(metricObj.getColumn())) {
        finalMetrics.add(metricObj.getColumn());
      }
    }
    return finalMetrics.stream().distinct().toList();
  }

  private String getCteQueryString(String cteDimensions, String domains, Date dateFrom, Date dateTo, List<Date> dates) {
    if(Objects.nonNull(dates)) {
      dateFrom = Collections.min(dates);
      dateTo = Collections.max(dates);
    }
    String partDateFrom = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateFrom).minusDays(1), DateFormat.DEFAULT);
    String partDateTo = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateTo).plusDays(1), DateFormat.DEFAULT);
    return String.format(BASE_CTE_STRING, BASE_TABLE, cteDimensions, domains,
        DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT),
        DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT),
        partDateFrom, partDateTo);
  }

}
package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GlueTable.QUERY_PAGE_VIEW;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.factory.DimensionFactory;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.model.dimension.session.DateDimension;
import com.ads.analytics.model.dimension.session.DomainDimension;
import com.ads.analytics.model.dimension.session.MonthDimension;
import com.ads.analytics.util.DateUtil;
import com.ads.analytics.util.NameResolutionSqlUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SessionBaseStatementService {

  public static final String BASE_TABLE = "cte_" + QUERY_PAGE_VIEW;
  public static final String THIRTY_MINUTES = String.valueOf(30 * 60);

  private static final String BASE_CTE_STRING = """
      WITH ordered_events AS (
        SELECT
          sessionUuid,
          datetime,
          domain,
          to_unixTime(datetime) AS event_unix,
          ROW_NUMBER() OVER (PARTITION BY sessionUuid ORDER BY datetime) AS rn
          %s
        FROM query_page_view
        WHERE domain IN (%s)
          AND date(datetime) BETWEEN %s AND %s
          AND partition_date BETWEEN %s AND %s
          AND event = 'page_view'
      ),
      with_session_start AS (
        SELECT *,
          (
            SELECT MIN(e2.rn)
            FROM ordered_events e2
            WHERE e2.sessionUuid = e1.sessionUuid
              AND e2.rn <= e1.rn
              AND e2.event_unix >= e1.event_unix - %s
          ) AS session_start_rn
        FROM ordered_events e1
      ),
      %s AS (
          SELECT *,
          CONCAT(sessionUuid, '=', CAST(session_start_rn AS VARCHAR)) AS uq_session_rn
          FROM with_session_start
      ),
      %s
      """;

  @Autowired
  private ApplicationContext applicationContext;

  @Autowired
  private DimensionFactory dimensionFactory;

  @Autowired
  private NameResolutionSqlUtil nameResolutionSqlUtil;

  public String getCteQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<String> dimensions, List<Filter> filters, List<String> metrics) {
    List<String> filterDimensions = getCteFilterDimensions(filters);
    List<String> cteDimensions = new ArrayList<>(getCteDimensions(dimensions));
    cteDimensions.addAll(filterDimensions);
    cteDimensions = cteDimensions.stream().distinct().toList();

    String cteSelectClause = String.join(", ", cteDimensions);
    if (!cteDimensions.isEmpty()) {
      cteSelectClause = String.format(", %s", cteSelectClause);
    }

    String domain = domains.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));

    return getCteQueryString(cteSelectClause, domain, dateFrom, dateTo);
  }

  private List<String> getCteFilterDimensions(List<Filter> filters) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(MonthDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DateDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getLabel().toLowerCase()
    );
    List<String> remainingDimensions = new ArrayList<>();
    for (Filter filter : filters) {
      String dimension = filter.getDimension();
      if (alreadyPresentDimensions.contains(dimension.toLowerCase())) {
        continue;
      }
      Dimension dimensionObj = (Dimension) dimensionFactory.getReportTypeFieldInstance(dimension,
          ReportType.SESSION);
      remainingDimensions.add(dimensionObj.getColumn());
    }
    return remainingDimensions.stream().distinct().toList();
  }

  private List<String> getCteDimensions(List<String> dimensions) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(MonthDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DateDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getLabel().toLowerCase()
    );
    List<String> remainingDimensions = new ArrayList<>();
    for (String dimension : dimensions) {
      if (alreadyPresentDimensions.contains(dimension.toLowerCase())) {
        continue;
      }
      Dimension dimensionObj = (Dimension) dimensionFactory.getReportTypeFieldInstance(dimension,
          ReportType.SESSION);
      remainingDimensions.add(dimensionObj.getColumn());
    }
    return remainingDimensions.stream().distinct().toList();
  }

  private String getCteQueryString(String cteDimensions, String domains, Date dateFrom,
      Date dateTo) {
    String partDateFrom = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateFrom).minusDays(1), DateFormat.DEFAULT);
    String partDateTo = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateTo).plusDays(1), DateFormat.DEFAULT);

    return String.format(BASE_CTE_STRING,
        cteDimensions,
        domains,
        DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT),
        DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT),
        partDateFrom,
        partDateTo,
        THIRTY_MINUTES,
        BASE_TABLE,
        nameResolutionSqlUtil.domainHostNameCte());
  }

}
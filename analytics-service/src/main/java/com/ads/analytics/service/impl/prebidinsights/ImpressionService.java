package com.ads.analytics.service.impl.prebidinsights;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.service.util.QueryBuilderService;
import com.ads.analytics.util.DateUtil;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ImpressionService {

  public static final String IMPRESSIONS_AUCTION_END = "impressions_auction_end";

  private static final String CTE_STRING = """
      WITH impressions_table AS (
      	SELECT r.*
      	FROM bid_responses_final_table r
        WHERE EXISTS (
          SELECT 1
          FROM query_bid_won
          WHERE domain IN (%s)
            AND date(datetime) BETWEEN %s AND %s
            AND partition_date BETWEEN %s AND %s
            AND event = 'bid_won'
            AND requestId = r.requestId
        )
      )""";

  @Autowired
  private ApplicationContext applicationContext;

  public String getCteQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<String> dimensions, List<String> metrics, List<Filter> filters) {
    String domain = domains.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));
    String cteQueryString = getCteQueryString(domain, dateFrom, dateTo);

    String statement = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.PREBID_INSIGHTS, "impressions_table", domains)
        .addDimensionList(dimensions)
        .addMetrics(metrics)
        .addFilterList(filters)
        .build();

    return String.format("%s\n %s", cteQueryString, statement);
  }

  private String getCteQueryString(String domains, Date dateFrom, Date dateTo) {
    String partDateFrom = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateFrom).minusDays(1), DateFormat.DEFAULT);
    String partDateTo = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateTo).plusDays(1), DateFormat.DEFAULT);
    String dateFromStr = DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT);
    String dateToStr = DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT);

    return String.format(CTE_STRING, domains, dateFromStr, dateToStr, partDateFrom, partDateTo);
  }
}
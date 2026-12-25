package com.ads.analytics.service.impl.prebidinsights;

import static com.ads.analytics.constant.GlueTable.QUERY_AUCTION_END;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.factory.DimensionFactory;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.model.dimension.prebidinsights.AdUnitDimension;
import com.ads.analytics.model.dimension.prebidinsights.BidderCodeDimension;
import com.ads.analytics.model.dimension.prebidinsights.DomainDimension;
import com.ads.analytics.service.util.QueryBuilderService;
import com.ads.analytics.util.DateUtil;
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
public class UserIdService {

  public static final String USER_ID_SENT_TABLE = QUERY_AUCTION_END + "_eIds";

  private static final String CTE_STRING_1 = """
      user_id_table AS (
       SELECT eId, auctionId, domain %s
       FROM query_auction_end
           CROSS JOIN UNNEST(array_distinct(eIds)) AS t(eId)
       WHERE domain IN (%s)
           AND date(datetime) BETWEEN %s AND %s
           AND partition_date BETWEEN %s AND %s
           AND event = 'auction_end'
       )""";

  @Autowired
  private ApplicationContext applicationContext;

  @Autowired
  private DimensionFactory dimensionFactory;

  public String getCteQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<String> dimensions, List<String> metrics, List<Filter> filters) {
    if (dimensions.contains(applicationContext.getBean(BidderCodeDimension.class).getLabel())) {
      throw new IllegalArgumentException("Bidder code is not a valid dimension for User Ids.");
    }
    if (dimensions.contains(applicationContext.getBean(AdUnitDimension.class).getLabel())) {
      throw new IllegalArgumentException("Ad unit is not a valid dimension for User Ids.");
    }

    String domain = domains.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));
    String cteQueryString = getCteQueryString(dimensions, domain, dateFrom, dateTo);

    String statement = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.PREBID_INSIGHTS, "user_id_table", domains)
        .addDimensionList(dimensions)
        .addFilterList(filters)
        .addMetrics(metrics)
        .build();

    return String.format("%s, \n %s AS (%s)", cteQueryString, USER_ID_SENT_TABLE, statement);
  }

  private String getCteQueryString(List<String> dimensions, String domains, Date dateFrom,
      Date dateTo) {
    String partDateFrom = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateFrom).minusDays(1), DateFormat.DEFAULT);
    String partDateTo = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateTo).plusDays(1), DateFormat.DEFAULT);
    String dateFromStr = DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT);
    String dateToStr = DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT);

    String cteDimensions = "";
    if (!getCteDimensions(dimensions).isEmpty()) {
      cteDimensions = ", " + String.join(", ", getCteDimensions(dimensions));
    }

    return String.format(CTE_STRING_1, cteDimensions, domains, dateFromStr, dateToStr, partDateFrom,
        partDateTo);
  }

  private List<String> getCteDimensions(List<String> dimensions) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(DomainDimension.class).getColumn().toLowerCase()
    );
    List<String> remainingDimensions = new ArrayList<>();
    for (String dimension : dimensions) {
      if (alreadyPresentDimensions.contains(dimension.toLowerCase())) {
        continue;
      }
      Dimension dimensionObj = (Dimension) dimensionFactory.getReportTypeFieldInstance(dimension,
          ReportType.PREBID_INSIGHTS);
      remainingDimensions.add(dimensionObj.getColumn());
    }
    return remainingDimensions;
  }
}
package com.ads.analytics.service.impl.prebidinsights;

import static com.ads.analytics.constant.GlueTable.QUERY_AUCTION_END;

import com.ads.analytics.constant.DateFormat;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.factory.DimensionFactory;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.model.dimension.prebidinsights.AccountManagerDimension;
import com.ads.analytics.model.dimension.prebidinsights.AdUnitDimension;
import com.ads.analytics.model.dimension.prebidinsights.BidderCodeDimension;
import com.ads.analytics.model.dimension.prebidinsights.ClientDimension;
import com.ads.analytics.model.dimension.prebidinsights.DomainDimension;
import com.ads.analytics.model.dimension.prebidinsights.RefreshCountDimension;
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
public class AdRequestService {

  public static final String AD_REQUEST_TABLE = QUERY_AUCTION_END + "_ad_request";

  private static final String CTE_STRING_1 = """
      ad_requests AS (
       SELECT sample, auctionId, adUnit, domain %s
       FROM query_auction_end
           CROSS JOIN UNNEST(array_distinct(adUnits)) AS t(adUnit)
       WHERE domain IN (%s)
           AND date(datetime) BETWEEN %s AND %s
           AND partition_date BETWEEN %s AND %s
           AND event = 'auction_end'
       ),""";
  private static final String CTE_STRING_2 = """
      ad_request_refresh_table AS (
      	SELECT DISTINCT adUnit, sample, auctionId, refreshCount
      	FROM query_auction_end
      		CROSS JOIN UNNEST(adUnits, refreshCounts) AS t(adUnit, refreshCount)
      	WHERE domain IN (%s)
      		AND date(datetime) BETWEEN %s AND %s
      		AND partition_date BETWEEN %s AND %s
      		AND event = 'auction_end'
      ),""";
  private static final String CTE_STRING_3 = """
      ad_request_final_table AS (
        SELECT domain,
           T.auctionId,
           T.sample,
           T.adUnit AS "adUnit",
           S.refreshCount
           %s
        FROM ad_requests AS T
          JOIN ad_request_refresh_table AS S ON T.adUnit = S.adUnit
            AND T.auctionId = S.auctionId
      )""";

  @Autowired
  private ApplicationContext applicationContext;

  @Autowired
  private DimensionFactory dimensionFactory;

  public String getCteQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<String> dimensions, List<String> metrics, List<Filter> filters) {
    if (dimensions.contains(applicationContext.getBean(BidderCodeDimension.class).getLabel())) {
      throw new IllegalArgumentException("Bidder code is not a valid dimension for Ad Requests.");
    }
    List<String> filterDimensions = getCteFilterDimensions(filters);
    List<String> cteDimensions = new ArrayList<>(getCteDimensions(dimensions));
    cteDimensions.addAll(filterDimensions);
    cteDimensions = cteDimensions.stream().distinct().toList();
    String cteSelectClause = String.join(", ", cteDimensions);

    if (!cteDimensions.isEmpty()) {
      cteSelectClause = String.format(", %s", cteSelectClause);
    }
    String domain = domains.stream().map(s -> "'" + s + "'").collect(Collectors.joining(","));
    String cteQueryString = getCteQueryString(cteSelectClause, domain, dateFrom, dateTo);

    String statement = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.PREBID_INSIGHTS, "ad_request_final_table", domains)
        .addDimensionList(dimensions)
        .addFilterList(filters)
        .addMetrics(metrics)
        .build();

    return String.format("%s, \n %s AS (%s)", cteQueryString, AD_REQUEST_TABLE, statement);
  }

  private List<String> getCteDimensions(List<String> dimensions) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(AdUnitDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(RefreshCountDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(AccountManagerDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(ClientDimension.class).getColumn().toLowerCase()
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

  private List<String> getCteFilterDimensions(List<Filter> filters) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(DomainDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(AdUnitDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(RefreshCountDimension.class).getColumn().toLowerCase()
    );
    List<String> remainingDimensions = new ArrayList<>();
    for (Filter filter : filters) {
      String dimension = filter.getDimension();
      if (alreadyPresentDimensions.contains(dimension.toLowerCase())) {
        continue;
      }
      Dimension dimensionObj = (Dimension) dimensionFactory.getReportTypeFieldInstance(dimension,
          ReportType.PREBID_INSIGHTS);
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
    String dateFromStr = DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT);
    String dateToStr = DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT);

    return String.format(CTE_STRING_1, cteDimensions, domains, dateFromStr, dateToStr, partDateFrom,
        partDateTo) + String.format(CTE_STRING_2, domains, dateFromStr, dateToStr, partDateFrom,
        partDateTo) + String.format(CTE_STRING_3, cteDimensions);
  }
}
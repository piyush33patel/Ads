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
import com.ads.analytics.model.dimension.prebidinsights.MediaTypeDimension;
import com.ads.analytics.model.dimension.prebidinsights.RefreshCountDimension;
import com.ads.analytics.service.util.AthenaQueryService;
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
public class BidderRequestsService {

  public static final String BIDDER_REQUESTS_TABLE = QUERY_AUCTION_END + "_bidder_requests";

  private static final String CTE_STRING_1 = """
      bid_requests AS (
       	SELECT item, auctionId, domain %s
       	FROM (
       			SELECT bidderRequests, auctionId, domain %s
       			FROM query_auction_end
       			WHERE domain IN (%s)
       				AND date(datetime) BETWEEN %s AND %s
       				AND partition_date BETWEEN %s AND %s
       				AND event = 'auction_end'
       		)
       		CROSS JOIN UNNEST(bidderRequests) AS t(item)
       ),""";
  private static final String CTE_STRING_2 = """
      bid_request_table AS (
      	SELECT item.adUnit, auctionId, 'banner' AS mediaType, bidder AS "bidderCode", domain %s
      	FROM bid_requests
      		CROSS JOIN UNNEST(item.banner) AS b(bidder)
      ),""";
  private static final String CTE_STRING_3 = """
      bid_request_refresh_table AS (
      	SELECT DISTINCT adUnit, auctionId, refreshCount
      	FROM query_auction_end
      		CROSS JOIN UNNEST(adUnits, refreshCounts) AS t(adUnit, refreshCount)
      	WHERE domain IN (%s)
      		AND date(datetime) BETWEEN %s AND %s
      		AND partition_date BETWEEN %s AND %s
      		AND event = 'auction_end'
      ),""";
  private static final String CTE_STRING_4 = """
      bid_requests_final_table AS (
       SELECT bidderCode,
          T.auctionId AS "auctionId",
          T.adUnit AS "adUnit",
          mediaType,
          refreshCount,
          domain %s
       FROM bid_request_table AS T
       	JOIN bid_request_refresh_table AS S ON T.adUnit = S.adUnit
       	  AND T.auctionId = S.auctionId
      )""";

  @Autowired
  private ApplicationContext applicationContext;

  @Autowired
  private DimensionFactory dimensionFactory;

  @Autowired
  private AthenaQueryService athenaQueryManagerService;

  private List<String> getCteDimensions(List<String> dimensions) {
    List<String> alreadyPresentDimensions = List.of(
        applicationContext.getBean(AdUnitDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(RefreshCountDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(MediaTypeDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(BidderCodeDimension.class).getColumn().toLowerCase()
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
        applicationContext.getBean(BidderCodeDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(DomainDimension.class).getLabel().toLowerCase(),
        applicationContext.getBean(AdUnitDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(RefreshCountDimension.class).getColumn().toLowerCase(),
        applicationContext.getBean(MediaTypeDimension.class).getColumn().toLowerCase()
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

  public String getCteQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<String> dimensions, List<String> metrics, List<Filter> filters) {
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
        .init(ReportType.PREBID_INSIGHTS, "bid_requests_final_table", domains)
        .addDimensionList(dimensions)
        .addMetrics(metrics)
        .addFilterList(filters)
        .build();

    return String.format("%s, \n %s AS (%s)", cteQueryString, BIDDER_REQUESTS_TABLE, statement);
  }

  private String getCteQueryString(String cteDimensions, String domains, Date dateFrom,
      Date dateTo) {
    String partDateFrom = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateFrom).minusDays(1), DateFormat.DEFAULT);
    String partDateTo = DateUtil.formatDateToSqlString(
        DateUtil.toLocalDate(dateTo).plusDays(1), DateFormat.DEFAULT);
    String dateFromStr = DateUtil.formatDateToSqlString(dateFrom, DateFormat.DEFAULT);
    String dateToStr = DateUtil.formatDateToSqlString(dateTo, DateFormat.DEFAULT);

    return
        String.format(CTE_STRING_1, cteDimensions, cteDimensions, domains, dateFromStr, dateToStr,
            partDateFrom, partDateTo) + String.format(CTE_STRING_2, cteDimensions) + String.format(
            CTE_STRING_3, domains, dateFromStr, dateToStr, partDateFrom, partDateTo)
            + String.format(
            CTE_STRING_4, cteDimensions);
  }
}
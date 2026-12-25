package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.OPEN_BIDDING_REPORTING;

import com.ads.analytics.constant.Number;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.model.dimension.openbidding.DomainDimension;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.util.AthenaQueryService;
import com.ads.analytics.service.util.AthenaTypedResult;
import com.ads.analytics.service.util.QueryBuilderService;
import com.ads.analytics.util.NameResolutionSqlUtil;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Slf4j
@Service(OPEN_BIDDING_REPORTING)
public class OpenBiddingReportingService implements IReportingService {

  public static final String TABLE = "open_bidding_replication";
  private final AthenaQueryService athenaQueryManagerService;
  private final ApplicationContext applicationContext;

  public OpenBiddingReportingService(AthenaQueryService athenaQueryManagerService,
      ApplicationContext applicationContext) {
    this.athenaQueryManagerService = athenaQueryManagerService;
    this.applicationContext = applicationContext;
  }

  @Override
  public String getQueryStatement(List<String> wrapperIds, Date dateFrom, Date dateTo,
      List<Date> dates, List<String> dimensions, List<String> metrics, List<Filter> filters) {
    QueryBuilderService qbs = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.OPEN_BIDDING, TABLE, wrapperIds)
        .addDimensionList(dimensions)
        .addMetrics(metrics)
        .addFilterList(filters);

    if (Objects.isNull(dates)) {
      qbs = qbs.addDateRangeFilter(dateFrom, dateTo);
    } else {
      qbs = qbs.addDateLookupFilter(dates);
    }
    NameResolutionSqlUtil nameSql = applicationContext.getBean(NameResolutionSqlUtil.class);
    qbs = qbs.withCtePrefix(nameSql.wrapIdNameCteWith()).addLeftJoin(nameSql.wrapIdNameJoin(TABLE));
    return qbs.build();
  }

  @Override
  public ReportFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    String statement = getFetchStatement(domains, queryParams);

    AthenaTypedResult<AnalyticsRowDto> athenaResult = athenaQueryManagerService.executeQuery(
        statement, true, Number.FOUR * Number.TEN, AnalyticsRowDto::new);
    // The wrapId is resolved to the display name in SQL via the name_by_wrapid join
    return new ReportFetchResult(athenaResult.rows(), athenaResult.queryExecutionId());
  }

  public String getFetchStatement(List<WrapperDto> domains, QueryParams queryParams) {
    List<Filter> clonedFilters = queryParams.getFilters().stream()
        .map(Filter::clone)
        .collect(Collectors.toList());

    return getQueryStatement(WrapperService.getWrapperIdsFromWrapper(domains),
        queryParams.getDateFrom(), queryParams.getDateTo(), queryParams.getDates(),
        queryParams.getDimensions(), queryParams.getMetrics(),
        fixDomainFilter(clonedFilters, domains));
  }

  private List<Filter> fixDomainFilter(List<Filter> filters, List<WrapperDto> domains) {
    Map<String, String> lookup = domains.stream()
        .collect(Collectors.toMap(WrapperDto::getDisplayName, WrapperDto::getWrapperId));
    for (Filter filter : filters) {
      if (filter.getDimension()
          .equals(applicationContext.getBean(DomainDimension.class).getLabel())) {
        filter.setSelectFromList(filter.getSelectFromList().stream().map(lookup::get).toList());
      }
    }
    return filters;
  }
}
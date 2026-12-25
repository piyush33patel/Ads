package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.PREBID_REPORTING;

import com.ads.analytics.constant.Number;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.util.AthenaQueryService;
import com.ads.analytics.service.util.AthenaTypedResult;
import com.ads.analytics.service.util.QueryBuilderService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Slf4j
@Service(PREBID_REPORTING)
public class PrebidReportingService implements IReportingService {

  private final AthenaQueryService athenaQueryManagerService;
  private final ApplicationContext applicationContext;
  private final PrebidBaseStatementService baseStatementService;

  public PrebidReportingService(AthenaQueryService athenaQueryManagerService,
      ApplicationContext applicationContext, PrebidBaseStatementService baseStatementService) {
    this.athenaQueryManagerService = athenaQueryManagerService;
    this.applicationContext = applicationContext;
    this.baseStatementService = baseStatementService;
  }

  @Override
  public String getQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<Date> dates, List<String> dimensions, List<String> metrics, List<Filter> filters) {
    int n = Integer.parseInt(domains.getFirst());
    List<String> hostNames = new ArrayList<>(domains.subList(1, 1 + n));
    List<String> displayNames = new ArrayList<>(domains.subList(1 + n, domains.size()));

    QueryBuilderService qbs = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.PREBID, PrebidBaseStatementService.BASE_TABLE, displayNames)
        .addDimensionList(dimensions)
        .addMetrics(metrics)
        .addFilterList(filters);

    if (Objects.isNull(dates)) {
      qbs = qbs.addDateRangeFilter(dateFrom, dateTo);
    } else {
      qbs = qbs.addDateLookupFilter(dates);
    }
    String statement = qbs.build();

    statement = String.format("%s\n%s",
        baseStatementService.getCteQueryStatement(hostNames, dateFrom, dateTo, dates, dimensions,
            filters, metrics), statement);

    return statement;
  }

  @Override
  public ReportFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    String statement = getFetchStatement(domains, queryParams);

    AthenaTypedResult<AnalyticsRowDto> athenaResult = athenaQueryManagerService.executeQuery(
        statement, true, Number.FOUR * Number.TEN, AnalyticsRowDto::new);
    return new ReportFetchResult(athenaResult.rows(), athenaResult.queryExecutionId());
  }

  public String getFetchStatement(List<WrapperDto> domains, QueryParams queryParams) {
    List<Filter> clonedFilters = queryParams.getFilters().stream()
        .map(Filter::clone)
        .toList();

    List<String> hostNames = WrapperService.getHostsFromWrapper(domains);
    List<String> displayNames = WrapperService.getDisplayNamesFromWrapper(domains);
    List<String> combined = new ArrayList<>();
    combined.add(String.valueOf(hostNames.size()));
    combined.addAll(hostNames);
    combined.addAll(displayNames);

    return getQueryStatement(combined, queryParams.getDateFrom(),
        queryParams.getDateTo(), queryParams.getDates(), queryParams.getDimensions(),
        queryParams.getMetrics(), clonedFilters);
  }

}
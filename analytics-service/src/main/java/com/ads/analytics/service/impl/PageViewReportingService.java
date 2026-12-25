package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.PAGE_VIEW_REPORTING;

import com.ads.analytics.constant.Event;
import com.ads.analytics.constant.GlueTable;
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
import com.ads.analytics.util.NameResolutionSqlUtil;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Slf4j
@Service(PAGE_VIEW_REPORTING)
public class PageViewReportingService implements IReportingService {

  private final AthenaQueryService athenaQueryManagerService;
  private final ApplicationContext applicationContext;

  public PageViewReportingService(AthenaQueryService athenaQueryManagerService,
      ApplicationContext applicationContext) {
    this.athenaQueryManagerService = athenaQueryManagerService;
    this.applicationContext = applicationContext;
  }

  @Override
  public String getQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<Date> dates, List<String> dimensions, List<String> metrics, List<Filter> filters) {
    QueryBuilderService qbs = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.PAGE_VIEW, GlueTable.QUERY_PAGE_VIEW, domains)
        .addDimensionList(dimensions)
        .addMetrics(metrics)
        .addFilterList(filters)
        .addEventFilter(Event.PAGE_VIEW);

    if (Objects.isNull(dates)) {
      qbs = qbs.addDateRangeFilter(dateFrom, dateTo).addPartitionDateFilter(dateFrom, dateTo);
    } else {
      qbs = qbs.addDateLookupFilter(dates)
          .addPartitionDateFilter(Collections.min(dates), Collections.max(dates));
    }
    NameResolutionSqlUtil nameSql = applicationContext.getBean(NameResolutionSqlUtil.class);
    qbs = qbs.withCtePrefix(nameSql.domainHostNameCteWith())
        .addLeftJoin(nameSql.domainHostNameJoin(GlueTable.QUERY_PAGE_VIEW));

    return qbs.build();
  }

  @Override
  public ReportFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    String statement = getFetchStatement(domains, queryParams);

    AthenaTypedResult<AnalyticsRowDto> athenaResult = athenaQueryManagerService.executeQuery(
        statement, true, Number.SIX * Number.TEN, AnalyticsRowDto::new);
    return new ReportFetchResult(athenaResult.rows(), athenaResult.queryExecutionId());
  }

  /**
   * SQL for this report (extracted from {@link #fetchReport}); used by the serverless UNLOAD path.
   */
  public String getFetchStatement(List<WrapperDto> domains, QueryParams queryParams) {
    List<Filter> clonedFilters = queryParams.getFilters().stream()
        .map(Filter::clone)
        .toList();

    return getQueryStatement(WrapperService.getDisplayNamesFromWrapper(domains),
        queryParams.getDateFrom(), queryParams.getDateTo(), queryParams.getDates(),
        queryParams.getDimensions(), queryParams.getMetrics(), clonedFilters);
  }

}

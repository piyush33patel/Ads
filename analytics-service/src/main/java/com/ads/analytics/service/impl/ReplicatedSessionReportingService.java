package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.REPLICATED_SESSION_REPORTING;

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
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

/**
 * Reports sessions from the replicated session_replication table (Parquet data written by
 * SessionReplicationService) instead of scanning the raw event logs like SessionReportingService.
 * The replicated data is pre-normalized and keyed by wrapper display name in the domain column, so
 * queries here are flat aggregations without CTEs or domain alias mapping. Data freshness is bound
 * to the session replication cron.
 */
@Slf4j
@Service(REPLICATED_SESSION_REPORTING)
public class ReplicatedSessionReportingService implements IReportingService {

  public static final String TABLE = "session_replication";

  private final AthenaQueryService athenaQueryManagerService;
  private final ApplicationContext applicationContext;

  public ReplicatedSessionReportingService(AthenaQueryService athenaQueryManagerService,
      ApplicationContext applicationContext) {
    this.athenaQueryManagerService = athenaQueryManagerService;
    this.applicationContext = applicationContext;
  }

  @Override
  public String getQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<Date> dates, List<String> dimensions, List<String> metrics, List<Filter> filters) {
    QueryBuilderService qbs = applicationContext.getBean(QueryBuilderService.class)
        .init(ReportType.REPLICATED_SESSION, TABLE, domains).addDimensionList(dimensions)
        .addMetrics(metrics).addFilterList(filters);

    if (Objects.isNull(dates)) {
      qbs = qbs.addDateRangeFilter(dateFrom, dateTo);
    } else {
      qbs = qbs.addDateLookupFilter(dates);
    }

    return qbs.build();
  }

  @Override
  public ReportFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    String statement = getFetchStatement(domains, queryParams);

    AthenaTypedResult<AnalyticsRowDto> athenaResult = athenaQueryManagerService.executeQuery(
        statement, true, Number.FOUR * Number.TEN, AnalyticsRowDto::new);
    return new ReportFetchResult(athenaResult.rows(), athenaResult.queryExecutionId());
  }

  /**
   * SQL for this report (extracted from {@link #fetchReport}); used by the serverless UNLOAD path.
   */
  public String getFetchStatement(List<WrapperDto> domains, QueryParams queryParams) {
    List<Filter> clonedFilters = queryParams.getFilters().stream().map(Filter::clone)
        .collect(Collectors.toList());

    return getQueryStatement(WrapperService.getDisplayNamesFromWrapper(domains),
        queryParams.getDateFrom(), queryParams.getDateTo(), queryParams.getDates(),
        queryParams.getDimensions(), queryParams.getMetrics(), clonedFilters);
  }
}

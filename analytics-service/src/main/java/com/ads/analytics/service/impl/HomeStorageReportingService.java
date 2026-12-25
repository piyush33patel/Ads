package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.HOME_STORAGE_REPORTING;

import com.ads.analytics.constant.Number;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.model.dimension.homestorage.HomeStorageDurationDimension;
import com.ads.analytics.model.dimension.homestorage.HomeStorageTypeDimension;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.util.AthenaTypedResult;
import com.ads.analytics.service.util.AthenaQueryService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Slf4j
@Service(HOME_STORAGE_REPORTING)
public class HomeStorageReportingService implements IReportingService {

  private final AthenaQueryService athenaQueryManagerService;
  private final ApplicationContext applicationContext;

  public HomeStorageReportingService(AthenaQueryService athenaQueryManagerService,
      ApplicationContext applicationContext) {
    this.athenaQueryManagerService = athenaQueryManagerService;
    this.applicationContext = applicationContext;
  }

  @Override
  public String getQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<Date> dates, List<String> dimensions, List<String> metrics, List<Filter> filters) {
    String query = "SELECT %s FROM query_home_storage WHERE homeStorageDuration='%s' AND homeStorageType='%s' AND domain IN (%s)";
    List<String> fields = new ArrayList<>(dimensions);
    fields.addAll(metrics);
    String statement = String.format(query, String.join(",", fields),
        getHomeStorageDuration(filters), getHomeStorageType(filters),
        domains.stream().map(s -> "'" + s + "'").collect(Collectors.joining(",")));
    log.info("Query Statement={}", statement);
    return statement;
  }

  @Override
  public ReportFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    String statement = getQueryStatement(WrapperService.getDisplayNamesFromWrapper(domains),
        Date.from(Instant.now()), Date.from(Instant.now()), queryParams.getDates(),
        queryParams.getDimensions(), queryParams.getMetrics(), queryParams.getFilters());

    AthenaTypedResult<AnalyticsRowDto> athenaResult = athenaQueryManagerService.executeQuery(
        statement, true, Number.FOUR * Number.TEN, AnalyticsRowDto::new);
    return new ReportFetchResult(athenaResult.rows(), athenaResult.queryExecutionId());
  }


  private String getHomeStorageDuration(List<Filter> filters) {
    String label = applicationContext.getBean(HomeStorageDurationDimension.class).getLabel();
    for (Filter filter : filters) {
      if (filter.getDimension().equalsIgnoreCase(label)) {
        return filter.getPattern();
      }
    }
    throw new RuntimeException("No homeStorageDuration found");
  }

  private String getHomeStorageType(List<Filter> filters) {
    String label = applicationContext.getBean(HomeStorageTypeDimension.class).getLabel();
    for (Filter filter : filters) {
      if (filter.getDimension().equalsIgnoreCase(label)) {
        return filter.getPattern();
      }
    }
    throw new RuntimeException("No homeStorageType found");
  }

}
package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.BID_LOGS_BUCKET;
import static com.ads.analytics.constant.GenericConstants.SESSION_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.SESSION_REPORTING;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.SessionReplicationDto;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.IReplicationService;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.util.ReplicationHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Replicates session data to S3 in Parquet format. This service queries Athena through
 * {@link IReportingService} (the {@code SESSION_REPORTING} bean) for the {@code sessions} metric
 * broken down by the configured dimensions.
 */
@Service(SESSION_REPLICATION)
@Slf4j
public class SessionReplicationService implements IReplicationService {

  private final IReportingService sessionReportingService;
  private final WrapperService wrapperService;
  private final ReplicationHelper replicationHelper;
  private final ObjectMapper objectMapper;

  private static final String S3_PREFIX = "session-replication";
  private static final String FILE_NAME = "session-data.parquet";
  private static final String EMPTY_FILTERS = "[]";
  private static final String REPORTS = "session";

  private static final List<String> DIMENSIONS = List.of("browserCategory", "country", "date",
      "deviceCategory", "domain", "operatingSystem");
  private static final List<String> METRICS = List.of("sessions");

  public SessionReplicationService(
      @Qualifier(SESSION_REPORTING) IReportingService sessionReportingService,
      WrapperService wrapperService, ReplicationHelper replicationHelper,
      ObjectMapper objectMapper) {
    this.sessionReportingService = sessionReportingService;
    this.wrapperService = wrapperService;
    this.replicationHelper = replicationHelper;
    this.objectMapper = objectMapper;
  }

  @Override
  public void replicate(LocalDate dateFrom, LocalDate dateTo) {
    try {
      log.info("Starting Session replication from {} to {}", dateFrom, dateTo);

      List<Map<String, Object>> sessionReport = fetchReport(dateFrom, dateTo);
      storeReport(sessionReport);

      log.info("Session replication completed successfully");
    } catch (Exception e) {
      log.error("Session replication failed with exception={}", ExceptionUtils.getStackTrace(e));
      throw new RuntimeException(e);
    }
  }

  private List<Map<String, Object>> fetchReport(LocalDate dateFrom, LocalDate dateTo) {
    List<WrapperDto> domains = wrapperService.getAllWrappers();

    QueryParams queryParams = QueryParams.builder().reports(REPORTS)
        .dateFrom(dateFrom.format(DateTimeFormatter.ISO_LOCAL_DATE))
        .dateTo(dateTo.format(DateTimeFormatter.ISO_LOCAL_DATE)).dimensions(DIMENSIONS)
        .metrics(METRICS).filters(EMPTY_FILTERS).build();

    ReportFetchResult fetchResult = sessionReportingService.fetchReport(domains, queryParams);
    return convertRowsToMaps(fetchResult.rows());
  }

  @SuppressWarnings("unchecked")
  private List<Map<String, Object>> convertRowsToMaps(List<AnalyticsRowDto> rows) {
    return rows.stream().map(row -> (Map<String, Object>) objectMapper.convertValue(row, Map.class))
        .collect(Collectors.toList());
  }

  private void storeReport(List<Map<String, Object>> sessionReport) {
    if (sessionReport == null || sessionReport.isEmpty()) {
      log.info("No records to upload for Session replication");
      return;
    }

    log.info("Storing {} records to S3", sessionReport.size());
    replicationHelper.groupByDateAndUploadToS3(sessionReport, SessionReplicationDto.class,
        BID_LOGS_BUCKET, S3_PREFIX, FILE_NAME);
  }
}

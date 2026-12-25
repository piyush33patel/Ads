package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.BID_LOGS_BUCKET;
import static com.ads.analytics.constant.GenericConstants.HOME_STORAGE_FILES_PREFIX;
import static com.ads.analytics.constant.GenericConstants.HOME_STORAGE_REPLICATION;

import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.model.dimension.homestorage.HomeStorageDurationDimension;
import com.ads.analytics.model.dimension.homestorage.HomeStorageTypeDimension;
import com.ads.analytics.service.IReplicationService;
import com.ads.analytics.util.ReplicationHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service(HOME_STORAGE_REPLICATION)
@Slf4j
public class HomeStorageReplicationService implements IReplicationService {

  private final AnalyticsService analyticsService;
  private final ReplicationHelper replicationHelper;
  private final ObjectMapper objectMapper;
  private final HomeStorageDurationDimension durationDimension;
  private final HomeStorageTypeDimension typeDimension;

  private static final Map<String, String> mapping = new HashMap<>();

  public HomeStorageReplicationService(ReplicationHelper replicationHelper,
      AnalyticsService analyticsService, ObjectMapper objectMapper,
      HomeStorageDurationDimension homeStorageDurationDimension,
      HomeStorageTypeDimension homeStorageTypeDimension) {
    this.analyticsService = analyticsService;
    this.replicationHelper = replicationHelper;
    this.objectMapper = objectMapper;
    this.durationDimension = homeStorageDurationDimension;
    this.typeDimension = homeStorageTypeDimension;
  }

  @Override
  public void replicate(QueryParams queryParams, String duration, String storageType) {
    AnalyticsResponseDto response = analyticsService.getResults("", true, "admin", queryParams);
    List<AnalyticsRowDto> rows = response.getData();
    List<Map<String, Object>> rowsAsMap = convertRowsToMaps(rows);
    replicationHelper.addConstantColumn(rowsAsMap, durationDimension.getLabel(), duration);
    replicationHelper.addConstantColumn(rowsAsMap, typeDimension.getLabel(), storageType);
    storeReport(rowsAsMap, String.format("%s-%s.parquet", duration, storageType));
  }

  @SuppressWarnings("unchecked")
  private List<Map<String, Object>> convertRowsToMaps(List<AnalyticsRowDto> rows) {
    return rows.stream()
        .map(row -> objectMapper.convertValue(row, Map.class))
        .map(map -> (Map<String, Object>) map)
        .collect(Collectors.toList());
  }

  private void storeReport(List<Map<String, Object>> gamReport, String fileName) {
    if (gamReport == null || gamReport.isEmpty()) {
      log.info("No records to upload for Home Storage replication");
      return;
    }
    log.info("Storing home storage replication {} records to S3", gamReport.size());

    // Use ReplicationHelper to group by date and upload
    replicationHelper.uploadToS3(gamReport, BID_LOGS_BUCKET, HOME_STORAGE_FILES_PREFIX,
        fileName);
  }

}
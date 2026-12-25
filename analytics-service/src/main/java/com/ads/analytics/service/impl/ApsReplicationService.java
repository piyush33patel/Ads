package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.BID_LOGS_BUCKET;
import static com.ads.analytics.constant.GenericConstants.APS_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.WRAP_ID_CATEGORY;

import com.ads.analytics.dto.ApsReplicationDto;
import com.ads.analytics.entity.GamCredential;
import com.ads.analytics.repository.GamCredentialRepository;
import com.ads.analytics.service.GamIntegrationService;
import com.ads.analytics.service.IReplicationService;
import com.ads.analytics.service.util.AdManagerService;
import com.ads.analytics.util.DataMassagerUtil;
import com.ads.analytics.util.ReplicationHelper;
import com.google.api.ads.admanager.axis.v202602.Column;
import com.google.api.ads.admanager.axis.v202602.Dimension;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;

@Service(APS_REPLICATION)
@Slf4j
public class ApsReplicationService implements IReplicationService {

  private final AdManagerService adManagerService;
  private final ReplicationHelper replicationHelper;
  private final GamIntegrationService gamIntegrationService;

  private static final String S3_PREFIX = "aps-replication";
  private static final String FILE_NAME = "aps-data.parquet";
  private static final Map<String, String> mapping = new HashMap<>();
  private static final String ORDER_NAME = "APS_UAM_ORDER_ALL_SIZES_V2";
  private final String PLATFORM_NETWORK_CODE = "22106938864";

  static {
    mapping.put("Dimension.DATE", "date");
    mapping.put("Dimension.AD_UNIT_NAME", "adUnit");
    mapping.put("Dimension.COUNTRY_CODE", "country");
    mapping.put("Dimension.CUSTOM_CRITERIA", "wrapId");

    mapping.put("Column.TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS", "impressions");
    mapping.put("Column.TOTAL_LINE_ITEM_LEVEL_CPM_AND_CPC_REVENUE", "revenue");
  }

  public ApsReplicationService(AdManagerService adManagerService,
      ReplicationHelper replicationHelper, GamCredentialRepository gamCredentialRepository,
      GamIntegrationService gamIntegrationService) {
    this.adManagerService = adManagerService;
    this.replicationHelper = replicationHelper;
    this.gamIntegrationService = gamIntegrationService;
  }

  public void replicate(LocalDate dateFrom, LocalDate dateTo) {
    try {
      GamCredential credential = gamIntegrationService.findByNetworkCode(PLATFORM_NETWORK_CODE)
          .orElseThrow();
      adManagerService.initWithOAuthToken(credential);
      log.info("Initialised session for APS network {}", PLATFORM_NETWORK_CODE);
      log.info("Starting APS replication from {} to {}", dateFrom, dateTo);

      List<Map<String, Object>> gamReport = fetchAndProcessReport(dateFrom, dateTo);
      storeReport(gamReport);

      log.info("APS replication completed successfully");
    } catch (Exception e) {
      log.error("APS replication failed with exception={}", ExceptionUtils.getStackTrace(e));
      throw new RuntimeException(e);
    }
  }

  private List<Map<String, Object>> fetchAndProcessReport(LocalDate dateFrom, LocalDate dateTo)
      throws Exception {
    List<Map<String, String>> rawReport = fetch(dateFrom, dateTo);
    List<Map<String, Object>> processedReport = DataMassagerUtil.convertList(
        DataMassagerUtil.remapKeys(rawReport, mapping));

    replicationHelper.removeColumns(processedReport,
        "Dimension.AD_UNIT_ID",
        "Dimension.CUSTOM_TARGETING_VALUE_ID");
    refactorWrapId(processedReport);
    cleanAdUnitName(processedReport);

    return processedReport;
  }

  private void storeReport(List<Map<String, Object>> gamReport) {
    if (gamReport == null || gamReport.isEmpty()) {
      log.info("No records to upload for APS replication");
      return;
    }

    log.info("Storing {} records to S3", gamReport.size());

    // Use ReplicationHelper to group by date and upload
    replicationHelper.groupByDateAndUploadToS3(
        gamReport,
        ApsReplicationDto.class,
        BID_LOGS_BUCKET,
        S3_PREFIX,
        FILE_NAME);
  }

  private List<Map<String, String>> fetch(LocalDate dateFrom, LocalDate dateTo) throws Exception {
    Dimension[] dimensions = {
        Dimension.fromValue(Dimension._DATE),
        Dimension.fromValue(Dimension._CUSTOM_CRITERIA),
        Dimension.fromValue(Dimension._AD_UNIT_NAME),
        Dimension.fromValue(Dimension._COUNTRY_CODE)
    };
    Column[] columns = {
        Column.fromValue(Column._TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS),
        Column.fromValue(Column._TOTAL_LINE_ITEM_LEVEL_CPM_AND_CPC_REVENUE)
    };

    String requiredTargetingValues = adManagerService.getTargetingValuesByKeyId(
            adManagerService.getKeyIdByName(WRAP_ID_CATEGORY)).stream()
        .map(tv -> String.valueOf(tv.get("id"))).collect(Collectors.joining(","));
    log.info("Targeting Values={}", requiredTargetingValues);
    String where = String.format("CUSTOM_TARGETING_VALUE_ID IN (%s) AND ORDER_NAME IN ('%s')",
        requiredTargetingValues, ORDER_NAME);

    log.info("Fetching Ad Manager report for start date={} and end date={}", dateFrom, dateTo);
    return adManagerService.getReport(dimensions, columns, where, dateFrom, dateTo);
  }

  private void refactorWrapId(List<Map<String, Object>> rows) {
    for (Map<String, Object> row : rows) {
      row.put("wrapId", row.get("wrapId").toString().replace("wrapId=", ""));
    }
  }

  public void cleanAdUnitName(List<Map<String, Object>> rows) {
    for (Map<String, Object> row : rows) {
      row.put("adUnit",
          row.get("adUnit").toString().replaceAll("\\s*\\([^)]*\\)\\s*", "")
              .replaceAll("\\s*»\\s*", "/").trim());
    }
  }

}
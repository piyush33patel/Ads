package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.BID_LOGS_BUCKET;
import static com.ads.analytics.constant.GenericConstants.OPEN_BIDDING_REPLICATION;
import static com.ads.analytics.constant.GenericConstants.WRAP_ID_CATEGORY;

import com.ads.analytics.constant.S3LogFile;
import com.ads.analytics.dto.OpenBiddingReplicationDto;
import com.ads.analytics.entity.GamCredential;
import com.ads.analytics.service.GamIntegrationService;
import com.ads.analytics.service.IReplicationService;
import com.ads.analytics.service.util.AdManagerService;
import com.ads.analytics.service.util.S3LogService;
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

@Service(OPEN_BIDDING_REPLICATION)
@Slf4j
public class OpenBiddingReplicationService implements IReplicationService {

  private final AdManagerService adManagerService;
  private final ReplicationHelper replicationHelper;
  private final GamIntegrationService gamIntegrationService;
  private final S3LogService s3LogService;

  private static final String S3_PREFIX = "open-bidding-replication";
  private static final String FILE_NAME = "open-bidding-data.parquet";
  private static final Map<String, String> mapping = new HashMap<>();
  private static final String DEMAND_CHANNEL = "Open Bidding";

  static {
    mapping.put("Dimension.DATE", "date");
    mapping.put("Dimension.AD_UNIT_NAME", "adUnit");
    mapping.put("Dimension.COUNTRY_CODE", "country");
    mapping.put("Dimension.CUSTOM_CRITERIA", "wrapId");

    mapping.put("Column.TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS", "impressions");
    mapping.put("Column.TOTAL_LINE_ITEM_LEVEL_CPM_AND_CPC_REVENUE", "revenue");
    mapping.put("Column.TOTAL_ACTIVE_VIEW_MEASURABLE_IMPRESSIONS", "measuredImpressions");
    mapping.put("Column.TOTAL_ACTIVE_VIEW_VIEWABLE_IMPRESSIONS", "viewedImpressions");
  }

  public OpenBiddingReplicationService(AdManagerService adManagerService, S3LogService s3LogService,
      ReplicationHelper replicationHelper, GamIntegrationService gamIntegrationService) {
    this.adManagerService = adManagerService;
    this.s3LogService = s3LogService;
    this.replicationHelper = replicationHelper;
    this.gamIntegrationService = gamIntegrationService;
  }

  public void replicate(LocalDate dateFrom, LocalDate dateTo) {
    try {
      log.info("Starting Open Bidding replication from {} to {}", dateFrom, dateTo);

      Map<String, List<Map<String, Object>>> allReports = fetchAllNetworkReports(dateFrom,
          dateTo);
      storeAllNetworkReports(allReports);

      log.info("Open Bidding replication completed successfully");
    } catch (Exception e) {
      log.error("Open Bidding replication failed, exception={}", ExceptionUtils.getStackTrace(e));
      throw new RuntimeException(e);
    }
  }

  private Map<String, List<Map<String, Object>>> fetchAllNetworkReports(LocalDate dateFrom,
      LocalDate dateTo) {
    Map<String, List<Map<String, Object>>> allReports = new HashMap<>();

    for (GamCredential credential : gamIntegrationService.findAllGamCredentials()) {
      try {
        adManagerService.initWithOAuthToken(credential);
        log.info("Initialised session for Network={}", credential.getNetworkCode());
        List<Map<String, Object>> gamReport = fetchAndProcessReport(dateFrom, dateTo);
        allReports.put(credential.getNetworkCode(), gamReport);
      } catch (Exception e) {
        String msg = String.format(
            "Open Bidding Replication failed for networkCode=%s for duration=%s and %s with error=%s",
            credential.getNetworkCode(), dateFrom, dateTo, ExceptionUtils.getStackTrace(e));
        log.error(msg);
        s3LogService.appendLog(S3LogFile.ERROR.toString(), "Open Bidding Replication", msg);
      }
    }
    return allReports;
  }

  private void storeAllNetworkReports(Map<String, List<Map<String, Object>>> allReports) {
    for (Map.Entry<String, List<Map<String, Object>>> entry : allReports.entrySet()) {
      String networkCode = entry.getKey();
      List<Map<String, Object>> networkReport = entry.getValue();
      if (networkReport.isEmpty()) {
        continue;
      }
      String networkFileName = networkCode + "-" + FILE_NAME;
      log.info("Storing {} records for network={}", networkReport.size(), networkCode);
      replicationHelper.groupByDateAndUploadToS3(
          networkReport,
          OpenBiddingReplicationDto.class,
          BID_LOGS_BUCKET,
          S3_PREFIX,
          networkFileName);
    }
  }

  private List<Map<String, Object>> fetchAndProcessReport(LocalDate dateFrom, LocalDate dateTo)
      throws Exception {
    List<Map<String, String>> rawReport = fetch(dateFrom, dateTo);
    List<Map<String, Object>> processedReport = DataMassagerUtil.convertList(
        DataMassagerUtil.remapKeys(rawReport, mapping));

    replicationHelper.removeColumns(processedReport,
        "Dimension.AD_UNIT_ID",
        "Dimension.DEVICE_CATEGORY_ID",
        "Dimension.CUSTOM_TARGETING_VALUE_ID");
    refactorWrapId(processedReport);
    cleanAdUnitName(processedReport);

    return processedReport;
  }

  private List<Map<String, String>> fetch(LocalDate dateFrom, LocalDate dateTo) throws Exception {
    Dimension[] dimensions = {
        Dimension.fromValue(Dimension._DATE),
        Dimension.fromValue(Dimension._AD_UNIT_NAME),
        Dimension.fromValue(Dimension._CUSTOM_CRITERIA),
        Dimension.fromValue(Dimension._COUNTRY_CODE),
    };
    Column[] columns = {
        Column.fromValue(Column._TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS),
        Column.fromValue(Column._TOTAL_LINE_ITEM_LEVEL_CPM_AND_CPC_REVENUE)
    };

    String requiredTargetingValues = adManagerService.getTargetingValuesByKeyId(
            adManagerService.getKeyIdByName(WRAP_ID_CATEGORY)).stream()
        .map(tv -> String.valueOf(tv.get("id"))).collect(Collectors.joining(","));
    log.info("Targeting Values={}", requiredTargetingValues);

    String where = String.format(
        "CUSTOM_TARGETING_VALUE_ID IN (%s) AND DEMAND_CHANNEL_NAME IN ('%s')",
        requiredTargetingValues, DEMAND_CHANNEL);

    log.info("Fetching Ad Manager report for start date={} and end date={}", dateFrom, dateTo);
    return adManagerService.getReport(dimensions, columns, where, dateFrom, dateTo);
  }

  private void refactorWrapId(List<Map<String, Object>> rows) {
    for (Map<String, Object> row : rows) {
      row.put("wrapId", row.get("wrapId").toString().replace("wrapId=", ""));
      row.put("wrapId", row.get("wrapId").toString().replace("wrapid=", ""));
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
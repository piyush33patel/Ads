package com.ads.analytics.service;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.util.AthenaQueryService;
import com.ads.analytics.util.AnalyticsUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Reconstructs a complete analytics report by replaying previously executed Athena queries. It uses
 * stored query execution IDs (qeids) to fetch cached results from S3, avoiding the need to re-run
 * the actual queries.
 */
@Slf4j
@Component
public class ReportHistoryComposite {

  private static final Set<String> DOMAIN_MAPPING_REPORTS = Set.of(
      ReportType.ADX.name(),
      ReportType.APS.name(),
      ReportType.OPEN_BIDDING.name(),
      ReportType.TOTAL_IMPRESSIONS.name()
  );

  private static final Set<String> FUSED_REPORTS = Set.of(
      ReportType.PREBID.name(),
      ReportType.ADX.name(),
      ReportType.APS.name(),
      ReportType.OPEN_BIDDING.name(),
      ReportType.TOTAL_IMPRESSIONS.name()
  );

  private static final Set<String> SUPPLEMENTARY_REPORTS = Set.of(
      ReportType.PAGE_VIEW.name(),
      ReportType.SESSION.name(),
      ReportType.AD_REQUEST.name()
  );

  private final AthenaQueryService athenaQueryService;
  private final AnalyticsUtil util;

  public ReportHistoryComposite(AthenaQueryService athenaQueryService, AnalyticsUtil util) {
    this.athenaQueryService = athenaQueryService;
    this.util = util;
  }

  /**
   * Fetches and merges cached query results from S3 for all provided execution IDs. It first fuses
   * primary reports (e.g., Prebid, AdX) into a base dataset, and then appends metrics from
   * supplementary reports (e.g., Page Views, Sessions).
   *
   * @param executionIds Map of report type to its Athena query execution ID.
   * @param domains      List of wrapper domains used for display name mapping.
   * @return A single list of fused analytics rows.
   */
  public List<AnalyticsRowDto> fetchFromHistory(Map<String, String> executionIds,
      List<WrapperDto> domains) {
    List<AnalyticsRowDto> result = new ArrayList<>();

    for (String reportType : FUSED_REPORTS) {
      String qeid = executionIds.get(reportType);
      if (qeid == null) {
        continue;
      }
      log.info("History replay: fetching {} from S3, qeid={}", reportType, qeid);
      List<AnalyticsRowDto> rows = athenaQueryService.getResultRows(qeid, AnalyticsRowDto::new);
      if (DOMAIN_MAPPING_REPORTS.contains(reportType)) {
        mapWrapIdToDomainDisplayName(rows, domains);
      }
      result = util.fuseReports(result, rows);
    }

    for (String supplementary : SUPPLEMENTARY_REPORTS) {
      String qeid = executionIds.get(supplementary);
      if (qeid == null) {
        continue;
      }
      log.info("History replay: fetching {} from S3, qeid={}", supplementary, qeid);
      List<AnalyticsRowDto> rows = athenaQueryService.getResultRows(qeid, AnalyticsRowDto::new);
      util.addAttribute(result, rows);
    }

    return result;
  }

  private void mapWrapIdToDomainDisplayName(List<AnalyticsRowDto> rows, List<WrapperDto> domains) {
    Map<String, String> lookup = domains.stream()
        .collect(Collectors.toMap(WrapperDto::getWrapperId, WrapperDto::getDisplayName));
    for (AnalyticsRowDto row : rows) {
      String wrapId = row.getDomain();
      if (wrapId != null && lookup.containsKey(wrapId)) {
        row.setDomain(lookup.get(wrapId));
      }
    }
  }
}

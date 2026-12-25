package com.ads.analytics.service.pipeline;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.WrapperDto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
public class DataProcessingContext {

  public static final String HAS_PAGE_VIEWS_METRIC = "is-page-view-metric";
  public static final String HAS_PAGE_RPM_METRIC = "is-page-rpm-metric";
  public static final String HAS_NET_PAGE_RPM_METRIC = "is-net-page-rpm-metric";
  public static final String HAS_PAGE_DENSITY_METRIC = "is-page-density-metric";

  public static final String HAS_SESSION_METRIC = "is-session-metric";
  public static final String HAS_RPS_METRIC = "is-rps-metric";
  public static final String HAS_NET_RPS_METRIC = "is-net-rps-metric";
  public static final String HAS_FILL_RATE_METRIC = "is-fill-rate-metric";
  public static final String HAS_REFRESH_RATE_METRIC = "is-refresh-rate-metric";
  public static final String HAS_EXTRAPOLATED_AD_REQUEST_METRIC_IN_NON_PREBID_INSIGHTS = "is-extrapolated-ad-request-metric-in-non-prebid-insights";

  public static final String HAS_IMPRESSION_METRIC = "is-impression-metric";

  public static final String HOME_STORAGE_CONTEXT_CACHE_KEY = "HOME_STORAGE_CONTEXT_CACHE_KEY";
  public static final String PAYMENTS_CONTEXT_CACHE_KEY = "PAYMENTS_CONTEXT_CACHE_KEY";

  private final String requestEmail;
  private final Boolean isAdmin;
  private final String pathEmail;
  @Getter
  @Setter
  private List<WrapperDto> domainsPermitted = new ArrayList<>();
  private final QueryParams queryParams;
  private final QueryParams originalQueryParams;
  @Setter
  private List<AnalyticsRowDto> rows;
  @Setter
  private AnalyticsRowDto aggregatedRow;
  private final Map<String, Object> extras;
  private final Map<String, String> queryExecutionIds;

  public DataProcessingContext(String requestEmail, Boolean isAdmin, String pathEmail,
      QueryParams queryParams) {
    this.requestEmail = requestEmail;
    this.isAdmin = isAdmin;
    this.pathEmail = pathEmail;
    this.queryParams = queryParams;
    this.originalQueryParams = queryParams.clone();
    this.rows = new ArrayList<>();
    this.extras = new HashMap<>();
    this.queryExecutionIds = new LinkedHashMap<>();
  }

  public Object getExtra(String key, Object defaultValue) {
    return this.extras.getOrDefault(key, defaultValue);
  }

  public void putExtra(String key, Object value) {
    this.extras.put(key, value);
  }

  public void addQueryExecutionId(String reportType, String executionId) {
    this.queryExecutionIds.put(reportType, executionId);
  }

  public Map<String, String> getQueryExecutionIds() {
    return Collections.unmodifiableMap(queryExecutionIds);
  }

  public void setQueryExecutionIds(Map<String, String> ids) {
    this.queryExecutionIds.clear();
    this.queryExecutionIds.putAll(ids);
  }

}
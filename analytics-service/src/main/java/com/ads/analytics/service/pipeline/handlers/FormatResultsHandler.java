package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.constant.Number;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class FormatResultsHandler implements DataProcessingHandler {

  // Built once when the class is loaded. Maps each DTO field name to its
  // accessible Field, so processFillEmpty never has to call getDeclaredField
  // (which clones the field array and scans it) inside the per-row loop.
  private static final Map<String, Field> FIELD_CACHE = buildFieldCache();

  private static Map<String, Field> buildFieldCache() {
    Map<String, Field> cache = new HashMap<>();
    for (Field field : AnalyticsRowDto.class.getDeclaredFields()) {
      field.setAccessible(true);
      cache.put(field.getName(), field);
    }
    return cache;
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> rows = context.getRows();
    for (AnalyticsRowDto row : rows) {
      formatRow(row, context);
      processFillEmpty(row, context);
    }

    AnalyticsRowDto aggregatedRow = context.getAggregatedRow();
    if (Objects.nonNull(aggregatedRow)) {
      formatRow(aggregatedRow, context);
    }
  }

  private void formatRow(AnalyticsRowDto row, DataProcessingContext context) {
    formatDerivedRatios(row);
    processFillRate(row, context);
    processRefreshRate(row, context);
  }

  /**
   * Computes the ratios derivable purely from a row's {@code _for*} base columns (cpm, netCpm,
   * pageRpm, rps, netPageRpm, netRps, pageDensity, viewability) with the floor-truncate /
   * zero-denominator→1 rules, nulling each base column as it is consumed. Context-free, so it is
   * shared by the legacy per-row formatting here and by the serverless totals formatter. Fill-rate
   * and refresh-rate are handled separately because their column suppression depends on request
   * context.
   */
  public void formatDerivedRatios(AnalyticsRowDto row) {
    processCpm(row);
    processPageRpm(row);
    processRps(row);
    processViewability(row);
    processPageDensity(row);
    processNetCpm(row);
    processNetPageRpm(row);
    processNetRps(row);
  }

  private void processCpm(AnalyticsRowDto row) {
    Double revenue = row.getRevenue_forCpm();
    Long impressions = row.getImpressions_forCpm();
    if (Objects.nonNull(revenue) && Objects.nonNull(impressions)) {
      if (impressions == 0L) {
        impressions = 1L;
      }
      row.setCpm((revenue * Number.ONE_THOUSAND) / impressions);
      row.setCpm(AnalyticsRowDto.toTwoDecimals(row.getCpm()));
      row.setRevenue_forCpm(null);
      row.setImpressions_forCpm(null);
    }
  }

  private void processNetCpm(AnalyticsRowDto row) {
    Double revenue = row.getNetRevenue_forNetCpm();
    Long impressions = row.getImpressions_forNetCpm();
    if (Objects.nonNull(revenue) && Objects.nonNull(impressions)) {
      if (impressions == 0L) {
        impressions = 1L;
      }
      row.setNetCpm((revenue * Number.ONE_THOUSAND) / impressions);
      row.setNetCpm(AnalyticsRowDto.toTwoDecimals(row.getNetCpm()));
      row.setNetRevenue_forNetCpm(null);
      row.setImpressions_forNetCpm(null);
    }
  }

  private void processPageRpm(AnalyticsRowDto row) {
    Double revenue = row.getRevenue_forPageRpm();
    Long pageviews = row.getPageViews_forPageRpm();
    if (Objects.nonNull(revenue) && Objects.nonNull(pageviews)) {
      if (pageviews == 0L) {
        pageviews = 1L;
      }
      row.setPageRpm((revenue * Number.ONE_THOUSAND) / pageviews);
      row.setPageRpm(AnalyticsRowDto.toTwoDecimals(row.getPageRpm()));
      row.setPageViews_forPageRpm(null);
      row.setRevenue_forPageRpm(null);
    }
  }

  private void processRps(AnalyticsRowDto row) {
    Double revenue = row.getRevenue_forRps();
    Long sessions = row.getSessions_forRps();
    if (Objects.nonNull(revenue) && Objects.nonNull(sessions)) {
      if (sessions == 0L) {
        sessions = 1L;
      }
      row.setRps((revenue * Number.ONE_THOUSAND) / sessions);
      row.setRps(AnalyticsRowDto.toTwoDecimals(row.getRps()));
      row.setSessions_forRps(null);
      row.setRevenue_forRps(null);
    }
  }

  private void processNetPageRpm(AnalyticsRowDto row) {
    Double revenue = row.getNetRevenue_forNetPageRpm();
    Long pageviews = row.getPageViews_forNetPageRpm();
    if (Objects.nonNull(revenue) && Objects.nonNull(pageviews)) {
      if (pageviews == 0L) {
        pageviews = 1L;
      }
      row.setNetPageRpm((revenue * Number.ONE_THOUSAND) / pageviews);
      row.setNetPageRpm(AnalyticsRowDto.toTwoDecimals(row.getNetPageRpm()));
      row.setPageViews_forNetPageRpm(null);
      row.setNetRevenue_forNetPageRpm(null);
    }
  }

  private void processNetRps(AnalyticsRowDto row) {
    Double revenue = row.getNetRevenue_forNetRps();
    Long sessions = row.getSessions_forNetRps();
    if (Objects.nonNull(revenue) && Objects.nonNull(sessions)) {
      if (sessions == 0L) {
        sessions = 1L;
      }
      row.setNetRps((revenue * Number.ONE_THOUSAND) / sessions);
      row.setNetRps(AnalyticsRowDto.toTwoDecimals(row.getNetRps()));
      row.setSessions_forNetRps(null);
      row.setNetRevenue_forNetRps(null);
    }
  }

  private void processPageDensity(AnalyticsRowDto row) {
    Long impressions = row.getImpressions_forPageDensity();
    Long pageviews = row.getPageViews_forPageDensity();
    if (Objects.nonNull(impressions) && Objects.nonNull(pageviews)) {
      if (pageviews == 0L) {
        pageviews = 1L;
      }
      row.setPageDensity((impressions * 1.0) / pageviews);
      row.setPageDensity(AnalyticsRowDto.toTwoDecimals(row.getPageDensity()));
      row.setImpressions_forPageDensity(null);
      row.setPageViews_forPageDensity(null);
    }
  }

  private void processViewability(AnalyticsRowDto row) {
    Long measured = row.getMeasuredImpressions_forViewability();
    Long viewed = row.getViewedImpressions_forViewability();
    if (Objects.nonNull(viewed) && Objects.nonNull(measured)) {
      if (measured == 0L) {
        measured = 1L;
      }
      row.setViewability((viewed * 1.0 * Number.ONE_HUNDRED) / measured);
      row.setViewability(AnalyticsRowDto.toTwoDecimals(row.getViewability()));
      row.setMeasuredImpressions_forViewability(null);
      row.setViewedImpressions_forViewability(null);
    }
  }

  private void processFillRate(AnalyticsRowDto row, DataProcessingContext context) {
    boolean hasNonInsightsAdRequests = (boolean) context.getExtra(
        DataProcessingContext.HAS_EXTRAPOLATED_AD_REQUEST_METRIC_IN_NON_PREBID_INSIGHTS, false);
    boolean hasImpressions = (boolean) context.getExtra(DataProcessingContext.HAS_IMPRESSION_METRIC,
        false);
    boolean hasFillRate = (boolean) context.getExtra(DataProcessingContext.HAS_FILL_RATE_METRIC,
        false);
    boolean hasRefreshRate = (boolean) context.getExtra(
        DataProcessingContext.HAS_REFRESH_RATE_METRIC,
        false);

    Long impressions = row.getImpressions();
    Long adRequests = row.getExtrapolatedAdRequests();
    if (Objects.nonNull(impressions) && Objects.nonNull(adRequests)) {
      if (adRequests == 0L) {
        adRequests = 1L;
      }
      row.setFillRate((impressions * 1.0 * Number.ONE_HUNDRED) / adRequests);
      row.setFillRate(AnalyticsRowDto.toTwoDecimals(row.getFillRate()));
      if (!hasNonInsightsAdRequests && hasFillRate && !hasRefreshRate) {
        // we need to check for existence of refresh rate as well, less in next function call
        // it will not find the adRequests
        row.setExtrapolatedAdRequests(null);
      }
      if (!hasImpressions) {
        row.setImpressions(null);
      }
    }
  }

  private void processRefreshRate(AnalyticsRowDto row, DataProcessingContext context) {
    boolean hasNonInsightsAdRequests = (boolean) context.getExtra(
        DataProcessingContext.HAS_EXTRAPOLATED_AD_REQUEST_METRIC_IN_NON_PREBID_INSIGHTS, false);
    boolean hasRefreshRate = (boolean) context.getExtra(
        DataProcessingContext.HAS_REFRESH_RATE_METRIC,
        false);

    Long zerothAdRequests = row.getZerothAdRequests();
    Long adRequests = row.getExtrapolatedAdRequests();
    if (Objects.nonNull(zerothAdRequests) && Objects.nonNull(adRequests)) {
      if (zerothAdRequests == 0L) {
        zerothAdRequests = 1L;
      }
      row.setRefreshRate((adRequests * 1.0 * Number.ONE_HUNDRED) / zerothAdRequests);
      row.setRefreshRate(AnalyticsRowDto.toTwoDecimals(row.getRefreshRate()));
      if (!hasNonInsightsAdRequests && hasRefreshRate) {
        row.setAdRequests(null);
      }
      row.setZerothAdRequests(null);
    }
  }

  private void processFillEmpty(AnalyticsRowDto row, DataProcessingContext context) {
    List<String> metrics = context.getOriginalQueryParams().getMetrics();
    if (metrics == null || metrics.isEmpty()) {
      return;
    }
    for (String metric : metrics) {
      Field field = FIELD_CACHE.get(metric);
      if (field == null) {
        // metric doesn't map to a direct field, skip
        continue;
      }
      try {
        Object value = field.get(row);
        if (value == null) {
          if (field.getType() == Double.class) {
            field.set(row, 0.0);
          } else if (field.getType() == Long.class) {
            field.set(row, 0L);
          }
        }
      } catch (IllegalAccessException e) {
        // field is in the cache and already made accessible, so this is unexpected
      }
    }
  }
}
package com.ads.analytics.service.serverless;

import com.ads.analytics.constant.Number;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.service.pipeline.handlers.FormatResultsHandler;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Serverless (v2) only. Formats the JVM-built grand-total row and strips the helper columns the
 * stage-2 query projects solely to build it. The legacy path has no equivalent — it tags/formats
 * its total inside the pipeline — so this lives outside {@link FormatResultsHandler}.
 *
 * <p>Ratio math is not duplicated: the base-column-derived ratios (cpm, pageRpm, viewability, …)
 * reuse {@link FormatResultsHandler#formatDerivedRatios}. Only the two request-context-dependent
 * ratios (fill rate, refresh rate) are recomputed here without the column suppression the legacy
 * path applies from its {@code HAS_*} flags — the serverless service suppresses non-requested
 * helper columns explicitly via {@link #clearColumns}.
 */
@Component
public class ServerlessTotalsFormatter {

  // name -> accessible Field, built once, for clearColumns (mirrors FormatResultsHandler's cache).
  private static final Map<String, Field> FIELD_CACHE = buildFieldCache();

  private static Map<String, Field> buildFieldCache() {
    Map<String, Field> cache = new HashMap<>();
    for (Field field : AnalyticsRowDto.class.getDeclaredFields()) {
      field.setAccessible(true);
      cache.put(field.getName(), field);
    }
    return cache;
  }

  private final FormatResultsHandler formatResultsHandler;

  public ServerlessTotalsFormatter(FormatResultsHandler formatResultsHandler) {
    this.formatResultsHandler = formatResultsHandler;
  }

  /**
   * Formats a JVM-aggregated grand-total row: recomputes every ratio from the summed
   * numerators/denominators with the same floor-truncate / zero-denominator→1 rules as the per-row
   * path, nulling the consumed {@code _for*} base columns.
   */
  public void formatTotalsRow(AnalyticsRowDto row) {
    formatResultsHandler.formatDerivedRatios(row);
    processFillRate(row);
    processRefreshRate(row);
  }

  private void processFillRate(AnalyticsRowDto row) {
    Long impressions = row.getImpressions();
    Long adRequests = row.getExtrapolatedAdRequests();
    if (Objects.nonNull(impressions) && Objects.nonNull(adRequests)) {
      long safeAdRequests = adRequests == 0L ? 1L : adRequests;
      row.setFillRate(AnalyticsRowDto.toTwoDecimals(
          (impressions * 1.0 * Number.ONE_HUNDRED) / safeAdRequests));
    }
  }

  private void processRefreshRate(AnalyticsRowDto row) {
    Long zerothAdRequests = row.getZerothAdRequests();
    Long adRequests = row.getExtrapolatedAdRequests();
    if (Objects.nonNull(zerothAdRequests) && Objects.nonNull(adRequests)) {
      long safeZeroth = zerothAdRequests == 0L ? 1L : zerothAdRequests;
      row.setRefreshRate(AnalyticsRowDto.toTwoDecimals(
          (adRequests * 1.0 * Number.ONE_HUNDRED) / safeZeroth));
    }
  }

  /**
   * Nulls the named columns on a row. Used to drop the ratio-base helper columns the stage-2 query
   * projects only so the JVM can build the totals row — they must not leak into the response rows.
   */
  public void clearColumns(AnalyticsRowDto row, Collection<String> columnNames) {
    for (String name : columnNames) {
      Field field = FIELD_CACHE.get(name);
      if (field == null) {
        continue;
      }
      try {
        field.set(row, null);
      } catch (IllegalAccessException e) {
        // field is cached and already accessible, so this is unexpected
      }
    }
  }
}

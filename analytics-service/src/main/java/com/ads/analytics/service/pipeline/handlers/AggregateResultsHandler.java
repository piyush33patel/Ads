package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AggregateResultsHandler implements DataProcessingHandler {

  /**
   * Getter/setter pair for a numeric metric field, resolved once at class load.
   */
  private record LongAccessor(Function<AnalyticsRowDto, Long> getter,
                              BiConsumer<AnalyticsRowDto, Long> setter) {

  }

  private record DoubleAccessor(Function<AnalyticsRowDto, Double> getter,
                                BiConsumer<AnalyticsRowDto, Double> setter) {

  }

  // Method references to compile to direct invocations (no per-row reflection or field lookup).
  // Keep these lists in sync with AnalyticsRowDto's numeric fields; the static block below
  // logs a warning if any numeric field is missing from these lists.
  private static final List<LongAccessor> LONG_FIELDS = List.of(
      new LongAccessor(AnalyticsRowDto::getImpressions, AnalyticsRowDto::setImpressions),
      new LongAccessor(AnalyticsRowDto::getPageViews, AnalyticsRowDto::setPageViews),
      new LongAccessor(AnalyticsRowDto::getAdRequests, AnalyticsRowDto::setAdRequests),
      new LongAccessor(AnalyticsRowDto::getZerothAdRequests, AnalyticsRowDto::setZerothAdRequests),
      new LongAccessor(AnalyticsRowDto::getExtrapolatedAdRequests,
          AnalyticsRowDto::setExtrapolatedAdRequests),
      new LongAccessor(AnalyticsRowDto::getBidRequests, AnalyticsRowDto::setBidRequests),
      new LongAccessor(AnalyticsRowDto::getBidResponses, AnalyticsRowDto::setBidResponses),
      new LongAccessor(AnalyticsRowDto::getAvgTimeToRespond, AnalyticsRowDto::setAvgTimeToRespond),
      new LongAccessor(AnalyticsRowDto::getP99TimeToRespond, AnalyticsRowDto::setP99TimeToRespond),
      new LongAccessor(AnalyticsRowDto::getP95TimeToRespond, AnalyticsRowDto::setP95TimeToRespond),
      new LongAccessor(AnalyticsRowDto::getP90TimeToRespond, AnalyticsRowDto::setP90TimeToRespond),
      new LongAccessor(AnalyticsRowDto::getUserIdSent, AnalyticsRowDto::setUserIdSent),
      new LongAccessor(AnalyticsRowDto::getSessions, AnalyticsRowDto::setSessions),
      new LongAccessor(AnalyticsRowDto::getImpressions_forCpm,
          AnalyticsRowDto::setImpressions_forCpm),
      new LongAccessor(AnalyticsRowDto::getPageViews_forPageRpm,
          AnalyticsRowDto::setPageViews_forPageRpm),
      new LongAccessor(AnalyticsRowDto::getSessions_forRps, AnalyticsRowDto::setSessions_forRps),
      new LongAccessor(AnalyticsRowDto::getPageViews_forNetPageRpm,
          AnalyticsRowDto::setPageViews_forNetPageRpm),
      new LongAccessor(AnalyticsRowDto::getSessions_forNetRps,
          AnalyticsRowDto::setSessions_forNetRps),
      new LongAccessor(AnalyticsRowDto::getImpressions_forNetCpm,
          AnalyticsRowDto::setImpressions_forNetCpm),
      new LongAccessor(AnalyticsRowDto::getImpressions_forPageDensity,
          AnalyticsRowDto::setImpressions_forPageDensity),
      new LongAccessor(AnalyticsRowDto::getPageViews_forPageDensity,
          AnalyticsRowDto::setPageViews_forPageDensity),
      new LongAccessor(AnalyticsRowDto::getViewedImpressions_forViewability,
          AnalyticsRowDto::setViewedImpressions_forViewability),
      new LongAccessor(AnalyticsRowDto::getMeasuredImpressions_forViewability,
          AnalyticsRowDto::setMeasuredImpressions_forViewability));

  // Ratio fields are intentionally NOT summed here: FormatResultsHandler.formatRow recomputes
  // them on the aggregated row from the summed numerator/denominator base fields below, so
  // summing the per-row ratios would just be overwritten work. Kept Double fields are genuine
  // additive totals (revenue, *_for* numerators) or metrics that nothing recomputes
  // (bidDensity, bidRate, winRate, timeToRespond).
  private static final List<DoubleAccessor> DOUBLE_FIELDS = List.of(
      new DoubleAccessor(AnalyticsRowDto::getRevenue, AnalyticsRowDto::setRevenue),
      new DoubleAccessor(AnalyticsRowDto::getNetRevenue, AnalyticsRowDto::setNetRevenue),
      new DoubleAccessor(AnalyticsRowDto::getTimeToRespond, AnalyticsRowDto::setTimeToRespond),
      new DoubleAccessor(AnalyticsRowDto::getBidDensity, AnalyticsRowDto::setBidDensity),
      new DoubleAccessor(AnalyticsRowDto::getBidRate, AnalyticsRowDto::setBidRate),
      new DoubleAccessor(AnalyticsRowDto::getWinRate, AnalyticsRowDto::setWinRate),
      new DoubleAccessor(AnalyticsRowDto::getRevenue_forCpm, AnalyticsRowDto::setRevenue_forCpm),
      new DoubleAccessor(AnalyticsRowDto::getNetRevenue_forCpm,
          AnalyticsRowDto::setNetRevenue_forCpm),
      new DoubleAccessor(AnalyticsRowDto::getNetRevenue_forNetCpm,
          AnalyticsRowDto::setNetRevenue_forNetCpm),
      new DoubleAccessor(AnalyticsRowDto::getRevenue_forPageRpm,
          AnalyticsRowDto::setRevenue_forPageRpm),
      new DoubleAccessor(AnalyticsRowDto::getRevenue_forRps, AnalyticsRowDto::setRevenue_forRps),
      new DoubleAccessor(AnalyticsRowDto::getNetRevenue_forNetPageRpm,
          AnalyticsRowDto::setNetRevenue_forNetPageRpm),
      new DoubleAccessor(AnalyticsRowDto::getNetRevenue_forNetRps,
          AnalyticsRowDto::setNetRevenue_forNetRps),
      new DoubleAccessor(AnalyticsRowDto::getSaasFees, AnalyticsRowDto::setSaasFees));

  // Double fields deliberately excluded from summation because FormatResultsHandler recomputes
  // them on the aggregated row. Listed by name so the startup self-check can account for them.
  private static final Set<String> RECOMPUTED_DOUBLE_FIELDS = Set.of("cpm", "netCpm", "viewability",
      "pageRpm", "netPageRpm", "rps", "netRps", "pageDensity", "fillRate", "refreshRate");

  static {
    warnOnUnmappedFields();
  }

  @Override
  public void handle(DataProcessingContext context) {
    List<AnalyticsRowDto> rows = context.getRows();
    if (rows == null || rows.isEmpty()) {
      return;
    }
    context.setAggregatedRow(aggregate(rows));
  }

  /**
   * Sums the additive metric and ratio-base columns of {@code rows} into a single grand-total row
   * (ratio fields like cpm are intentionally not summed — {@code FormatResultsHandler} recomputes
   * them from the summed base columns). Exposed so the serverless (v2) path can build its totals
   * row in the JVM from the ≤1000-row preview instead of tagging it in the Athena query. Assumes a
   * non-empty list.
   */
  public AnalyticsRowDto aggregate(List<AnalyticsRowDto> rows) {
    AnalyticsRowDto aggregated = new AnalyticsRowDto();

    for (LongAccessor accessor : LONG_FIELDS) {
      long sum = 0L;
      boolean seen = false;
      for (AnalyticsRowDto row : rows) {
        Long value = accessor.getter().apply(row);
        if (value != null) {
          sum += value;
          seen = true;
        }
      }
      if (seen) {
        accessor.setter().accept(aggregated, sum);
      }
    }

    for (DoubleAccessor accessor : DOUBLE_FIELDS) {
      double sum = 0.0;
      boolean seen = false;
      for (AnalyticsRowDto row : rows) {
        Double value = accessor.getter().apply(row);
        if (value != null) {
          sum += value;
          seen = true;
        }
      }
      if (seen) {
        accessor.setter().accept(aggregated, sum);
      }
    }

    return aggregated;
  }

  /**
   * One-time sanity check: warns if AnalyticsRowDto declares Long/Double fields that are neither
   * summed (accessor lists above) nor intentionally excluded (recomputed ratios), so newly added
   * metric fields aren't silently dropped from the grand-total row.
   */
  private static void warnOnUnmappedFields() {
    int actualLong = 0;
    int actualDouble = 0;
    for (Field field : AnalyticsRowDto.class.getDeclaredFields()) {
      if (field.getType() == Long.class) {
        actualLong++;
      } else if (field.getType() == Double.class) {
        actualDouble++;
      }
    }
    int accountedDouble = DOUBLE_FIELDS.size() + RECOMPUTED_DOUBLE_FIELDS.size();
    if (actualLong != LONG_FIELDS.size() || actualDouble != accountedDouble) {
      log.warn(
          "AggregateResultsHandler accessor lists out of sync with AnalyticsRowDto "
              + "(Long: mapped={} actual={}, Double: summed={} + recomputed={} = {} actual={}). "
              + "Some metric fields may be missing from the aggregated total.",
          LONG_FIELDS.size(),
          actualLong,
          DOUBLE_FIELDS.size(),
          RECOMPUTED_DOUBLE_FIELDS.size(),
          accountedDouble,
          actualDouble);
    }
  }
}

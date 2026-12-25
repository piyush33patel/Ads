package com.ads.analytics.constant;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Maps analytics column keys (dimension / metric request keys) to their human-readable labels.
 */
public final class ReportColumnLabel {

  private static final Map<String, String> LABELS = new LinkedHashMap<>();

  static {
    // Dimensions
    LABELS.put("adUnit", "Ad unit");
    LABELS.put("bidderCode", "Bidder");
    LABELS.put("country", "Country");
    LABELS.put("date", "Date");
    LABELS.put("demandOwnership", "Demand ownership");
    LABELS.put("deviceCategory", "Device Category");
    LABELS.put("operatingSystem", "Operating system");
    LABELS.put("browserCategory", "Browser Category");
    LABELS.put("hour", "Hour");
    LABELS.put("domain", "Domain");
    LABELS.put("mediaType", "Media type");
    LABELS.put("month", "Month");
    LABELS.put("refreshCount", "Ad refresh");
    LABELS.put("size", "Rendered size");
    LABELS.put("userId", "User ID");
    LABELS.put("client", "Client");
    LABELS.put("accountManager", "Account manager");

    // Metrics
    LABELS.put("pageViews", "Page views");
    LABELS.put("sessions", "Sessions");
    LABELS.put("impressions", "Impressions");
    LABELS.put("pageDensity", "Page density");
    LABELS.put("netCpm", "Net CPM");
    LABELS.put("netPageRpm", "Net Page RPM");
    LABELS.put("netRps", "Net RPS");
    LABELS.put("netRevenue", "Net Revenue");
    LABELS.put("viewability", "Viewability");
    LABELS.put("adRequests", "Ad requests");
    LABELS.put("bidDensity", "Bid density");
    LABELS.put("bidRate", "Bid rate");
    LABELS.put("bidRequests", "Bid requests");
    LABELS.put("bidResponses", "Bid responses");
    LABELS.put("userIdSent", "User ID sent");
    LABELS.put("p90TimeToRespond", "P90 time to respond");
    LABELS.put("p95TimeToRespond", "P95 time to respond");
    LABELS.put("p99TimeToRespond", "P99 time to respond");
    LABELS.put("avgTimeToRespond", "Avg time to respond");
    LABELS.put("winRate", "Win rate");

    // Admin-only metrics
    LABELS.put("cpm", "CPM");
    LABELS.put("pageRpm", "Page RPM");
    LABELS.put("rps", "RPS");
    LABELS.put("revenue", "Revenue");
    LABELS.put("timeToRespond", "Time to respond");
    LABELS.put("extrapolatedAdRequests", "Ad requests*");
    LABELS.put("fillRate", "Fill rate");
    LABELS.put("refreshRate", "Refresh rate");
  }

  private ReportColumnLabel() {
  }

  /**
   * Returns the human-readable label for a column key, falling back to the key itself when no
   * mapping exists.
   */
  public static String labelOf(String key) {
    if (key == null) {
      return "";
    }
    return LABELS.getOrDefault(key, key);
  }
}

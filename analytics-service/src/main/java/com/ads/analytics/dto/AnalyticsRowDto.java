package com.ads.analytics.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnalyticsRowDto {

  // Dynamic dimensions - will be populated based on the dimensions requested
  private String date;
  private String adUnitCode;
  private String adUnit;
  private String browser;
  private String browserCategory;
  private String country;
  private String countryRegion;
  private String dateTime;
  private String device;
  private String deviceCategory;
  private String divId;
  private String domain;
  private String event;
  private String hour;
  private String mediaType;
  private String month;
  private String operatingSystem;
  private String partitionDateTime;
  private String refreshCount;
  private String size;
  private String timeZonedDate;
  private String timeZonedDateTime;
  private String timeZonedHour;
  private String timeZonedMonth;
  private String url;
  private String bidderCode;
  private String userId;
  private String client;
  private String demandOwnership;
  private String accountManager;

  // Metrics
  private Double cpm;
  private Double netCpm;
  private Double viewability;
  private Long impressions;
  private Double revenue;
  private Double netRevenue;
  private Long pageViews;
  private Double pageRpm;
  private Double netPageRpm;
  private Double rps;
  private Double netRps;
  private Double pageDensity;
  private Double timeToRespond;
  private Long adRequests;
  private Long zerothAdRequests;
  private Long extrapolatedAdRequests;
  private Long bidRequests;
  private Long bidResponses;
  private Double bidDensity;
  private Double bidRate;
  private Double winRate;
  private Double fillRate;
  private Double refreshRate;
  private Long avgTimeToRespond;
  private Long p99TimeToRespond;
  private Long p95TimeToRespond;
  private Long p90TimeToRespond;
  private Long userIdSent;
  private Long sessions;

  // Additional metric fields for CPM, RPM, etc calculation
  private Long impressions_forCpm;
  private Double revenue_forCpm;
  private Double netRevenue_forCpm;
  private Double revenue_forPageRpm;
  private Double revenue_forRps;
  private Long pageViews_forPageRpm;
  private Long sessions_forRps;
  private Double netRevenue_forNetPageRpm;
  private Double netRevenue_forNetRps;
  private Long pageViews_forNetPageRpm;
  private Long sessions_forNetRps;
  private Long impressions_forNetCpm;
  private Double netRevenue_forNetCpm;
  private Long impressions_forPageDensity;
  private Long pageViews_forPageDensity;
  private Long viewedImpressions_forViewability;
  private Long measuredImpressions_forViewability;

  private Double saasFees;

  // Constructor to build from Map
  public AnalyticsRowDto(Map<String, String> rowData) {
    // Set dimensions
    this.date = rowData.get("date");
    this.adUnitCode = rowData.get("adUnitCode");
    this.adUnit = rowData.get("adUnit");
    this.browser = rowData.get("browser");
    this.browserCategory = rowData.get("browserCategory");
    this.country = rowData.get("country");
    this.countryRegion = rowData.get("countryRegion");
    this.dateTime = rowData.get("dateTime");
    this.device = rowData.get("device");
    this.deviceCategory = rowData.get("deviceCategory");
    this.divId = rowData.get("divId");
    this.domain = rowData.get("domain");
    this.event = rowData.get("event");
    this.hour = rowData.get("hour");
    this.mediaType = rowData.get("mediaType");
    this.month = rowData.get("month");
    this.operatingSystem = rowData.get("operatingSystem");
    this.partitionDateTime = rowData.get("partitionDateTime");
    this.refreshCount = rowData.get("refreshCount");
    this.size = rowData.get("size");
    this.timeZonedDate = rowData.get("timeZonedDate");
    this.timeZonedDateTime = rowData.get("timeZonedDateTime");
    this.timeZonedHour = rowData.get("timeZonedHour");
    this.timeZonedMonth = rowData.get("timeZonedMonth");
    this.url = rowData.get("url");
    this.bidderCode = rowData.get("bidderCode");
    this.userId = rowData.get("userId");
    this.client = rowData.get("client");
    this.accountManager = rowData.get("accountManager");
    this.demandOwnership = rowData.get("demandOwnership");

    // Set metrics - handle null values
    String impressionsStr = rowData.get("impressions");
    String impressionsForCpmStr = rowData.get("impressions_forCpm");
    String impressionsForNetCpmStr = rowData.get("impressions_forNetCpm");
    String impressionsForPageDensityStr = rowData.get("impressions_forPageDensity");
    String revenueStr = rowData.get("revenue");
    String netRevenueStr = rowData.get("netRevenue");
    String revenueForCpmStr = rowData.get("revenue_forCpm");
    String viewedImpressionsForViewabilityStr = rowData.get("viewedImpressions_forViewability");
    String measuredImpressionsForViewabilityStr = rowData.get("measuredImpressions_forViewability");
    String viewabilityStr = rowData.get("viewability");
    String cpmStr = rowData.get("cpm");
    String netCpmStr = rowData.get("netCpm");
    String pageRpmStr = rowData.get("pageRpm");
    String netPageRpmStr = rowData.get("netPageRpm");
    String rpsStr = rowData.get("rps");
    String netRpsStr = rowData.get("netRps");
    String pageDensityStr = rowData.get("pageDensity");
    String pageViewsStr = rowData.get("pageViews");
    String revenueForPageRpmStr = rowData.get("revenue_forPageRpm");
    String netRevenueForNetPageRpmStr = rowData.get("netRevenue_forNetPageRpm");
    String revenueForRpsStr = rowData.get("revenue_forRps");
    String netRevenueForNetRpsStr = rowData.get("netRevenue_forNetRps");
    String netRevenueForNetRevenueStr = rowData.get("netRevenue_forNetCpm");
    String pageViewsForPageRpmStr = rowData.get("pageViews_forPageRpm");
    String pageViewsForNetPageRpmStr = rowData.get("pageViews_forNetPageRpm");
    String pageViewsForPageDensityStr = rowData.get("pageViews_forPageDensity");
    String sessionsForRpsStr = rowData.get("sessions_forRps");
    String sessionsForNetRpsStr = rowData.get("sessions_forNetRps");
    String timeToRespondStr = rowData.get("timeToRespond");
    String adRequestsStr = rowData.get("adRequests");
    String zerothAdRequestsStr = rowData.get("zerothAdRequests");
    String extrapolatedAdRequestsStr = rowData.get("extrapolatedAdRequests");
    String bidRequestsStr = rowData.get("bidRequests");
    String bidResponsesStr = rowData.get("bidResponses");
    String bidDensityStr = rowData.get("bidDensity");
    String bidRateStr = rowData.get("bidRate");
    String winRateStr = rowData.get("winRate");
    String fillRateStr = rowData.get("fillRate");
    String refreshRateStr = rowData.get("refreshRate");
    String avgTimeToRespondStr = rowData.get("avgTimeToRespond");
    String p99TimeToRespondStr = rowData.get("p99TimeToRespond");
    String p95TimeToRespondStr = rowData.get("p95TimeToRespond");
    String p90TimeToRespondStr = rowData.get("p90TimeToRespond");
    String userIdSentStr = rowData.get("userIdSent");
    String sessionsStr = rowData.get("sessions");

    this.impressions = impressionsStr != null ? Long.valueOf(impressionsStr) : null;
    this.impressions_forCpm =
        impressionsForCpmStr != null ? Long.valueOf(impressionsForCpmStr) : null;
    this.impressions_forNetCpm =
        impressionsForNetCpmStr != null ? Long.valueOf(impressionsForNetCpmStr) : null;
    this.impressions_forPageDensity =
        impressionsForPageDensityStr != null ? Long.valueOf(impressionsForPageDensityStr) : null;
    this.viewedImpressions_forViewability =
        viewedImpressionsForViewabilityStr != null ? Long.valueOf(
            viewedImpressionsForViewabilityStr) : null;
    this.measuredImpressions_forViewability =
        measuredImpressionsForViewabilityStr != null ? Long.valueOf(
            measuredImpressionsForViewabilityStr) : null;
    this.revenue = revenueStr != null ? Double.valueOf(revenueStr) : null;
    this.netRevenue = netRevenueStr != null ? Double.valueOf(netRevenueStr) : null;
    this.revenue_forCpm = revenueForCpmStr != null ? Double.valueOf(revenueForCpmStr) : null;
    this.netCpm = netCpmStr != null ? Double.valueOf(netCpmStr) : null;
    this.cpm = cpmStr != null ? Double.valueOf(cpmStr) : null;
    this.viewability = viewabilityStr != null ? Double.valueOf(viewabilityStr) : null;

    // the below 5 are used for home storage calculations, for other use the above ones
    this.pageRpm = pageRpmStr != null ? Double.valueOf(pageRpmStr) : null;
    this.netPageRpm = netPageRpmStr != null ? Double.valueOf(netPageRpmStr) : null;
    this.rps = rpsStr != null ? Double.valueOf(rpsStr) : null;
    this.netRps = netRpsStr != null ? Double.valueOf(netRpsStr) : null;
    this.pageDensity = pageDensityStr != null ? Double.valueOf(pageDensityStr) : null;

    this.pageViews = pageViewsStr != null ? Long.valueOf(pageViewsStr) : null;
    this.timeToRespond = timeToRespondStr != null ? Double.valueOf(timeToRespondStr) : null;
    this.adRequests = adRequestsStr != null ? Long.valueOf(adRequestsStr) : null;
    this.zerothAdRequests = zerothAdRequestsStr != null ? Long.valueOf(zerothAdRequestsStr) : null;
    this.extrapolatedAdRequests = extrapolatedAdRequestsStr != null ? Long.valueOf(extrapolatedAdRequestsStr) : null;
    this.bidRequests = bidRequestsStr != null ? Long.valueOf(bidRequestsStr) : null;
    this.bidResponses = bidResponsesStr != null ? Long.valueOf(bidResponsesStr) : null;
    this.bidDensity = bidDensityStr != null ? Double.valueOf(bidDensityStr) : null;
    this.bidRate = bidRateStr != null ? Double.valueOf(bidRateStr) : null;
    this.winRate = winRateStr != null ? Double.valueOf(winRateStr) : null;
    this.fillRate = fillRateStr != null ? Double.valueOf(fillRateStr) : null;
    this.refreshRate = refreshRateStr != null ? Double.valueOf(refreshRateStr) : null;
    this.avgTimeToRespond = avgTimeToRespondStr != null ? Long.valueOf(avgTimeToRespondStr) : null;
    this.p99TimeToRespond = p99TimeToRespondStr != null ? Long.valueOf(p99TimeToRespondStr) : null;
    this.p95TimeToRespond = p95TimeToRespondStr != null ? Long.valueOf(p95TimeToRespondStr) : null;
    this.p90TimeToRespond = p90TimeToRespondStr != null ? Long.valueOf(p90TimeToRespondStr) : null;
    this.userIdSent = userIdSentStr != null ? Long.valueOf(userIdSentStr) : null;
    this.sessions = sessionsStr != null ? Long.valueOf(sessionsStr) : null;

    this.pageViews_forNetPageRpm =
        pageViewsForNetPageRpmStr != null ? Long.valueOf(pageViewsForNetPageRpmStr) : null;
    this.pageViews_forPageRpm =
        pageViewsForPageRpmStr != null ? Long.valueOf(pageViewsForPageRpmStr) : null;
    this.pageViews_forPageDensity =
        pageViewsForPageDensityStr != null ? Long.valueOf(pageViewsForPageDensityStr) : null;
    this.revenue_forPageRpm =
        revenueForPageRpmStr != null ? Double.valueOf(revenueForPageRpmStr) : null;
    this.netRevenue_forNetPageRpm =
        netRevenueForNetPageRpmStr != null ? Double.valueOf(netRevenueForNetPageRpmStr) : null;
    this.netRevenue_forNetCpm =
        netRevenueForNetRevenueStr != null ? Double.valueOf(netRevenueForNetRevenueStr) : null;

    this.sessions_forRps =
        sessionsForRpsStr != null ? Long.valueOf(sessionsForRpsStr) : null;
    this.sessions_forNetRps =
        sessionsForNetRpsStr != null ? Long.valueOf(sessionsForNetRpsStr) : null;
    this.revenue_forRps =
        revenueForRpsStr != null ? Double.valueOf(revenueForRpsStr) : null;
    this.netRevenue_forNetRps =
        netRevenueForNetRpsStr != null ? Double.valueOf(netRevenueForNetRpsStr) : null;

    this.revenue = toTwoDecimals(revenue);
    this.netRevenue = toTwoDecimals(netRevenue);
    this.cpm = toTwoDecimals(cpm);
    this.netCpm = toTwoDecimals(netCpm);
    this.viewability = toTwoDecimals(viewability);
    this.pageRpm = toTwoDecimals(pageRpm);
    this.netPageRpm = toTwoDecimals(netPageRpm);
    this.pageDensity = toTwoDecimals(pageDensity);
    this.timeToRespond = toTwoDecimals(timeToRespond);
    this.winRate = toTwoDecimals(winRate);
    this.fillRate = toTwoDecimals(fillRate);
    this.refreshRate = toTwoDecimals(refreshRate);
    this.bidRate = toTwoDecimals(bidRate);
    this.bidDensity = toTwoDecimals(bidDensity);
    this.rps = toTwoDecimals(rps);
    this.netRps = toTwoDecimals(netRps);
  }

  public static Double toTwoDecimals(Double value) {
    if (value == null) {
      return null;
    }
    return Math.floor(value * 100.0) / 100.0;
  }
}
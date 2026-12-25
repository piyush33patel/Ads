package com.ads.analytics.config;

import static com.ads.analytics.constant.HomeStorageType.AD_UNIT_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.BROWSER_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.BROWSER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.COUNTRY_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.COUNTRY_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DATE_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DEVICE_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DEVICE_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DOMAIN_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.DOMAIN_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.OS_BIDDER_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.OS_BREAKDOWN;
import static com.ads.analytics.constant.HomeStorageType.OVERALL_PERFORMANCE;
import static com.ads.analytics.constant.HomeStorageType.REFRESH_BREAKDOWN;

import com.ads.analytics.constant.HomeStorageType;
import com.ads.analytics.dto.QueryParams;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StorageConfig {

  private final Map<HomeStorageType, QueryParams> storageConfig = new HashMap<>();

  public StorageConfig() {
    putOverallPerformance();
    putDateBidderBreakdown();
    putBidderBreakdown();
    putAdUnitBreakdown();
    putDomainBreakdown();
    putDomainBidderCodeBreakdown();
    putCountryBreakdown();
    putCountryBidderBreakdown();
    putDeviceBreakdown();
    putDeviceBidderBreakdown();
    putBrowserBreakdown();
    putBrowserBidderBreakdown();
    putOsBreakdown();
    putOsBidderBreakdown();
    putRefreshBreakdown();
  }

  private void putOverallPerformance() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("date", "domain")))
        .filters("[]")
        .metrics(
            List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "pageViews", "pageRpm",
                "netPageRpm", "sessions", "rps", "netRps", "pageDensity", "fillRate"))
        .build();
    storageConfig.put(OVERALL_PERFORMANCE, qp);
  }

  private void putDateBidderBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("date", "domain", "bidderCode")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(DATE_BIDDER_BREAKDOWN, qp);
  }

  private void putBidderBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("bidderCode", "domain")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(BIDDER_BREAKDOWN, qp);
  }

  private void putAdUnitBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("adUnit", "domain")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "fillRate",
            "extrapolatedAdRequests"))
        .build();
    storageConfig.put(AD_UNIT_BREAKDOWN, qp);
  }

  private void putDomainBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("domain")))
        .filters("[]")
        .metrics(
            List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "pageViews", "pageRpm",
                "netPageRpm", "sessions", "rps", "netRps", "pageDensity"))
        .build();
    storageConfig.put(DOMAIN_BREAKDOWN, qp);
  }

  private void putDomainBidderCodeBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("domain", "bidderCode")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(DOMAIN_BIDDER_BREAKDOWN, qp);
  }

  private void putCountryBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("country", "domain")))
        .filters("[]")
        .metrics(
            List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "pageViews", "pageRpm",
                "netPageRpm", "sessions", "rps", "netRps"))
        .build();
    storageConfig.put(COUNTRY_BREAKDOWN, qp);
  }

  private void putCountryBidderBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(new ArrayList<>(List.of("country", "domain", "bidderCode")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(COUNTRY_BIDDER_BREAKDOWN, qp);
  }

  private void putDeviceBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx")
        .dimensions(new ArrayList<>(List.of("deviceCategory", "domain")))
        .filters("[]")
        .metrics(
            List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "pageViews", "pageRpm",
                "netPageRpm", "sessions", "rps", "netRps"))
        .build();
    storageConfig.put(DEVICE_BREAKDOWN, qp);
  }

  private void putDeviceBidderBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx")
        .dimensions(new ArrayList<>(List.of("deviceCategory", "domain", "bidderCode")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(DEVICE_BIDDER_BREAKDOWN, qp);
  }

  private void putBrowserBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx")
        .dimensions(new ArrayList<>(List.of("browserCategory", "domain")))
        .filters("[]")
        .metrics(
            List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "pageViews", "pageRpm",
                "netPageRpm", "sessions", "rps", "netRps"))
        .build();
    storageConfig.put(BROWSER_BREAKDOWN, qp);
  }

  private void putBrowserBidderBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx")
        .dimensions(new ArrayList<>(List.of("browserCategory", "domain", "bidderCode")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(BROWSER_BIDDER_BREAKDOWN, qp);
  }

  private void putOsBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx")
        .dimensions(new ArrayList<>(List.of("operatingSystem", "domain")))
        .filters("[]")
        .metrics(
            List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue", "pageViews", "pageRpm",
                "netPageRpm", "sessions", "rps", "netRps"))
        .build();
    storageConfig.put(OS_BREAKDOWN, qp);
  }

  private void putOsBidderBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid,adx")
        .dimensions(new ArrayList<>(List.of("operatingSystem", "domain", "bidderCode")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(OS_BIDDER_BREAKDOWN, qp);
  }

  private void putRefreshBreakdown() {
    QueryParams qp = QueryParams.builder()
        .reports("prebid")
        .dimensions(new ArrayList<>(List.of("refreshCount", "domain")))
        .filters("[]")
        .metrics(List.of("cpm", "netCpm", "impressions", "revenue", "netRevenue"))
        .build();
    storageConfig.put(REFRESH_BREAKDOWN, qp);
  }

  public QueryParams getStorageQueryParams(HomeStorageType storageType) {
    return storageConfig.get(storageType);
  }

}
package com.ads.analytics.constant;

public class GenericConstants {

  public static final String CORRELATION_ID = "X-Correlation-Id";

  public static final String PREBID_REPORTING = "PREBID_REPORTING";
  public static final String ADX_REPORTING = "ADX_REPORTING";
  public static final String APS_REPORTING = "APS_REPORTING";
  public static final String OPEN_BIDDING_REPORTING = "OPEN_BIDDING_REPORTING";
  public static final String TOTAL_IMPRESSIONS_REPORTING = "TOTAL_IMPRESSIONS_REPORTING";
  public static final String PAGE_VIEW_REPORTING = "PAGE_VIEW_REPORTING";
  public static final String SESSION_REPORTING = "SESSION_REPORTING";
  public static final String REPLICATED_SESSION_REPORTING = "REPLICATED_SESSION_REPORTING";
  public static final String PREBID_INSIGHTS_REPORTING = "PREBID_INSIGHTS_REPORTING";
  public static final String HOME_STORAGE_REPORTING = "HOME_STORAGE_REPORTING";

  public static final String TOTAL_IMPRESSIONS_REPLICATION = "TOTAL_IMPRESSIONS_REPLICATION";
  public static final String ADX_REPLICATION = "ADX_REPLICATION";
  public static final String APS_REPLICATION = "APS_REPLICATION";
  public static final String OPEN_BIDDING_REPLICATION = "OPEN_BIDDING_REPLICATION";
  public static final String HOME_STORAGE_REPLICATION = "HOME_STORAGE_REPLICATION";
  public static final String SESSION_REPLICATION = "SESSION_REPLICATION";

  public static final String CF_VIEWER_COUNTRY = "CloudFront-Viewer-Country";
  public static final String CF_VIEWER_COUNTRY_REGION = "CloudFront-Viewer-Country-Region";
  public static final String CF_USER_AGENT = "User-Agent";
  public static final String X_FORWARDED_FOR = "X-Forwarded-For";

  public static final String BID_LOGS_BUCKET = "ads-analytics-bid-logs";
  public static final String FILES_BUCKET = "ads-analytics-files";
  public static final String MONITORING_BUCKET = "ads-analytics-monitoring";
  public static final String HOME_STORAGE_FILES_PREFIX = "home-storage/";

  public static final String EMPTY_STRING = "";

  public static final String WRAP_ID_CATEGORY = "wrapId";
  public static final String WRAP_ID_2_CATEGORY = "wrapid";

  public static final String OPEN_BIDDING_BIDDER_CODE = "Open Bidding";
  public static final String ADX_BIDDER_CODE = "Adx";
  public static final String APS_BIDDER_CODE = "Amazon";

  public static final String CURRENCY_USD = "USD";

  // exports for this account must be rejected to avoid leaking real names
  public static final String DEMO_EMAIL = "demo@example.com";

  public static final String[] ERROR_EMAIL_RECIPIENTS = {"piyush0723patel@gmail.com"};
}
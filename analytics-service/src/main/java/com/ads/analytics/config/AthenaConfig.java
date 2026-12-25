package com.ads.analytics.config;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class AthenaConfig {

  public static final String CACHE_CRON_WORKGROUP = "cache-cron";
  public static final String HOME_STORAGE_WORKGROUP = "home-storage";
  public static final String PRIMARY_WORKGROUP = "primary";

  private String database = "ads-analytics-glue-db";
  private String workGroup = PRIMARY_WORKGROUP;
  private String outputLocation = "s3://ads-analytics-query-results/";
  private String region = "us-east-1";
  private boolean cacheEnabled = false;
  private int cacheDurationMinutes = 60;

  // Stage 1 (fan-out) : each report leg's SELECT is wrapped in an UNLOAD that writes parquet
  // Stage 2 (fusion)  : a single query reads those legs back through the external table
  // partition-projected on (request_id, report_type) so only the current request's folders
  // are scanned then fuses, names countries and computes ratios in pure SQL.
  private String serverlessStageLocation = "s3://ads-analytics-serverless-stage/";
  private String serverlessStageTable = "serverless_report_stage";
  private String countryLookupTable = "country_lookup";

  private int serverlessPreviewRowLimit = 1000;
  private int presignedUrlExpiryMinutes = 15;
  // the client is told it expires sooner
  private int downloadUrlReuseMinutes = 10;
}
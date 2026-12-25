package com.ads.analytics.constant;

import lombok.Getter;

@Getter
public enum S3LogFile {


  CRON_HOME_STORAGE("cron_home_storage.json"),
  CRON_REPLICATION("cron_replication.json"),
  CRON_PARTITION("cron_partition.json"),
  CRON_CLEANUP("cron_cleanup.json"),
  CRON_REPORT_SCHEDULE("cron_report_schedule.json"),
  WARNING("warning.json"),
  ERROR("error.json");

  private final String filename;

  S3LogFile(String filename) {
    this.filename = filename;
  }

  @Override
  public String toString() {
    return filename;
  }
}
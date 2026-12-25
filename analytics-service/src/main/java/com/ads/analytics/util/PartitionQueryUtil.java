package com.ads.analytics.util;

import static com.ads.analytics.constant.GenericConstants.BID_LOGS_BUCKET;

import java.time.LocalDate;
import java.util.List;

public class PartitionQueryUtil {

  public static String getStatementForEventAndDomainForEventLogs(String tableName,
      List<String> domainHosts, List<String> events, LocalDate dateFrom, LocalDate dateTo) {
    String stmt = "ALTER TABLE %s ADD IF NOT EXISTS ";
    String partition = "PARTITION (event='%s', domain='%s', partition_date='%s-%s-%s') ";
    String location = "LOCATION 's3://" + BID_LOGS_BUCKET
        + "/logs/event=%s/domain=%s/year=%s/month=%s/day=%s/' ";

    StringBuilder str = new StringBuilder();
    for (String event : events) {
      for (String host : domainHosts) {
        for (LocalDate date = dateFrom; !date.isAfter(dateTo); date = date.plusDays(1)) {
          String year = String.valueOf(date.getYear());
          String month = String.format("%02d", date.getMonthValue());
          String day = String.format("%02d", date.getDayOfMonth());
          str.append(String.format(partition, event, host, year, month, day));
          str.append(String.format(location, event, host, year, month, day));
        }
      }
    }

    return String.format(stmt, tableName) + str;
  }
}
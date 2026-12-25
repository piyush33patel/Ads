package com.ads.analytics.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrebidRevenueShareDto {

  @CsvBindByName(column = "bidderCode")
  private String bidderCode;
  @CsvBindByName(column = "domain")
  private String domain; // This is the domain hostname
  @CsvBindByName(column = "wrapId")
  private String wrapId;
  @CsvBindByName(column = "revenueShare")
  private Float revenueShare;
  @CsvBindByName(column = "domain_display_name")
  private String domainDisplayName;
  @CsvBindByName(column = "client")
  private String client;
  @CsvBindByName(column = "account_manager")
  private String accountManager;
}
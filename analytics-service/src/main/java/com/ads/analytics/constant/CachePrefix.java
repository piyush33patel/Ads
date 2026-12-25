package com.ads.analytics.constant;

public class CachePrefix {

  public static String GAM_CREDENTIAL_ALL = "GAM_CREDENTIAL_ALL";

  public static String GAM_CREDENTIAL_NETWORK_CODE(String networkCode) {
    return String.format("GAM_CREDENTIAL_NETWORK_CODE_%s", networkCode);
  }

  public static String HOME_STORAGE(String pathEmail, String duration, String storageType) {
    return String.format("HOME_STORAGE_%s_%s_%s", pathEmail, duration, storageType);
  }

  public static String PAYMENTS(String pathEmail, String dateFrom, String dateTo) {
    return String.format("PAYMENTS_%s_%s_%s", pathEmail, dateFrom, dateTo);
  }

  public static String ALL_PUBLISHER_EMAILS = "ALL_PUBLISHER_EMAILS";
  public static String ALL_EMAIL_WRAPPER_MAPPING = "ALL_EMAIL_WRAPPER_MAPPING";

  public static String WRAPPER_IDS_BY_EMAIL(String email) {
    return String.format("WRAPPER_IDS_BY_EMAIL_%s", email);
  }
}
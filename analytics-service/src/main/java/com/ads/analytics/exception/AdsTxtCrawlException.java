package com.ads.analytics.exception;

public class AdsTxtCrawlException extends RuntimeException {

  public AdsTxtCrawlException(String message) {
    super(message);
  }

  public AdsTxtCrawlException(String message, Throwable cause) {
    super(message, cause);
  }
}
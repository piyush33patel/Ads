package com.ads.analytics.service;

import com.ads.analytics.dto.QueryParams;
import java.time.LocalDate;

public interface IReplicationService {

  default void replicate(LocalDate dateFrom, LocalDate dateTo) {
    throw new RuntimeException("This method to be overridden by Reporting Replication");
  }

  default void replicate(QueryParams queryParams, String duration, String storageType) {
    throw new RuntimeException("This method to be overridden by HomeStorage Replication");
  }
}
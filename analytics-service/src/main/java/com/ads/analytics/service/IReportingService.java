package com.ads.analytics.service;

import com.ads.analytics.dto.Filter;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.WrapperDto;
import java.util.Date;
import java.util.List;

public interface IReportingService {

  String getQueryStatement(List<String> domain, Date dateFrom, Date dateTo, List<Date> dates,
      List<String> dimensions, List<String> metrics, List<Filter> filters);

  ReportFetchResult fetchReport(List<WrapperDto> domainHosts, QueryParams queryParams);
}
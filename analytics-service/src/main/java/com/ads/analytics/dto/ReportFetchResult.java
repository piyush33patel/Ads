package com.ads.analytics.dto;

import java.util.List;

public record ReportFetchResult(List<AnalyticsRowDto> rows, String queryExecutionId) {

}

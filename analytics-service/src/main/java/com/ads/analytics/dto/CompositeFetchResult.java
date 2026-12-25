package com.ads.analytics.dto;

import java.util.List;
import java.util.Map;

public record CompositeFetchResult(List<AnalyticsRowDto> rows,
                                   Map<String, String> queryExecutionIds) {

}

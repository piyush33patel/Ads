package com.ads.analytics.service.util;

import java.util.List;

public record AthenaTypedResult<T>(String queryExecutionId, List<T> rows) {

}

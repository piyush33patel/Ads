package com.ads.analytics.service.util;

import java.util.List;

/**
 * A bounded preview of an Athena result: the (at most {@code previewRowLimit}) mapped rows plus a
 * {@code hasMore} flag indicating the underlying result had additional rows beyond the preview.
 * Used by the serverless (v2) path, which returns a preview in the JSON response and serves the
 * full result from S3 via a download URL rather than materializing every row in the JVM.
 */
public record AthenaPreviewResult<T>(String queryExecutionId, List<T> rows, boolean hasMore) {

}

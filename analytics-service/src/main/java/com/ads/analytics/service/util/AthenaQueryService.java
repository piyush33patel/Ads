package com.ads.analytics.service.util;

import com.ads.analytics.config.AthenaConfig;
import com.ads.analytics.config.AthenaWorkGroupContext;
import com.ads.analytics.exception.TooManyRowsException;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.athena.AthenaClient;
import software.amazon.awssdk.services.athena.model.GetQueryExecutionRequest;
import software.amazon.awssdk.services.athena.model.GetQueryExecutionResponse;
import software.amazon.awssdk.services.athena.model.QueryExecutionContext;
import software.amazon.awssdk.services.athena.model.QueryExecutionState;
import software.amazon.awssdk.services.athena.model.ResultConfiguration;
import software.amazon.awssdk.services.athena.model.ResultReuseByAgeConfiguration;
import software.amazon.awssdk.services.athena.model.ResultReuseConfiguration;
import software.amazon.awssdk.services.athena.model.StartQueryExecutionRequest;
import software.amazon.awssdk.services.athena.model.StartQueryExecutionResponse;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Slf4j
@Component
public class AthenaQueryService {

  private static final int MAX_RESULT_ROWS = 100_000;

  private final AthenaClient athenaClient;
  private final AthenaConfig athenaConfig;
  private final S3Client s3Client;
  private final S3Presigner s3Presigner;

  public AthenaQueryService(AthenaConfig athenaConfig, S3Client s3Client, S3Presigner s3Presigner) {
    this.athenaConfig = athenaConfig;
    this.s3Client = s3Client;
    this.s3Presigner = s3Presigner;
    this.athenaClient = AthenaClient.builder().region(Region.of(athenaConfig.getRegion()))
        .credentialsProvider(DefaultCredentialsProvider.create()).build();
  }

  public <T> AthenaTypedResult<T> executeQuery(String sql, boolean isCacheEnabled,
      Integer cacheDuration, Function<Map<String, String>, T> rowMapper) {
    String queryExecutionId = runQuery(sql, isCacheEnabled, cacheDuration);
    List<T> rows = getResultRows(queryExecutionId, rowMapper);
    return new AthenaTypedResult<>(queryExecutionId, rows);
  }

  /**
   * Serverless (v2) variant of {@link #executeQuery}: runs the query, then reads only a bounded
   * {@code previewRowLimit} preview of the result instead of the whole thing. Never throws the
   * {@link TooManyRowsException} row cap — the full result stays in S3 and is served via
   * {@link #presignResultCsvUrl}. Returns the preview rows and a {@code hasMore} flag.
   */
  public <T> AthenaPreviewResult<T> executeQueryPreview(String sql, boolean isCacheEnabled,
      Integer cacheDuration, Function<Map<String, String>, T> rowMapper, int previewRowLimit) {
    String queryExecutionId = runQuery(sql, isCacheEnabled, cacheDuration);
    return getResultRowsPreview(queryExecutionId, rowMapper, previewRowLimit);
  }

  private String runQuery(String sql, boolean isCacheEnabled, Integer cacheDuration) {
    long startTime = System.currentTimeMillis();
    String queryExecutionId = startQuery(sql, isCacheEnabled, cacheDuration);
    log.info("Athena query started, executionId={}", queryExecutionId);

    waitForQueryToComplete(queryExecutionId);
    log.info("Athena query completed in {}ms, executionId={}",
        System.currentTimeMillis() - startTime, queryExecutionId);
    return queryExecutionId;
  }

  /**
   * Starts a statement that produces no fetchable result set (e.g. an {@code UNLOAD} stage-1 leg),
   * waits for it to finish, and returns its execution id. Result reuse is disabled because
   * {@code UNLOAD} is never served from cache and requires an empty target prefix. Any FAILED /
   * CANCELLED state throws, giving the serverless path its fail-fast semantics.
   */
  public String startAndWait(String sql) {
    return runQuery(sql, false, null);
  }

  public String startQuery(String sql, boolean isCacheEnabled, Integer cacheDuration) {
    // Set up query execution context with database
    QueryExecutionContext context = QueryExecutionContext.builder()
        .database(athenaConfig.getDatabase()).build();

    // Set up result configuration with output location
    ResultConfiguration resultConfig = ResultConfiguration.builder()
        .outputLocation(athenaConfig.getOutputLocation()).build();

    // Set up result reuse configuration for caching
    ResultReuseConfiguration resultReuseConfig = ResultReuseConfiguration.builder()
        .resultReuseByAgeConfiguration(
            ResultReuseByAgeConfiguration.builder().enabled(isCacheEnabled).maxAgeInMinutes(
                    cacheDuration != null ? cacheDuration : athenaConfig.getCacheDurationMinutes())
                .build()).build();

    String workGroup = AthenaWorkGroupContext.getWorkGroup();
    if (workGroup == null) {
      workGroup = athenaConfig.getWorkGroup();
    }

    // Build the start query execution request
    StartQueryExecutionRequest.Builder requestBuilder = StartQueryExecutionRequest.builder()
        .queryString(sql).queryExecutionContext(context).workGroup(workGroup);

    // Only set resultConfiguration and resultReuseConfiguration if using the default "primary" workgroup
    if (AthenaConfig.PRIMARY_WORKGROUP.equals(workGroup)) {
      requestBuilder.resultConfiguration(resultConfig);
      requestBuilder.resultReuseConfiguration(resultReuseConfig);
    }

    StartQueryExecutionRequest request = requestBuilder.build();

    StartQueryExecutionResponse response = athenaClient.startQueryExecution(request);
    log.info("Athena query submitted, executionId={}, database={}, cache={}",
        response.queryExecutionId(), athenaConfig.getDatabase(), isCacheEnabled);
    return response.queryExecutionId();
  }

  private void waitForQueryToComplete(String executionId) {
    GetQueryExecutionRequest getRequest = GetQueryExecutionRequest.builder()
        .queryExecutionId(executionId).build();
    boolean isQueryStillRunning = true;
    while (isQueryStillRunning) {
      GetQueryExecutionResponse getResponse = athenaClient.getQueryExecution(getRequest);
      QueryExecutionState state = getResponse.queryExecution().status().state();
      switch (state) {
        case SUCCEEDED -> {
          log.info("Athena query succeeded, executionId={}", executionId);
          isQueryStillRunning = false;
        }
        case FAILED, CANCELLED -> {
          log.error("Athena query {}, executionId={}", state, executionId);
          throw new RuntimeException("Athena query failed: " + state);
        }
        default -> {
          try {
            TimeUnit.SECONDS.sleep(1);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while waiting for Athena query", ie);
          }
        }
      }
    }
  }

  /**
   * Streams the Athena result CSV from S3 and maps each row to {@code T} on the fly via
   * {@code rowMapper}. The per-row {@code Map<String, String>} is handed to the mapper and then
   * becomes garbage immediately, so when the caller maps straight to a typed DTO the full
   * intermediate {@code List<Map<String, String>>} is never materialized. Pass
   * {@link Function#identity()} (as the no-arg overload does) to keep the raw maps.
   */
  public <T> List<T> getResultRows(String executionId,
      Function<Map<String, String>, T> rowMapper) {
    return streamResultCsv(executionId, rowMapper, null).rows();
  }

  /**
   * Reads at most {@code previewRowLimit} rows of the result CSV (streaming, same dedup as
   * {@link #getResultRows}) and reports whether the underlying result had more rows than that. Used
   * by the serverless path so an arbitrarily large report never fully materializes in the JVM: the
   * preview feeds the on-screen table, the full result is served from S3. Never throws the row
   * cap.
   */
  public <T> AthenaPreviewResult<T> getResultRowsPreview(String executionId,
      Function<Map<String, String>, T> rowMapper, int previewRowLimit) {
    return streamResultCsv(executionId, rowMapper, previewRowLimit);
  }

  /**
   * Shared streaming core for {@link #getResultRows} and {@link #getResultRowsPreview}. Reads the
   * result CSV from S3 row-by-row (never {@code reader.readAll()}) so only one row's
   * {@code String[]} is alive at a time and the whole file is never materialized alongside the
   * result list.
   *
   * <p>A {@code null previewRowLimit} is the legacy (v1) path: it reads every row but throws
   * {@link TooManyRowsException} once {@link #MAX_RESULT_ROWS} is exceeded. A non-null limit is the
   * serverless (v2) preview: it reads at most that many rows and reports any overflow through
   * {@link AthenaPreviewResult#hasMore()} instead of throwing.
   */
  private <T> AthenaPreviewResult<T> streamResultCsv(String executionId,
      Function<Map<String, String>, T> rowMapper, Integer previewRowLimit) {
    S3ResultLocation location = resolveResultLocation(executionId);
    String outputUri = location.uri();

    log.info("Reading result CSV from S3 (previewLimit={}), uri={}", previewRowLimit, outputUri);
    GetObjectRequest s3Request = GetObjectRequest.builder().bucket(location.bucket())
        .key(location.key()).build();

    try (var s3InputStream = s3Client.getObject(s3Request);
        var reader = new CSVReader(new InputStreamReader(s3InputStream, StandardCharsets.UTF_8))) {

      String[] headers = reader.readNext();
      if (headers == null) {
        log.warn("Athena result CSV is empty, executionId={}", executionId);
        return new AthenaPreviewResult<>(executionId, new ArrayList<>(), false);
      }

      // Pre-size each row map to avoid rehashing while inserting the columns.
      int mapCapacity = (int) (headers.length / 0.75f) + 1;
      // Pool of distinct cell values: ad-report columns (dates, statuses, ids)
      // repeat heavily across rows, so we keep one String instance per distinct
      // value instead of one per cell. Discarded after the loop.
      Map<String, String> valuePool = new HashMap<>();

      List<T> results = new ArrayList<>();
      String[] values;
      boolean hasMore = false;
      while ((values = reader.readNext()) != null) {
        if (previewRowLimit != null && results.size() >= previewRowLimit) {
          // One row beyond the preview exists → the caller should offer the full-CSV download.
          hasMore = true;
          break;
        }
        if (previewRowLimit == null && results.size() >= MAX_RESULT_ROWS) {
          log.warn("Athena result exceeds row cap of {}, executionId={}", MAX_RESULT_ROWS,
              executionId);
          throw new TooManyRowsException("too many rows, please reduce dimensions or date range");
        }
        // Map each row immediately; for typed mappers the map is then unreachable and can be
        // collected, so the intermediate map list never builds up.
        results.add(rowMapper.apply(buildRowMap(headers, values, mapCapacity, valuePool)));
      }
      log.info("CSV parsed, rows={}, hasMore={}, distinctValues={}", results.size(), hasMore,
          valuePool.size());
      return new AthenaPreviewResult<>(executionId, results, hasMore);

    } catch (IOException | CsvException e) {
      throw new RuntimeException(
          "Failed to read Athena result CSV from S3: " + outputUri, e);
    }
  }

  /**
   * Builds one result-row map from a CSV row, sharing distinct cell values through
   * {@code valuePool} so repeated column values (dates, statuses, ids) keep a single String
   * instance rather than one per cell.
   */
  private static Map<String, String> buildRowMap(String[] headers, String[] values, int mapCapacity,
      Map<String, String> valuePool) {
    Map<String, String> map = new HashMap<>(mapCapacity);
    for (int i = 0; i < headers.length && i < values.length; i++) {
      String value = values[i];
      if (value == null || value.isEmpty()) {
        map.put(headers[i], null);
      } else {
        map.put(headers[i], valuePool.computeIfAbsent(value, v -> v));
      }
    }
    return map;
  }

  /**
   * Presigns a direct-download URL for a completed query's result CSV in S3, valid for
   * {@code presignedUrlExpiryMinutes}. The browser downloads straight from S3 (as
   * {@code attachment; filename=...}), so the JVM never streams the full result — the key enabler
   * for serving reports larger than the legacy row cap. Assumes the execution SUCCEEDED.
   */
  public String presignResultCsvUrl(String executionId, String downloadFilename) {
    S3ResultLocation location = resolveResultLocation(executionId);

    GetObjectRequest getRequest = GetObjectRequest.builder().bucket(location.bucket())
        .key(location.key())
        .responseContentDisposition("attachment; filename=\"" + downloadFilename + "\"")
        .responseContentType("text/csv").build();

    GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
        .signatureDuration(Duration.ofMinutes(athenaConfig.getPresignedUrlExpiryMinutes()))
        .getObjectRequest(getRequest).build();

    PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(presignRequest);
    log.info("Presigned result CSV download, executionId={}, expiryMinutes={}", executionId,
        athenaConfig.getPresignedUrlExpiryMinutes());
    return presigned.url().toString();
  }

  /**
   * Opens a completed query's full result CSV as an S3 stream paired with its byte length. The bytes
   * are never buffered as rows in the JVM — callers stream them straight through (e.g. into a Google
   * Drive upload), so heap stays flat regardless of result size. The caller must close the returned
   * {@link CsvStream}. Assumes the execution SUCCEEDED.
   */
  public CsvStream openResultCsvStream(String executionId) {
    S3ResultLocation location = resolveResultLocation(executionId);
    GetObjectRequest s3Request = GetObjectRequest.builder().bucket(location.bucket())
        .key(location.key()).build();
    ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(s3Request);
    return new CsvStream(stream, stream.response().contentLength());
  }

  /**
   * Reads the single scalar value of a one-row, one-column result (e.g. {@code SELECT COUNT(*)}) as
   * a long, without materializing the result set. Returns 0 for an empty result.
   */
  public long readScalarLong(String executionId) {
    S3ResultLocation location = resolveResultLocation(executionId);
    GetObjectRequest s3Request = GetObjectRequest.builder().bucket(location.bucket())
        .key(location.key()).build();
    try (var s3InputStream = s3Client.getObject(s3Request);
        var reader = new CSVReader(new InputStreamReader(s3InputStream, StandardCharsets.UTF_8))) {
      reader.readNext(); // header row
      String[] row = reader.readNext();
      if (row == null || row.length == 0 || row[0] == null || row[0].isBlank()) {
        return 0L;
      }
      return Long.parseLong(row[0].trim());
    } catch (IOException | CsvException | NumberFormatException e) {
      throw new RuntimeException(
          "Failed to read scalar Athena result from S3, executionId=" + executionId, e);
    }
  }

  /**
   * Resolves a completed query execution's result object in S3 (bucket + key) from its output
   * location URI.
   */
  private S3ResultLocation resolveResultLocation(String executionId) {
    GetQueryExecutionRequest execRequest = GetQueryExecutionRequest.builder()
        .queryExecutionId(executionId).build();
    GetQueryExecutionResponse execResponse = athenaClient.getQueryExecution(execRequest);
    String outputUri = execResponse.queryExecution().resultConfiguration().outputLocation();
    URI s3Uri = URI.create(outputUri);
    return new S3ResultLocation(s3Uri.getHost(), s3Uri.getPath().substring(1), outputUri);
  }

  private record S3ResultLocation(String bucket, String key, String uri) {

  }

  /**
   * A result-CSV S3 stream plus its byte length, for streaming pass-through uploads (never buffered
   * in the JVM). Closing it closes the underlying S3 stream.
   */
  public record CsvStream(InputStream stream, long contentLength) implements Closeable {

    @Override
    public void close() throws IOException {
      stream.close();
    }
  }
} 
package com.ads.analytics.service.util;

import static com.ads.analytics.constant.GenericConstants.CURRENCY_USD;

import com.ads.analytics.entity.GamCredential;
import com.ads.analytics.service.miscellaneous.ProjectSecretService;
import com.google.api.ads.admanager.axis.factory.AdManagerServices;
import com.google.api.ads.admanager.axis.utils.v202602.ReportDownloader;
import com.google.api.ads.admanager.axis.utils.v202602.StatementBuilder;
import com.google.api.ads.admanager.axis.v202602.Column;
import com.google.api.ads.admanager.axis.v202602.CustomTargetingKeyPage;
import com.google.api.ads.admanager.axis.v202602.CustomTargetingServiceInterface;
import com.google.api.ads.admanager.axis.v202602.CustomTargetingValue;
import com.google.api.ads.admanager.axis.v202602.CustomTargetingValuePage;
import com.google.api.ads.admanager.axis.v202602.Date;
import com.google.api.ads.admanager.axis.v202602.DateRangeType;
import com.google.api.ads.admanager.axis.v202602.Dimension;
import com.google.api.ads.admanager.axis.v202602.ExportFormat;
import com.google.api.ads.admanager.axis.v202602.ReportDownloadOptions;
import com.google.api.ads.admanager.axis.v202602.ReportJob;
import com.google.api.ads.admanager.axis.v202602.ReportQuery;
import com.google.api.ads.admanager.axis.v202602.ReportQueryAdUnitView;
import com.google.api.ads.admanager.axis.v202602.ReportServiceInterface;
import com.google.api.ads.admanager.lib.client.AdManagerSession;
import com.google.api.ads.common.lib.exception.ValidationException;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.common.collect.ImmutableList;
import org.apache.axis.AxisFault;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AdManagerService {

  private final AdManagerServices adManagerServices;
  private final GoogleCredential credential;
  private final ProjectSecretService secretService;

  private AdManagerSession adManagerSession;
  private final String applicationName;

  public AdManagerService(ProjectSecretService secrets, ProjectSecretService secretService) {
    this.secretService = secretService;
    try {
      try (InputStream stream = new ByteArrayInputStream(
          secrets.getGamKeyJson().getBytes(StandardCharsets.UTF_8))) {
        credential = GoogleCredential.fromStream(stream)
            .createScoped(ImmutableList.of("https://www.googleapis.com/auth/dfp"));
      }
      this.applicationName = secrets.getGamAppName();
      this.adManagerServices = new AdManagerServices();
      log.info("The AdManagerService has been created.");
    } catch (Exception e) {
      throw new IllegalStateException("Failed to initialize GAM session.", e);
    }
  }

  public void init(String networkCode) {
    try {
      this.adManagerSession = new AdManagerSession.Builder()
          .withApplicationName(this.applicationName)
          .withNetworkCode(networkCode)
          .withOAuth2Credential(credential)
          .build();
    } catch (ValidationException e) {
      throw new RuntimeException(e);
    }
  }

  public void initWithOAuthToken(GamCredential credential) {
    try {
      GoogleCredential oauthCredential = new GoogleCredential.Builder().setTransport(
              GoogleNetHttpTransport.newTrustedTransport())
          .setJsonFactory(JacksonFactory.getDefaultInstance())
          .setClientSecrets(secretService.getGamClientId(), secretService.getGamClientSecret())
          .build().setRefreshToken(credential.getRefreshToken());

      // Create AdManager session with OAuth credential
      this.adManagerSession = new AdManagerSession.Builder()
          .withApplicationName(this.applicationName)
          .withNetworkCode(credential.getNetworkCode())
          .withOAuth2Credential(oauthCredential)
          .build();

      log.info("AdManager session initialized for networkCode={}", credential.getNetworkCode());
    } catch (ValidationException e) {
      log.error(
          "Failed to initialize AdManager session with OAuth token for network code={}, exception={}",
          credential.getNetworkCode(), ExceptionUtils.getStackTrace(e));
      throw new RuntimeException("Failed to initialize AdManager session with OAuth token", e);
    } catch (GeneralSecurityException | IOException e) {
      throw new RuntimeException(e);
    }
  }

  public List<Map<String, String>> getReport(Dimension[] dimensions, Column[] columns,
      String whereClause, LocalDate startDate, LocalDate endDate) throws Exception {
    log.info(
        "Fetching the report for dimensions={}, columns={}, where={}, startDate={}, endDate={}",
        dimensions, columns, whereClause, startDate, endDate);
    ReportServiceInterface reportService = adManagerServices.get(adManagerSession,
        ReportServiceInterface.class);

    ReportQuery query = new ReportQuery();
    query.setDimensions(dimensions);
    query.setColumns(columns);
    query.setDateRangeType(DateRangeType.CUSTOM_DATE);
    query.setStartDate(toAdManagerDate(startDate));
    query.setEndDate(toAdManagerDate(endDate));
    query.setReportCurrency(CURRENCY_USD);
    // Set AdUnitView as HIERARCHICAL, to get full ad unit path including all levels
    query.setAdUnitView(ReportQueryAdUnitView.FLAT);

    if (whereClause != null && !whereClause.isBlank()) {
      StatementBuilder sb = new StatementBuilder().where(whereClause);
      query.setStatement(sb.toStatement());
    }

    log.info("Running the report job");
    ReportJob job = new ReportJob();
    job.setReportQuery(query);
    job = reportService.runReportJob(job);
    log.info("Waiting for the report job to finish");
    ReportDownloader downloader = new ReportDownloader(reportService, job.getId());
    downloader.waitForReportReady();

    log.info("Downloading the report");
    ReportDownloadOptions options = new ReportDownloadOptions();
    options.setExportFormat(ExportFormat.CSV_DUMP);
    options.setUseGzipCompression(true);

    log.info("Fetching the report from the URL");
    URL downloadUrl = downloader.getDownloadUrl(options);

    log.info("Parsing the report to CSV from the URL");
    return parseCsvFromUrl(downloadUrl);

  }

  private List<Map<String, String>> parseCsvFromUrl(URL url) throws IOException {
    List<Map<String, String>> rows = new ArrayList<>();

    try (InputStream in = url.openStream();
        GZIPInputStream gis = new GZIPInputStream(in);
        InputStreamReader isr = new InputStreamReader(gis, StandardCharsets.UTF_8);
        BufferedReader reader = new BufferedReader(isr)) {

      String headerLine = reader.readLine();
      if (headerLine == null) {
        return rows;
      }
      String[] headers = splitCsvLine(headerLine);
      String line;
      while ((line = reader.readLine()) != null) {
        String[] parts = splitCsvLine(line);
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < headers.length && i < parts.length; i++) {
          map.put(headers[i], parts[i]);
        }
        rows.add(map);
      }
    } catch (Exception e) {
      log.error("Ad Manager report downloading failed={}", ExceptionUtils.getStackTrace(e));
      throw new RuntimeException(e);
    }
    return rows;
  }

  private String[] splitCsvLine(String line) {
    return Objects.requireNonNullElse(line, "").split(",");
  }

  private Date toAdManagerDate(LocalDate date) {
    Date d = new Date();
    d.setYear(date.getYear());
    d.setMonth(date.getMonthValue());
    d.setDay(date.getDayOfMonth());
    return d;
  }

  public List<Map<String, Object>> getTargetingValuesByKeyId(long keyId) throws RemoteException {
    CustomTargetingServiceInterface service = adManagerServices.get(adManagerSession,
        CustomTargetingServiceInterface.class);

    StatementBuilder sb = new StatementBuilder()
        .where("customTargetingKeyId = :keyId")
        .withBindVariableValue("keyId", keyId)
        .limit(StatementBuilder.SUGGESTED_PAGE_LIMIT)
        .offset(0);

    List<Map<String, Object>> values = new ArrayList<>();
    while (true) {
      CustomTargetingValuePage page = retryOnServerError(
          "getCustomTargetingValuesByStatement(keyId=" + keyId + ")",
          () -> service.getCustomTargetingValuesByStatement(sb.toStatement()));
      if (page.getResults() == null || page.getResults().length == 0) {
        break;
      }
      for (CustomTargetingValue v : page.getResults()) {
        Map<String, Object> row = new HashMap<>();
        row.put("name", v.getName());
        row.put("id", v.getId());
        values.add(row);
      }
      sb.increaseOffsetBy(StatementBuilder.SUGGESTED_PAGE_LIMIT);
    }
    return values;
  }

  public List<Map<String, Object>> getAllTargetingKeys() throws RemoteException {
    CustomTargetingServiceInterface service = adManagerServices.get(adManagerSession,
        CustomTargetingServiceInterface.class);

    StatementBuilder sb = new StatementBuilder()
          .limit(StatementBuilder.SUGGESTED_PAGE_LIMIT)
        .offset(0);

    List<Map<String, Object>> keys = new ArrayList<>();
    while (true) {
      CustomTargetingKeyPage page = retryOnServerError(
          "getCustomTargetingKeysByStatement",
          () -> service.getCustomTargetingKeysByStatement(sb.toStatement()));
      if (page.getResults() == null || page.getResults().length == 0) {
        break;
      }
      for (var key : page.getResults()) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", key.getId());
        row.put("name", key.getName());
        row.put("displayName", key.getDisplayName());
        row.put("type", key.getType() != null ? key.getType().getValue() : null);
        row.put("status", key.getStatus() != null ? key.getStatus().getValue() : null);
        keys.add(row);
      }
      sb.increaseOffsetBy(StatementBuilder.SUGGESTED_PAGE_LIMIT);
    }
    return keys;
  }

  public Long getKeyIdByName(String keyName) throws RemoteException {
    CustomTargetingServiceInterface service = adManagerServices.get(adManagerSession,
        CustomTargetingServiceInterface.class);

    StatementBuilder sb = new StatementBuilder()
        .where("name = :name")
        .withBindVariableValue("name", keyName)
        .limit(1);

    CustomTargetingKeyPage page = retryOnServerError(
        "getCustomTargetingKeysByStatement(keyName=" + keyName + ")",
        () -> service.getCustomTargetingKeysByStatement(sb.toStatement()));

    if (page.getResults() != null && page.getResults().length > 0) {
      return page.getResults()[0].getId();
    }

    throw new RuntimeException("Targeting key not found with name: " + keyName);
  }

  private static final int MAX_RETRIES = 5;
  private static final long INITIAL_BACKOFF_MS = 5000;
  private static final long MAX_BACKOFF_MS = 60000;

  @FunctionalInterface
  interface RetryableCall<T> {
    T execute() throws RemoteException;
  }

  private <T> T retryOnServerError(String operationName, RetryableCall<T> call)
      throws RemoteException {
    long backoffMs = INITIAL_BACKOFF_MS;
    for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
      try {
        return call.execute();
      } catch (RemoteException e) {
        if (attempt == MAX_RETRIES || !isTransientServerError(e)) {
          throw e;
        }
        log.warn("{} failed (attempt {}/{}), retrying in {}ms: {}",
            operationName, attempt, MAX_RETRIES, backoffMs, e.getMessage());
        try {
          Thread.sleep(backoffMs);
        } catch (InterruptedException ie) {
          Thread.currentThread().interrupt();
          throw e;
        }
        backoffMs = Math.min(backoffMs * 2, MAX_BACKOFF_MS);
      }
    }
    throw new RemoteException("Retry exhausted for " + operationName);
  }

  private boolean isTransientServerError(RemoteException e) {
    if (e instanceof AxisFault axisFault) {
      String faultString = axisFault.getFaultString();
      if (faultString != null && faultString.contains("ServerError.SERVER_ERROR")) {
        return true;
      }
    }
    String msg = e.getMessage();
    return msg != null && msg.contains("ServerError.SERVER_ERROR");
  }
}
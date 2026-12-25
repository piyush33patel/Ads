package com.ads.analytics.service;

import static com.ads.analytics.constant.GenericConstants.DEMO_EMAIL;

import com.ads.analytics.dto.SheetsExportRequestDto.SheetsColumnDto;
import com.ads.analytics.dto.SheetsExportValuesRequestDto;
import com.ads.analytics.service.impl.AnalyticsHistoryService;
import com.ads.analytics.service.util.AthenaQueryService;
import com.ads.analytics.service.util.AthenaQueryService.CsvStream;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpResponseException;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.http.javanet.NetHttpTransport;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class SheetsExportService {

  private final SheetsAuthService sheetsAuthService;
  private final AnalyticsHistoryService analyticsHistoryService;
  private final AthenaQueryService athenaQueryService;
  private final ObjectMapper objectMapper;

  private static final String SHEETS_API = "https://sheets.googleapis.com/v4/spreadsheets";
  private static final String SHEET_TAB_TITLE = "Report";
  // insights rows come from the client, so cap them (well past any real table)
  private static final int MAX_CELLS = 100_000;
  private static final int MAX_TITLE_LENGTH = 100;

  // Google Drive resumable upload endpoint; the created file is returned with these fields. Uploading
  // a CSV with target mimeType application/vnd.google-apps.spreadsheet makes Drive convert it to a
  // native Sheet server-side (real static values — no live IMPORTDATA link, no expiry).
  private static final String DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
      + "?uploadType=resumable&supportsAllDrives=true&fields=id,webViewLink";
  private static final String SHEET_MIME_TYPE = "application/vnd.google-apps.spreadsheet";
  // A single Google Sheet is hard-capped at 10,000,000 cells (rows x columns) by Google. A CSV over
  // this can't be converted, so we reject before uploading rather than let Drive fail opaquely.
  private static final long MAX_SHEET_CELLS = 10_000_000L;
  // Drive converts the uploaded CSV into a Sheet server-side; for a large report that response can
  // take well past the Google HTTP client's 20s default read timeout, surfacing as a
  // SocketTimeoutException ("Read timed out") mid-upload. Give the upload a generous ceiling instead.
  private static final int UPLOAD_CONNECT_TIMEOUT_MS = 60_000;
  private static final int UPLOAD_READ_TIMEOUT_MS = 5 * 60_000;

  /**
   * /reports export: streams the report's FULL Athena result CSV straight into Google Drive, which
   * converts it to a native Sheet server-side. The rows never materialize in the JVM heap (constant
   * memory, any row count), so this is not bound by the on-screen preview limit. A report larger
   * than Google Sheets' 10M-cell limit is rejected up front with a clear error. Ownership is
   * enforced by {@link AnalyticsHistoryService}; only serverless (v2) reports are exportable this
   * way.
   */
  public String exportReport(String requestEmail, String correlationId,
      List<SheetsColumnDto> columns) {
    rejectDemoAccount(requestEmail);
    if (correlationId == null || correlationId.isBlank()) {
      throw new IllegalArgumentException("correlationId is required");
    }
    if (columns == null || columns.isEmpty()) {
      throw new IllegalArgumentException("columns are required");
    }

    // Guard the 10M-cell limit BEFORE building/uploading anything: Drive's CSV->Sheet conversion is
    // all-or-nothing, so an oversized report would fail the whole conversion with no sheet produced.
    long rowCount = analyticsHistoryService.getServerlessReportRowCount(correlationId,
        requestEmail);
    if (rowCount == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND,
          "No data found for this report — please re-run it");
    }
    long cells = (long) columns.size() * (rowCount + 1); // +1 for the header row
    if (cells > MAX_SHEET_CELLS) {
      throw tooLargeForSheets(rowCount, columns.size());
    }

    String downloadQeid = analyticsHistoryService.getServerlessDownloadQeid(correlationId,
        requestEmail);
    String title = "Report - " + LocalDate.now();
    return uploadCsvAsSheet(requestEmail, title, downloadQeid);
  }

  /**
   * Streams the labeled result CSV of {@code downloadQeid} from S3 into a Google Drive resumable
   * upload, converting it to a native Sheet. The CSV bytes flow S3-stream -&gt; HTTP-request-body
   * as a pass-through; they are never buffered as rows, so heap stays flat regardless of the report
   * size.
   */
  private String uploadCsvAsSheet(String requestEmail, String title, String downloadQeid) {
    String accessToken = sheetsAuthService.getAccessToken(requestEmail);
    try (CsvStream csv = athenaQueryService.openResultCsvStream(downloadQeid)) {
      HttpRequestFactory requestFactory = new NetHttpTransport().createRequestFactory();

      // 1. Initiate a resumable session. The metadata's TARGET mimeType tells Drive to convert the
      // uploaded CSV into a native Google Sheet.
      HttpRequest initRequest = requestFactory.buildPostRequest(new GenericUrl(DRIVE_UPLOAD_URL),
              jsonContent(Map.of("name", title, "mimeType", SHEET_MIME_TYPE)))
          .setConnectTimeout(UPLOAD_CONNECT_TIMEOUT_MS)
          .setReadTimeout(UPLOAD_READ_TIMEOUT_MS);
      initRequest.getHeaders().setAuthorization("Bearer " + accessToken);
      initRequest.getHeaders().set("X-Upload-Content-Type", "text/csv");
      initRequest.getHeaders().set("X-Upload-Content-Length", String.valueOf(csv.contentLength()));
      HttpResponse initResponse = initRequest.execute();
      String sessionUri = initResponse.getHeaders().getLocation();
      initResponse.disconnect();
      if (sessionUri == null) {
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
            "Google didn't start the Sheets upload session — please try again in a few moments.");
      }

      // 2. Upload the whole CSV in one PUT. The length is known, so nothing is buffered to size it.
      InputStreamContent media = new InputStreamContent("text/csv", csv.stream())
          .setLength(csv.contentLength());
      HttpRequest uploadRequest = requestFactory.buildPutRequest(new GenericUrl(sessionUri), media)
          .setConnectTimeout(UPLOAD_CONNECT_TIMEOUT_MS)
          .setReadTimeout(UPLOAD_READ_TIMEOUT_MS);
      HttpResponse uploadResponse = uploadRequest.execute();
      Map<String, Object> created = objectMapper.readValue(uploadResponse.parseAsString(),
          new TypeReference<>() {
          });

      log.info("Exported report to Google Sheet fileId={} bytes={} requestEmail={}",
          created.get("id"), csv.contentLength(), requestEmail);
      return (String) created.get("webViewLink");
    } catch (HttpResponseException e) {
      throw mapGoogleError(e, requestEmail);
    } catch (IOException e) {
      log.error("Failed to reach Google Drive during Sheets export requestEmail={}: {}",
          requestEmail, ExceptionUtils.getStackTrace(e));
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "Couldn't reach Google to complete the export. This looks like a temporary connectivity "
              + "issue on Google's side — please try again in a few moments.");
    }
  }

  /**
   * /prebid-insights export: writes the exact table the client sees (headers, rows and metadata are
   * the same arrays the CSV download uses).
   */
  public String exportValues(String requestEmail, SheetsExportValuesRequestDto request) {
    rejectDemoAccount(requestEmail);
    if (request.getHeaders() == null || request.getHeaders().isEmpty()) {
      throw new IllegalArgumentException("headers are required");
    }
    if (request.getRows() == null || request.getRows().isEmpty()) {
      throw new IllegalArgumentException("rows are required");
    }

    List<List<Object>> values = new ArrayList<>();
    if (request.getMetadata() != null && !request.getMetadata().isEmpty()) {
      values.addAll(request.getMetadata());
      values.add(List.of());
    }
    values.add(request.getHeaders());
    values.addAll(request.getRows());
    enforceCellCap(values);

    String title = sanitizeTitle(request.getTitle()) + " - " + LocalDate.now();
    return createAndWrite(requestEmail, title, values);
  }

  private String createAndWrite(String requestEmail, String title, List<List<Object>> values) {
    String accessToken = sheetsAuthService.getAccessToken(requestEmail);
    try {
      HttpRequestFactory requestFactory = new NetHttpTransport().createRequestFactory();

      Map<String, Object> createBody = Map.of(
          "properties", Map.of("title", title),
          "sheets", List.of(Map.of("properties", Map.of("title", SHEET_TAB_TITLE))));
      HttpRequest createRequest = requestFactory.buildPostRequest(new GenericUrl(SHEETS_API),
          jsonContent(createBody));
      createRequest.getHeaders().setAuthorization("Bearer " + accessToken);
      HttpResponse createResponse = createRequest.execute();
      Map<String, Object> spreadsheet = objectMapper.readValue(createResponse.parseAsString(),
          new TypeReference<>() {
          });
      String spreadsheetId = (String) spreadsheet.get("spreadsheetId");
      String spreadsheetUrl = (String) spreadsheet.get("spreadsheetUrl");

      // RAW avoids formula injection from cell values; numbers are sent as JSON
      // numbers so they still land as numbers
      GenericUrl writeUrl = new GenericUrl(
          SHEETS_API + "/" + spreadsheetId + "/values/" + SHEET_TAB_TITLE
              + "%21A1?valueInputOption=RAW");
      HttpRequest writeRequest = requestFactory.buildPutRequest(writeUrl,
          jsonContent(Map.of("values", values)));
      writeRequest.getHeaders().setAuthorization("Bearer " + accessToken);
      writeRequest.execute();

      log.info("Successfully exported {} row(s) to Google Sheet spreadsheetId={} requestEmail={}",
          values.size(), spreadsheetId, requestEmail);
      return spreadsheetUrl;
    } catch (HttpResponseException e) {
      // Google's Sheets/Drive API returned a non-2xx (503 backendError, 429
      // rate limit, 5xx outages, etc.). Surface it as a Google-attributed
      // error rather than a generic 500 so the user knows it's not their data.
      throw mapGoogleError(e, requestEmail);
    } catch (IOException e) {
      // Couldn't even reach Google (connect/read timeout, DNS, TLS) — also on
      // Google's/the network's side, not the user's report.
      log.error("Failed to reach Google Sheets API during export requestEmail={}: {}",
          requestEmail, ExceptionUtils.getStackTrace(e));
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "Couldn't reach Google Sheets to complete the export. This looks like a temporary "
              + "connectivity issue on Google's side — please try again in a few moments.");
    }
  }

  /**
   * Translates a Google API HTTP error into a client-facing {@link ResponseStatusException} whose
   * message makes clear the failure originated at Google, not with the user's request.
   */
  private ResponseStatusException mapGoogleError(HttpResponseException e, String requestEmail) {
    int code = e.getStatusCode();
    String googleMessage = extractGoogleMessage(e);
    log.error("Google Sheets API returned an error status={} googleMessage={} requestEmail={}",
        code, googleMessage, requestEmail);

    String detail = (googleMessage != null && !googleMessage.isBlank())
        ? " (Google reported: \"" + googleMessage + "\")" : "";

    // Backstop for the cell-limit: the pre-flight count guards this, but if an oversized CSV ever
    // reaches Drive its conversion fails (typically a 4xx). Map it to the same clear "too large"
    // error rather than a generic Google failure.
    if (isCellLimitError(code, googleMessage)) {
      return new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
          "This report exceeds Google's 10M-cell limit. Use the CSV download for the full report.");
    }

    if (code == 429) {
      return new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
          "Google Sheets is rate-limiting requests right now" + detail
              + ". This is a temporary limit on Google's side — please wait a moment and try again.");
    }
    if (code >= 500) {
      return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "Google Sheets is temporarily unavailable" + detail
              + ". This is an issue on Google's side, not with your report — please try again in a few moments.");
    }
    if (code == 401 || code == 403) {
      return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "Google rejected the Sheets request" + detail
              + ". If this keeps happening, disconnect and reconnect your Google account from the profile menu.");
    }
    return new ResponseStatusException(HttpStatus.BAD_GATEWAY,
        "Google Sheets couldn't complete the export" + detail
            + ". This came back from Google's API — please try again.");
  }

  private String extractGoogleMessage(HttpResponseException e) {
    try {
      String content = e.getContent();
      if (content == null || content.isBlank()) {
        return e.getStatusMessage();
      }
      Map<String, Object> body = objectMapper.readValue(content, new TypeReference<>() {
      });
      Object error = body.get("error");
      if (error instanceof Map<?, ?> errorMap && errorMap.get("message") != null) {
        return errorMap.get("message").toString();
      }
      return e.getStatusMessage();
    } catch (Exception parseError) {
      return e.getStatusMessage();
    }
  }

  private ByteArrayContent jsonContent(Object body) throws IOException {
    return ByteArrayContent.fromString("application/json",
        objectMapper.writeValueAsString(body));
  }

  private void rejectDemoAccount(String requestEmail) {
    if (DEMO_EMAIL.equalsIgnoreCase(requestEmail)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN,
          "Export to Google Sheets is not available for the demo account");
    }
  }

  private ResponseStatusException tooLargeForSheets(long rowCount, int columnCount) {
    return new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
        String.format("This report exceeds Google's 10M-cell limit. Use the CSV download for "
            + "the full report with %s rows and %s columns", rowCount, columnCount));
  }

  /**
   * Whether a Google API error looks like the CSV exceeding a Sheet's cell/grid limit. Google's
   * exact wording isn't guaranteed stable, so this is a best-effort backstop keyed off a 4xx plus
   * size-ish language — the deterministic pre-flight count is the primary guard.
   */
  private boolean isCellLimitError(int code, String googleMessage) {
    if ((code != 400 && code != 413) || googleMessage == null) {
      return false;
    }
    String m = googleMessage.toLowerCase();
    return m.contains("too large") || m.contains("exceed") || m.contains("cell")
        || m.contains("grid") || m.contains("this file is too");
  }

  private void enforceCellCap(List<List<Object>> values) {
    long cells = values.stream().mapToLong(List::size).sum();
    if (cells > MAX_CELLS) {
      throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
          "Export exceeds the maximum size of " + MAX_CELLS + " cells");
    }
  }

  private String sanitizeTitle(String title) {
    if (title == null || title.isBlank()) {
      return "Chart";
    }
    String cleaned = title.replaceAll("\\p{Cntrl}", "").trim();
    return cleaned.length() > MAX_TITLE_LENGTH ? cleaned.substring(0, MAX_TITLE_LENGTH) : cleaned;
  }
}

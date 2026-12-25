package com.ads.analytics.service;

import com.ads.analytics.dto.SheetsStatusDto;
import com.ads.analytics.entity.SheetsCredential;
import com.ads.analytics.repository.SheetsCredentialRepository;
import com.ads.analytics.service.miscellaneous.ProjectSecretService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleRefreshTokenRequest;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Slf4j
@RequiredArgsConstructor
public class SheetsAuthService {

  private final SheetsCredentialRepository sheetsCredentialRepository;
  private final ProjectSecretService secretService;
  private final ObjectMapper objectMapper;

  // drive.file only grants access to files this app creates — enough for
  // create-then-write and non-sensitive, unlike the broader spreadsheets scope
  private static final String DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file";
  private static final Set<String> SCOPES = Set.of(DRIVE_FILE_SCOPE,
      "https://www.googleapis.com/auth/userinfo.email");

  private static final String USERINFO_URL = "https://www.googleapis.com/oauth2/v2/userinfo";
  // refresh slightly before real expiry to absorb clock skew
  private static final long EXPIRY_SKEW_SECONDS = 60;

  public static final String ERROR_NOT_CONNECTED = "SHEETS_NOT_CONNECTED";
  public static final String ERROR_RECONNECT_REQUIRED = "SHEETS_RECONNECT_REQUIRED";
  public static final String ERROR_SCOPE_NOT_GRANTED = "SHEETS_SCOPE_NOT_GRANTED";

  private GoogleAuthorizationCodeFlow getFlow() {
    GoogleClientSecrets.Details details = new GoogleClientSecrets.Details();
    details.setClientId(secretService.getGamClientId());
    details.setClientSecret(secretService.getGamClientSecret());
    GoogleClientSecrets secrets = new GoogleClientSecrets();
    secrets.setWeb(details);
    return new GoogleAuthorizationCodeFlow.Builder(new NetHttpTransport(),
        GsonFactory.getDefaultInstance(), secrets, SCOPES).setAccessType("offline")
        .setApprovalPrompt("force").build();
  }

  public String getAuthorizationUrl(String state) {
    return getFlow().newAuthorizationUrl().setRedirectUri(secretService.getSheetsRedirectUri())
        .setState(state).build();
  }

  public void processCallback(String code, String requestEmail) throws IOException {
    GoogleTokenResponse response = getFlow().newTokenRequest(code)
        .setRedirectUri(secretService.getSheetsRedirectUri()).execute();

    // Google's granular consent lets the user complete the flow with the Drive
    // checkbox unticked; storing that grant would show "connected" but fail
    // every export with insufficient-scopes, so reject it at connect time.
    String grantedScopes = response.getScope();
    if (grantedScopes == null || !Set.of(grantedScopes.split(" ")).contains(DRIVE_FILE_SCOPE)) {
      log.warn("Sheets consent missing drive.file scope for requestEmail={} grantedScopes={}",
          requestEmail, grantedScopes);
      throw new ResponseStatusException(HttpStatus.CONFLICT, ERROR_SCOPE_NOT_GRANTED);
    }

    String googleEmail = fetchGoogleEmail(response.getAccessToken());

    SheetsCredential credential = sheetsCredentialRepository.findByRequestEmail(requestEmail)
        .orElse(new SheetsCredential());
    credential.setRequestEmail(requestEmail);
    credential.setGoogleEmail(googleEmail);
    credential.setAccessToken(response.getAccessToken());
    // Google omits the refresh token on repeat consents; keep the stored one
    if (response.getRefreshToken() != null) {
      credential.setRefreshToken(response.getRefreshToken());
    }
    credential.setTokenExpiry(toExpiry(response.getExpiresInSeconds()));
    sheetsCredentialRepository.save(credential);
    log.info("Sheets credentials saved for requestEmail={} googleEmail={}", requestEmail,
        googleEmail);
  }

  public String getAccessToken(String requestEmail) {
    SheetsCredential credential = sheetsCredentialRepository.findByRequestEmail(requestEmail)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.CONFLICT, ERROR_NOT_CONNECTED));

    if (credential.getAccessToken() != null && credential.getTokenExpiry() != null
        && LocalDateTime.now().plusSeconds(EXPIRY_SKEW_SECONDS)
        .isBefore(credential.getTokenExpiry())) {
      return credential.getAccessToken();
    }
    return refreshAccessToken(credential);
  }

  private String refreshAccessToken(SheetsCredential credential) {
    if (credential.getRefreshToken() == null || credential.getRefreshToken().isEmpty()) {
      sheetsCredentialRepository.delete(credential);
      throw new ResponseStatusException(HttpStatus.CONFLICT, ERROR_RECONNECT_REQUIRED);
    }
    try {
      TokenResponse response = new GoogleRefreshTokenRequest(new NetHttpTransport(),
          GsonFactory.getDefaultInstance(), credential.getRefreshToken(),
          secretService.getGamClientId(), secretService.getGamClientSecret()).execute();
      credential.setAccessToken(response.getAccessToken());
      credential.setTokenExpiry(toExpiry(response.getExpiresInSeconds()));
      sheetsCredentialRepository.save(credential);
      log.info("Refreshed sheets access token for requestEmail={}",
          credential.getRequestEmail());
      return response.getAccessToken();
    } catch (TokenResponseException e) {
      // invalid_grant = refresh token revoked/expired: the stored row is dead,
      // remove it so the user is routed back into the connect flow
      if (e.getDetails() != null && "invalid_grant".equals(e.getDetails().getError())) {
        log.warn("Sheets refresh token rejected for requestEmail={}, deleting credential",
            credential.getRequestEmail());
        sheetsCredentialRepository.delete(credential);
        throw new ResponseStatusException(HttpStatus.CONFLICT, ERROR_RECONNECT_REQUIRED);
      }
      // Non-invalid_grant token errors are Google-side (e.g. 5xx while minting a
      // token) — attribute the failure to Google, keep the stored row intact.
      log.error("Google rejected the sheets token refresh (status={}) for requestEmail={} error={}",
          e.getStatusCode(), credential.getRequestEmail(), ExceptionUtils.getStackTrace(e));
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "Google couldn't refresh the connection to your account right now. This is a temporary "
              + "issue on Google's side — please try the export again in a few moments.");
    } catch (IOException e) {
      log.error("Couldn't reach Google to refresh the sheets token for requestEmail={} exception={}",
          credential.getRequestEmail(), ExceptionUtils.getStackTrace(e));
      throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
          "Couldn't reach Google to refresh the connection to your account. This looks like a "
              + "temporary connectivity issue on Google's side — please try again in a few moments.");
    }
  }

  public SheetsStatusDto getStatus(String requestEmail) {
    return sheetsCredentialRepository.findByRequestEmail(requestEmail)
        .map(credential -> SheetsStatusDto.builder().connected(true)
            .googleEmail(credential.getGoogleEmail()).build())
        .orElse(SheetsStatusDto.builder().connected(false).build());
  }

  /**
   * Deletes only our DB row — deliberately NO Google revoke. GAM shares the same OAuth client and
   * Google tracks the grant per (account x client), so revoking this token could cancel the
   * account's entire grant including GAM's refresh token. Users can revoke fully at
   * myaccount.google.com.
   */
  @Transactional
  public void disconnect(String requestEmail) {
    sheetsCredentialRepository.deleteByRequestEmail(requestEmail);
    log.info("Deleted sheets credential for requestEmail={}", requestEmail);
  }

  private String fetchGoogleEmail(String accessToken) throws IOException {
    HttpRequestFactory requestFactory = new NetHttpTransport().createRequestFactory();
    HttpRequest request = requestFactory.buildGetRequest(new GenericUrl(USERINFO_URL));
    request.getHeaders().setAuthorization("Bearer " + accessToken);
    HttpResponse response = request.execute();
    Map<String, Object> body = objectMapper.readValue(response.parseAsString(),
        new TypeReference<>() {
        });
    return (String) body.get("email");
  }

  private LocalDateTime toExpiry(Long expiresInSeconds) {
    return expiresInSeconds != null ? LocalDateTime.now().plusSeconds(expiresInSeconds) : null;
  }
}

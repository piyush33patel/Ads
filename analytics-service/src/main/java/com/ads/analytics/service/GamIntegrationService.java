package com.ads.analytics.service;

import com.ads.analytics.constant.CachePrefix;
import com.ads.analytics.constant.GamConnectionStatus;
import com.ads.analytics.dto.GamCredentialWrapperDto;
import com.ads.analytics.dto.WrapperBasicDto;
import com.ads.analytics.entity.GamCredential;
import com.ads.analytics.entity.Wrapper;
import com.ads.analytics.repository.GamCredentialRepository;
import com.ads.analytics.repository.WrapperRepository;
import com.ads.analytics.service.miscellaneous.ProjectSecretService;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class GamIntegrationService {

  private final GamCredentialRepository gamCredentialRepository;
  private final WrapperRepository wrapperRepository;
  private final ProjectSecretService secretService;
  private final RedisService redisService;
  private static final String SCOPE = "https://www.googleapis.com/auth/dfp";
  private static final String REVOKE = "https://oauth2.googleapis.com/revoke?token=";
  private static final String NETWORK_URL = "https://admanager.googleapis.com/v1/networks";

  private GoogleAuthorizationCodeFlow getFlow() {
    GoogleClientSecrets.Details details = new GoogleClientSecrets.Details();
    details.setClientId(secretService.getGamClientId());
    details.setClientSecret(secretService.getGamClientSecret());
    GoogleClientSecrets secrets = new GoogleClientSecrets();
    secrets.setWeb(details);
    return new GoogleAuthorizationCodeFlow.Builder(new NetHttpTransport(),
        GsonFactory.getDefaultInstance(), secrets, Collections.singleton(SCOPE)).setAccessType(
        "offline").setApprovalPrompt("force").build();
  }

  public String getAuthorizationUrl() {
    return getFlow().newAuthorizationUrl().setRedirectUri(secretService.getGamRedirectUri())
        .build();
  }

  public void processCallback(String code, String userEmail, String networkCode)
      throws IOException {
    GoogleTokenResponse response = getFlow().newTokenRequest(code)
        .setRedirectUri(secretService.getGamRedirectUri()).execute();

    try {
      validateNetworkAccess(response.getAccessToken(), networkCode);
    } catch (Exception e) {
      log.error("Network validation failed user={} and networkCode={}", userEmail, networkCode);
      try {
        revokeToken(response.getAccessToken());
        log.info("Revoked token due to insufficient network access for user={} and network=Code{}",
            userEmail, networkCode);
      } catch (IOException revokeException) {
        log.error("Failed to revoke token after access validation failure={}",
            ExceptionUtils.getStackTrace(revokeException));
      }
      throw new RuntimeException(
          "You don't have access to networkCode=" + networkCode + ExceptionUtils.getStackTrace(e));
    }

    GamCredential credential = gamCredentialRepository.findByUserEmailAndNetworkCode(userEmail,
        networkCode).orElse(new GamCredential());
    credential.setUserEmail(userEmail);
    credential.setNetworkCode(networkCode);
    credential.setAccessToken(response.getAccessToken());
    if (response.getRefreshToken() != null) {
      credential.setRefreshToken(response.getRefreshToken());
    }
    gamCredentialRepository.save(credential);
    refreshCache(networkCode);
    log.info("GAM credentials saved for user={} with networkCode={}", userEmail, networkCode);
  }

  public String getDisplayName(String userEmail) {
    return gamCredentialRepository.findByUserEmail(userEmail).map(GamCredential::getNetworkCode)
        .flatMap(wrapperRepository::findByNetworkCode).map(Wrapper::getDisplayName).orElse(null);
  }

  public void disconnect(String networkCode) {
    // Delete every credential row for this network code — re-auth with a different
    // email can leave duplicate/stale rows behind
    List<GamCredential> credentials = gamCredentialRepository.findAllByNetworkCode(networkCode);
    if (credentials.isEmpty()) {
      return;
    }

    for (GamCredential credential : credentials) {
      if (credential.getAccessToken() != null && !credential.getAccessToken().isEmpty()) {
        try {
          revokeToken(credential.getAccessToken());
          log.info("Successfully revoked Google OAuth token for network code: {}", networkCode);
        } catch (Exception e) {
          log.error(
              "Failed to revoke token for networkCode={}, continuing with disconnect, exception={}",
              networkCode, ExceptionUtils.getStackTrace(e));
        }
      }
      gamCredentialRepository.delete(credential);
    }
    refreshCache(networkCode);
    log.info("Deleted {} GAM credential(s) from database for network code: {}", credentials.size(),
        networkCode);
  }

  private void validateNetworkAccess(String accessToken, String networkCode) throws IOException {
    HttpRequestFactory requestFactory = new NetHttpTransport().createRequestFactory();
    HttpRequest request = requestFactory.buildGetRequest(new GenericUrl(NETWORK_URL));
    request.getHeaders().setAuthorization("Bearer " + accessToken);
    request.getHeaders().setContentType("application/json");

    try {
      HttpResponse response = request.execute();
      log.info("Network validation API response status={} for networkCode={}",
          response.getStatusCode(), networkCode);
      if (response.getStatusCode() == 200) {
        String responseBody = response.parseAsString();
        log.info("Networks API response={}", responseBody);
        if (responseBody.contains(networkCode)) {
          log.info("Successfully validated access to networkCode={}", networkCode);
        } else {
          log.error("networkCode={} not found in user's accessible networks", networkCode);
          throw new IOException("Access denied to network code=" + networkCode);
        }
      } else if (response.getStatusCode() == 403) {
        log.error("Access denied to Google Ad Manager API");
        throw new IOException("Access denied to Google Ad Manager API");
      } else {
        log.error("Failed to validate network access");
        throw new IOException("Failed to validate network access.");
      }
    } catch (IOException e) {
      log.error("Error validating network access for networkCode={}, exception={}", networkCode,
          ExceptionUtils.getStackTrace(e));
      throw e;
    }
  }

  private void revokeToken(String token) throws IOException {
    String revokeUrl = REVOKE + token;

    HttpRequestFactory requestFactory = new NetHttpTransport().createRequestFactory();
    HttpRequest request = requestFactory.buildGetRequest(new GenericUrl(revokeUrl));
    HttpResponse response = request.execute();

    if (response.getStatusCode() != 200) {
      throw new IOException(
          "Failed to revoke token, received response status code=" + response.getStatusCode());
    }
  }

  public List<GamCredentialWrapperDto> getGamCredentialsWithWrappers() {
    List<Wrapper> allWrappers = wrapperRepository.findAll();

    return allWrappers.stream().filter(wrapper -> wrapper.getNetworkCode() != null)
        .collect(Collectors.groupingBy(Wrapper::getNetworkCode)).entrySet().stream().map(entry -> {
          String networkCode = entry.getKey();
          List<Wrapper> wrappers = entry.getValue();
          // Find matching GAM credential by network_code (LEFT JOIN); duplicates can
          // exist from re-auth with a different email — use the latest row
          Optional<GamCredential> gamCredential = gamCredentialRepository.findAllByNetworkCode(
              networkCode).stream().max(Comparator.comparing(GamCredential::getId));
          // Convert wrappers to basic DTOs
          List<WrapperBasicDto> wrapperBasicDtos = wrappers.stream().map(
              wrapper -> WrapperBasicDto.builder().displayName(wrapper.getDisplayName())
                  .wrapperId(wrapper.getWrapperId()).build()).collect(Collectors.toList());
          GamConnectionStatus status = gamCredential.map(this::resolveConnectionStatus)
              .orElse(GamConnectionStatus.NOT_CONNECTED);
          return GamCredentialWrapperDto.builder().networkCode(networkCode)
              .createdAt(gamCredential.map(GamCredential::getCreatedAt).orElse(null))
              .isConnected(status == GamConnectionStatus.CONNECTED).status(status)
              .wrappers(wrapperBasicDtos).build();
        }).collect(Collectors.toList());
  }

  private GamConnectionStatus resolveConnectionStatus(GamCredential credential) {
    if (credential.getAccessToken() == null || credential.getAccessToken().isEmpty()) {
      return GamConnectionStatus.NOT_CONNECTED;
    }
    if (credential.getRefreshToken() == null || credential.getRefreshToken().isEmpty()) {
      return GamConnectionStatus.NEEDS_REAUTH;
    }
    try {
      new GoogleRefreshTokenRequest(new NetHttpTransport(), GsonFactory.getDefaultInstance(),
          credential.getRefreshToken(), secretService.getGamClientId(),
          secretService.getGamClientSecret()).execute();
      return GamConnectionStatus.CONNECTED;
    } catch (TokenResponseException e) {
      log.warn("Refresh token rejected by Google for networkCode={}, error={}",
          credential.getNetworkCode(),
          e.getDetails() != null ? e.getDetails().getError() : e.getMessage());
      return GamConnectionStatus.NEEDS_REAUTH;
    } catch (IOException e) {
      // Transient/network failure — don't report a scary re-auth state we aren't sure about
      log.error("Could not validate refresh token for networkCode={}, exception={}",
          credential.getNetworkCode(), ExceptionUtils.getStackTrace(e));
      return GamConnectionStatus.CONNECTED;
    }
  }

  public List<GamCredential> findAllGamCredentials() {
    Optional<List<GamCredential>> cacheValue = redisService.get(CachePrefix.GAM_CREDENTIAL_ALL);
    if(cacheValue.isPresent()) {
      return cacheValue.get();
    }

    List<GamCredential> result = gamCredentialRepository.findAllGamCredentials();
    redisService.set(CachePrefix.GAM_CREDENTIAL_ALL, result);
    return result;
  }

  public Optional<GamCredential> findByNetworkCode(String networkCode) {
    Optional<GamCredential> cacheValue = redisService.get(CachePrefix.GAM_CREDENTIAL_ALL);
    if(cacheValue.isPresent()) {
      return cacheValue;
    }
    GamCredential result = gamCredentialRepository.findByNetworkCode(networkCode).orElse(null);
    redisService.set(CachePrefix.GAM_CREDENTIAL_ALL, result);
    return Optional.ofNullable(result);
  }

  private void refreshCache(String networkCode) {
    redisService.delete(CachePrefix.GAM_CREDENTIAL_ALL);
    redisService.delete(CachePrefix.GAM_CREDENTIAL_NETWORK_CODE(networkCode));
    redisService.set(CachePrefix.GAM_CREDENTIAL_ALL,
        gamCredentialRepository.findAllGamCredentials());
    redisService.set(CachePrefix.GAM_CREDENTIAL_NETWORK_CODE(networkCode),
        gamCredentialRepository.findByNetworkCode(networkCode));
  }
}
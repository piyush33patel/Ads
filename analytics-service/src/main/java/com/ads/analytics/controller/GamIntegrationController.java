package com.ads.analytics.controller;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.dto.GamCredentialWrapperDto;
import com.ads.analytics.service.GamIntegrationService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gam")
@RequiredArgsConstructor
@Slf4j
public class GamIntegrationController {

  private final GamIntegrationService gamIntegrationService;

  @GetMapping("/auth-url")
  public ResponseEntity<Map<String, String>> getAuthUrl() {
    String url = gamIntegrationService.getAuthorizationUrl();
    return ResponseEntity.ok(Map.of("url", url));
  }

  @PostMapping("/callback")
  public ResponseEntity<Void> handleCallback(@RequestBody Map<String, String> payload,
      HttpServletRequest request) {
    String code = payload.get("code");
    String networkCode = payload.get("networkCode");
    String userEmail = (String) request.getAttribute("user_email");

    if (userEmail == null) {
      log.error("User email not found in request attributes");
      return ResponseEntity.status(401).build();
    }
    if (networkCode == null || networkCode.trim().isEmpty()) {
      log.error("Network code not provided");
      return ResponseEntity.badRequest().build();
    }

    try {
      gamIntegrationService.processCallback(code, userEmail, networkCode);
      return ResponseEntity.ok().build();
    } catch (RuntimeException e) {
      if (e.getMessage().contains("don't have access to networkCode")) {
        log.error("Access denied for networkCode={} with exception={}", networkCode,
            ExceptionUtils.getStackTrace(e));
        return ResponseEntity.status(403).body(null);
      }
      log.error("Error processing GAM callback", e);
      return ResponseEntity.internalServerError().build();
    } catch (Exception e) {
      log.error("Error processing GAM callback", e);
      return ResponseEntity.internalServerError().build();
    }
  }

  @Authenticate
  @PostMapping("/disconnect")
  public ResponseEntity<Void> disconnect(@RequestBody Map<String, String> payload) {
    String networkCode = payload.get("networkCode");
    if (networkCode == null || networkCode.trim().isEmpty()) {
      log.error("Network code not provided for disconnect");
      return ResponseEntity.badRequest().build();
    }
    gamIntegrationService.disconnect(networkCode);
    return ResponseEntity.ok().build();
  }

  @Authenticate
  @GetMapping("/credentials-with-wrappers")
  public ResponseEntity<List<GamCredentialWrapperDto>> getCredentialsWithWrappers() {
    List<GamCredentialWrapperDto> result = gamIntegrationService.getGamCredentialsWithWrappers();
    return ResponseEntity.ok(result);
  }
}
package com.ads.analytics.controller;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.dto.SheetsExportRequestDto;
import com.ads.analytics.dto.SheetsExportValuesRequestDto;
import com.ads.analytics.dto.SheetsStatusDto;
import com.ads.analytics.service.SheetsAuthService;
import com.ads.analytics.service.SheetsExportService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sheets")
@RequiredArgsConstructor
@Slf4j
public class SheetsController {

  private final SheetsAuthService sheetsAuthService;
  private final SheetsExportService sheetsExportService;

  @Authenticate
  @GetMapping("/auth-url")
  public ResponseEntity<Map<String, String>> getAuthUrl(@RequestParam String state) {
    return ResponseEntity.ok(Map.of("url", sheetsAuthService.getAuthorizationUrl(state)));
  }

  @Authenticate
  @PostMapping("/callback")
  public ResponseEntity<Void> handleCallback(@RequestBody Map<String, String> payload,
      HttpServletRequest request) {
    String requestEmail = requireEmail(request);
    String code = payload.get("code");
    if (code == null || code.trim().isEmpty()) {
      return ResponseEntity.badRequest().build();
    }
    try {
      sheetsAuthService.processCallback(code, requestEmail);
      return ResponseEntity.ok().build();
    } catch (IOException e) {
      log.error("Error processing sheets callback for requestEmail={} exception={}", requestEmail,
          ExceptionUtils.getStackTrace(e));
      return ResponseEntity.internalServerError().build();
    }
  }

  @Authenticate
  @GetMapping("/status")
  public ResponseEntity<SheetsStatusDto> getStatus(HttpServletRequest request) {
    return ResponseEntity.ok(sheetsAuthService.getStatus(requireEmail(request)));
  }

  @Authenticate
  @PostMapping("/disconnect")
  public ResponseEntity<Void> disconnect(HttpServletRequest request) {
    sheetsAuthService.disconnect(requireEmail(request));
    return ResponseEntity.ok().build();
  }

  @Authenticate
  @PostMapping("/export")
  public ResponseEntity<Map<String, String>> exportReport(
      @RequestBody SheetsExportRequestDto payload, HttpServletRequest request) {
    String url = sheetsExportService.exportReport(requireEmail(request),
        payload.getCorrelationId(), payload.getColumns());
    return ResponseEntity.ok(Map.of("url", url));
  }

  @Authenticate
  @PostMapping("/export-values")
  public ResponseEntity<Map<String, String>> exportValues(
      @RequestBody SheetsExportValuesRequestDto payload, HttpServletRequest request) {
    String url = sheetsExportService.exportValues(requireEmail(request), payload);
    return ResponseEntity.ok(Map.of("url", url));
  }

  private String requireEmail(HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    if (requestEmail == null || requestEmail.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User email not found");
    }
    return requestEmail;
  }
}

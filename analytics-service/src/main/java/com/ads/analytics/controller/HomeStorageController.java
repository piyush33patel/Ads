package com.ads.analytics.controller;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.service.HomeStorageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class HomeStorageController {

  private final HomeStorageService homeStorageService;

  public HomeStorageController(HomeStorageService homeStorageService) {
    this.homeStorageService = homeStorageService;
  }

  @Authenticate
  @GetMapping("/api/home-storage/{pathEmail}/{dateRange}/{chartType}")
  public ResponseEntity<AnalyticsResponseDto> getHomeStorage(@PathVariable String pathEmail,
      @PathVariable String dateRange, @PathVariable String chartType, HttpServletRequest request) {
    String requestEmail = (String) request.getAttribute("user_email");
    Boolean isAdmin = (Boolean) request.getAttribute("is_admin");
    log.info("requestEmail={}, isAdmin={}, dateRange={}, chartType={}", requestEmail, isAdmin,
        dateRange, chartType);
    return ResponseEntity.ok(
        homeStorageService.getResults(requestEmail, isAdmin, pathEmail, dateRange, chartType));
  }

} 
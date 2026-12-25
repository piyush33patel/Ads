package com.ads.analytics.controller;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.dto.AnalyticsResponseDto;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.service.PaymentsService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/api/payments/{pathEmail}/")
public class PaymentsController {

  private final PaymentsService paymentsService;

  public PaymentsController(PaymentsService paymentsService) {
    this.paymentsService = paymentsService;
  }

  @Authenticate
  @GetMapping
  public ResponseEntity<AnalyticsResponseDto> getPayments(@PathVariable String pathEmail,
      @RequestParam String dateFrom, @RequestParam String dateTo, HttpServletRequest request) {
    log.info("Payments request for {} from {} to {}", pathEmail, dateFrom, dateTo);
    String requestEmail = (String) request.getAttribute("user_email");
    Boolean isAdmin = (Boolean) request.getAttribute("is_admin");
    // for a particular domain (wrap id)
    // 1. remove numbers from the prebid bidders which are publisher owned
    // 2. remove adx, aps, open_bidding if they are publisher owned
    QueryParams queryParams = QueryParams.builder()
        .dateFrom(dateFrom)
        .dateTo(dateTo)
        .reports("prebid,adx,aps,open_bidding")
        .dimensions(List.of("month", "domain", "bidderCode"))
        .metrics(List.of("netRevenue"))
        .filters("[]")
        .build();
    return ResponseEntity.ok(
        paymentsService.getResults(requestEmail, isAdmin, pathEmail, queryParams));
  }
}
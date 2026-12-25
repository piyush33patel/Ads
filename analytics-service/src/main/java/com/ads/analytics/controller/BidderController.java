package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.dto.BiddersListResponse;
import com.ads.analytics.service.revenueshare.BidderS3Service;
import com.ads.analytics.service.revenueshare.RevenueShareService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bidders-list")
public class BidderController {

  private final BidderS3Service revenueShareBidderS3Service;
  private final RevenueShareService revenueShareService;

  public BidderController(RevenueShareService revenueShareService,
      BidderS3Service revenueShareBidderS3Service) {
    this.revenueShareService = revenueShareService;
    this.revenueShareBidderS3Service = revenueShareBidderS3Service;
  }

  @AdminOnly
  @GetMapping
  public ResponseEntity<BiddersListResponse> getBidders() {
    return ResponseEntity.ok(revenueShareBidderS3Service.getBiddersSnapshot());
  }

  @AdminOnly
  @GetMapping("/version")
  public ResponseEntity<BiddersListResponse> getBiddersByVersion(@RequestParam String versionId) {
    if (versionId == null || versionId.isBlank()) {
      return ResponseEntity.badRequest().build();
    }
    return revenueShareBidderS3Service.getBiddersAtVersion(versionId.trim()).map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @AdminOnly
  @PutMapping
  public ResponseEntity<Void> updateBidders(@RequestBody List<String> bidders) {
    if (bidders == null || bidders.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }
    revenueShareBidderS3Service.updateBidders(bidders);
    revenueShareService.synchronizeEffectiveRevenueSharesToS3();
    return ResponseEntity.noContent().build();
  }
}
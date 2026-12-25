package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.dto.BidderOwnershipFileResponse;
import com.ads.analytics.service.BidderOwnershipFileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bidder-ownership-file")
public class BidderOwnershipFileController {

  private final BidderOwnershipFileService bidderOwnershipFileService;

  public BidderOwnershipFileController(BidderOwnershipFileService bidderOwnershipFileService) {
    this.bidderOwnershipFileService = bidderOwnershipFileService;
  }

  @AdminOnly
  @GetMapping
  public ResponseEntity<BidderOwnershipFileResponse> getBidderOwnershipFile() {
    return ResponseEntity.ok(bidderOwnershipFileService.getSnapshot());
  }

  @AdminOnly
  @GetMapping("/version")
  public ResponseEntity<BidderOwnershipFileResponse> getBidderOwnershipFileByVersion(
      @RequestParam String versionId) {
    if (versionId == null || versionId.isBlank()) {
      return ResponseEntity.badRequest().build();
    }
    return bidderOwnershipFileService.getAtVersion(versionId.trim()).map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}

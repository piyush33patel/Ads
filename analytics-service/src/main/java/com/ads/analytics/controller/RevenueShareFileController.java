package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.dto.RevenueShareFileResponse;
import com.ads.analytics.service.revenueshare.RevenueShareFileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/revenue-share-file")
public class RevenueShareFileController {

  private final RevenueShareFileService revenueShareFileService;

  public RevenueShareFileController(RevenueShareFileService revenueShareFileService) {
    this.revenueShareFileService = revenueShareFileService;
  }

  @AdminOnly
  @GetMapping
  public ResponseEntity<RevenueShareFileResponse> getRevenueShareFile() {
    return ResponseEntity.ok(revenueShareFileService.getSnapshot());
  }

  @AdminOnly
  @GetMapping("/version")
  public ResponseEntity<RevenueShareFileResponse> getRevenueShareFileByVersion(
      @RequestParam String versionId) {
    if (versionId == null || versionId.isBlank()) {
      return ResponseEntity.badRequest().build();
    }
    return revenueShareFileService.getAtVersion(versionId.trim()).map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}
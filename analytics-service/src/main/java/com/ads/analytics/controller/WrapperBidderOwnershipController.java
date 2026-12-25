package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.dto.WrapperBidderOwnershipResponse;
import com.ads.analytics.entity.WrapperBidderOwnership;
import com.ads.analytics.service.WrapperBidderOwnershipService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wrapper-bidder-ownerships")
public class WrapperBidderOwnershipController {

  private final WrapperBidderOwnershipService ownershipService;

  public WrapperBidderOwnershipController(WrapperBidderOwnershipService ownershipService) {
    this.ownershipService = ownershipService;
  }

  @AdminOnly
  @GetMapping("/display-name/{displayName}")
  public ResponseEntity<List<WrapperBidderOwnershipResponse>> getByDisplayName(
      @PathVariable String displayName) {
    return ResponseEntity.ok(ownershipService.getByDomainDisplayName(displayName));
  }

  @AdminOnly
  @PutMapping("/display-name/{displayName}")
  public ResponseEntity<List<WrapperBidderOwnership>> replaceOwnerships(
      @PathVariable String displayName,
      @RequestBody List<WrapperBidderOwnership> ownerships) {
    List<WrapperBidderOwnership> updated =
        ownershipService.replaceOwnershipsForDomainDisplayName(displayName, ownerships);
    return ResponseEntity.ok(updated);
  }
}
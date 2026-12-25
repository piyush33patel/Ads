package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.dto.WrapIdRevenueShareDto;
import com.ads.analytics.dto.WrapIdRevenueShareRequestDto;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.BidderWrapIdRevenueShare;
import com.ads.analytics.entity.WrapIdRevenueShare;
import com.ads.analytics.service.EmailWrapperService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.revenueshare.BidderWrapIdRevenueShareService;
import com.ads.analytics.service.revenueshare.RevenueShareService;
import com.ads.analytics.service.revenueshare.WrapIdRevenueShareService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/revenue-share")
public class RevenueShareController {

  private final WrapIdRevenueShareService wrapIdRevenueShareService;
  private final BidderWrapIdRevenueShareService bidderWrapIdRevenueShareService;
  private final EmailWrapperService emailWrapperService;
  private final RevenueShareService revenueShareService;
  private final WrapperService wrapperService;

  public RevenueShareController(WrapIdRevenueShareService wrapIdRevenueShareService,
      BidderWrapIdRevenueShareService bidderWrapIdRevenueShareService,
      EmailWrapperService emailWrapperService,
      RevenueShareService revenueShareService, WrapperService wrapperService) {
    this.wrapIdRevenueShareService = wrapIdRevenueShareService;
    this.bidderWrapIdRevenueShareService = bidderWrapIdRevenueShareService;
    this.emailWrapperService = emailWrapperService;
    this.revenueShareService = revenueShareService;
    this.wrapperService = wrapperService;
  }

  @AdminOnly
  @GetMapping("/email/{email}")
  public ResponseEntity<List<WrapIdRevenueShareDto>> getWrapIdRevenueShareByEmail(
      @PathVariable String email) {
    List<String> wrapIds = emailWrapperService.getWrapperIdsByEmail(email);
    List<WrapIdRevenueShare> revenueShares = wrapIdRevenueShareService.getRevenueShares(wrapIds);

    List<WrapIdRevenueShareDto> result = revenueShares.stream()
        .map(share -> {
          String displayName = wrapperService.getAllWrappers().stream()
              .filter(wrapper -> wrapper.getWrapperId().equals(share.getWrapId()))
              .map(WrapperDto::getDisplayName)
              .findFirst()
              .orElse(share.getWrapId());
          return WrapIdRevenueShareDto.builder()
              .wrapId(share.getWrapId())
              .domain(displayName)
              .revenueShare(share.getRevenueShare())
              .saasFee(share.getSaasFee())
              .build();
        })
        .toList();
    return ResponseEntity.ok(result);
  }

  @AdminOnly
  @GetMapping("/domain/{domain}")
  public ResponseEntity<WrapIdRevenueShareDto> getWrapIdRevenueShareByDomain(
      @PathVariable String domain) {
    String wrapId = wrapperService.getWrapperIdByDomainDisplayName(domain);
    if (wrapId == null) {
      return ResponseEntity.notFound().build();
    }
    List<WrapIdRevenueShare> revenueShare = wrapIdRevenueShareService.getRevenueShares(
        List.of(wrapId));
    if (revenueShare != null && !revenueShare.isEmpty()) {
      WrapIdRevenueShare share = revenueShare.getFirst();
      WrapIdRevenueShareDto dto = WrapIdRevenueShareDto.builder()
          .wrapId(share.getWrapId())
          .domain(domain)
          .revenueShare(share.getRevenueShare())
          .saasFee(share.getSaasFee())
          .build();
      return ResponseEntity.ok(dto);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @AdminOnly
  @GetMapping("/domain/{domain}/bidders")
  public ResponseEntity<List<BidderWrapIdRevenueShare>> getBiddersRevenueShareByDomain(
      @PathVariable String domain) {
    String wrapId = wrapperService.getWrapperIdByDomainDisplayName(domain);
    if (wrapId == null) {
      return ResponseEntity.notFound().build();
    }
    List<BidderWrapIdRevenueShare> revenueShares = bidderWrapIdRevenueShareService.getRevenueShares(
        List.of(wrapId));
    if (revenueShares != null) {
      return ResponseEntity.ok(revenueShares);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @AdminOnly
  @PostMapping("/domain")
  public ResponseEntity<List<WrapIdRevenueShare>> saveOrUpdateWrapIdRevenueShare(
      @RequestBody List<WrapIdRevenueShareRequestDto> revenueShares) {
    if (revenueShares == null || revenueShares.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }

    List<WrapIdRevenueShare> sharesToPersist = new ArrayList<>();
    for (WrapIdRevenueShareRequestDto dto : revenueShares) {
      String wrapId = resolveWrapId(dto);
      if (wrapId == null) {
        return ResponseEntity.badRequest().build();
      }
      if (dto.getRevenueShare() == null) {
        return ResponseEntity.badRequest().build();
      }
      // Validate saasFee if provided
      if (dto.getSaasFee() != null && dto.getSaasFee() < 0) {
        return ResponseEntity.badRequest().build();
      }
      WrapIdRevenueShare share = new WrapIdRevenueShare();
      share.setWrapId(wrapId);
      share.setRevenueShare(dto.getRevenueShare());
      if (dto.getSaasFee() != null) {
        share.setSaasFee(dto.getSaasFee());
      }
      sharesToPersist.add(share);
    }

    List<WrapIdRevenueShare> savedRevenueShare = revenueShareService.saveOrUpdateWrapIdRevenueSharesAndSync(
        sharesToPersist);
    return ResponseEntity.ok(savedRevenueShare);
  }

  @AdminOnly
  @PostMapping("/domain/{domain}/bidders")
  public ResponseEntity<List<BidderWrapIdRevenueShare>> saveOrUpdateBidderRevenueShare(
      @PathVariable String domain,
      @RequestBody List<BidderWrapIdRevenueShare> bidderRevenueShares) {
    String wrapId = wrapperService.getWrapperIdByDomainDisplayName(domain);
    if (wrapId == null) {
      return ResponseEntity.notFound().build();
    }
    List<BidderWrapIdRevenueShare> savedRevenueShare = revenueShareService.saveOrUpdateBidderWrapIdRevenueSharesAndSync(
        wrapId,
        bidderRevenueShares);
    return ResponseEntity.ok(savedRevenueShare);
  }

  @AdminOnly
  @DeleteMapping("/domain/{domain}/bidders")
  public ResponseEntity<Void> deleteBiddersRevenueShareForDomain(@PathVariable String domain,
      @RequestBody List<BidderWrapIdRevenueShare> bidderRevenueShares) {
    String wrapId = wrapperService.getWrapperIdByDomainDisplayName(domain);
    if (wrapId == null) {
      return ResponseEntity.notFound().build();
    }
    revenueShareService.deleteBidderWrapIdRevenueSharesAndSync(wrapId, bidderRevenueShares);
    return ResponseEntity.noContent().build();
  }

  @AdminOnly
  @GetMapping("/resolution/domain/{domain}")
  public ResponseEntity<Map<String, Float>> getEffectiveRevenueShareByDomain(
      @PathVariable String domain) {
    String wrapId = wrapperService.getWrapperIdByDomainDisplayName(domain);
    if (wrapId == null) {
      return ResponseEntity.notFound().build();
    }
    Map<String, Map<String, Float>> revenueShare = revenueShareService.getEffectiveRevenueShare(
        List.of(wrapId));
    if (Objects.nonNull(revenueShare) && !revenueShare.isEmpty()) {
      return ResponseEntity.ok(revenueShare.get(wrapId));
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @AdminOnly
  @PostMapping("/resolution/domains")
  public ResponseEntity<Map<String, Map<String, Float>>> getEffectiveRevenueShareByDomains(
      @RequestBody List<String> domains) {
    List<String> wrapIds = wrapperService.getWrapperIdsByDomainDisplayName(domains);
    Map<String, Map<String, Float>> revenueShare = revenueShareService.getEffectiveRevenueShare(
        wrapIds);
    if (Objects.nonNull(revenueShare) && !revenueShare.isEmpty()) {
      return ResponseEntity.ok(revenueShare);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  private String resolveWrapId(WrapIdRevenueShareRequestDto dto) {
    if (dto == null) {
      return null;
    }
    if (dto.getWrapId() != null && !dto.getWrapId().isBlank()) {
      return dto.getWrapId();
    }
    if (dto.getDomain() != null && !dto.getDomain().isBlank()) {
      return wrapperService.getWrapperIdByDomainDisplayName(dto.getDomain());
    }
    return null;
  }

}
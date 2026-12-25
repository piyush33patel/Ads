package com.ads.analytics.service.revenueshare;

import com.ads.analytics.dto.PrebidRevenueShareDto;
import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.BidderWrapIdRevenueShare;
import com.ads.analytics.entity.WrapIdRevenueShare;
import com.ads.analytics.service.AccountManagerService;
import com.ads.analytics.service.WrapperService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class RevenueShareService {

  public static final Float DEFAULT_REVENUE_SHARE = 0.0f;
  private final WrapIdRevenueShareService wrapIdRevenueShareService;
  private final BidderWrapIdRevenueShareService bidderWrapIdRevenueShareService;
  private final PrebidRevenueShareService prebidRevenueShareService;
  private final WrapperService wrapperService;
  private final BidderS3Service bidderS3Service;
  private final AccountManagerService accountManagerService;


  public RevenueShareService(WrapIdRevenueShareService wrapIdRevenueShareService,
      BidderWrapIdRevenueShareService bidderWrapIdRevenueShareService,
      PrebidRevenueShareService prebidRevenueShareService, WrapperService wrapperService,
      BidderS3Service bidderS3Service, AccountManagerService accountManagerService) {
    this.wrapIdRevenueShareService = wrapIdRevenueShareService;
    this.bidderWrapIdRevenueShareService = bidderWrapIdRevenueShareService;
    this.prebidRevenueShareService = prebidRevenueShareService;
    this.wrapperService = wrapperService;
    this.bidderS3Service = bidderS3Service;
    this.accountManagerService = accountManagerService;
  }

  @Transactional(rollbackFor = Exception.class)
  public List<WrapIdRevenueShare> saveOrUpdateWrapIdRevenueSharesAndSync(
      List<WrapIdRevenueShare> revenueShares) {
    List<WrapIdRevenueShare> savedRevenueShare = wrapIdRevenueShareService.saveOrUpdate(
        revenueShares);
    synchronizeEffectiveRevenueSharesToS3();
    return savedRevenueShare;
  }

  @Transactional(rollbackFor = Exception.class)
  public List<BidderWrapIdRevenueShare> saveOrUpdateBidderWrapIdRevenueSharesAndSync(String wrapId,
      List<BidderWrapIdRevenueShare> bidderRevenueShares) {
    List<BidderWrapIdRevenueShare> savedRevenueShare = bidderWrapIdRevenueShareService.saveOrUpdateAll(
        wrapId,
        bidderRevenueShares);
    synchronizeEffectiveRevenueSharesToS3();
    return savedRevenueShare;
  }

  @Transactional(rollbackFor = Exception.class)
  public void deleteBidderWrapIdRevenueSharesAndSync(String wrapId,
      List<BidderWrapIdRevenueShare> bidderRevenueShares) {
    bidderWrapIdRevenueShareService.deleteAll(wrapId, bidderRevenueShares);
    synchronizeEffectiveRevenueSharesToS3();
  }

  public void synchronizeEffectiveRevenueSharesToS3() {
    log.debug("Synchronizing S3 for all known wrapIds.");

    // Use all wrapperIds as the source of truth
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    List<String> allWrapIds = wrappers.stream().map(WrapperDto::getWrapperId).toList();
    Map<String, WrapperDto> wrapperMap = wrappers.stream()
        .collect(Collectors.toMap(WrapperDto::getWrapperId, Function.identity()));

    // wrapperId -> account manager display string (collapsed, matches the account-manager dimension).
    Map<String, String> wrapIdToManager = accountManagerService.getWrapperIdToManagerNameMap();

    Map<String, Map<String, Float>> effectiveShares = getEffectiveRevenueShare(allWrapIds);
    List<PrebidRevenueShareDto> sharesToUpsert = new ArrayList<>();

    for (Map.Entry<String, Map<String, Float>> it : effectiveShares.entrySet()) {
      String wrapId = it.getKey();
      WrapperDto wrapper = wrapperMap.get(wrapId);
      String domainDisplayName = wrapper.getDisplayName();
      String client = wrapper.getClient();
      String accountManager = wrapIdToManager.get(wrapId);
      for (Map.Entry<String, Float> it2 : effectiveShares.get(wrapId).entrySet()) {
        String bidderCode = it2.getKey();
        float revShare = it2.getValue();
        for (UrlConfig urls : wrapper.getUrls()) {
          sharesToUpsert.add(PrebidRevenueShareDto.builder().wrapId(wrapId).domain(urls.getHost())
              .revenueShare(revShare).bidderCode(bidderCode)
              .domainDisplayName(domainDisplayName).client(client).accountManager(accountManager)
              .build());
        }
      }
    }

    prebidRevenueShareService.bulkUpsertRevenueShares(sharesToUpsert);
    log.info("Successfully synchronized effective revenue shares to S3 for all wrapIds.");
  }

  public Map<String, Map<String, Float>> getEffectiveRevenueShare(List<String> wrapIds) {
    log.debug("Entering getEffectiveRevenueShare with wrapIds={}", wrapIds);
    Map<String, Map<String, Float>> effectiveRevShares = new HashMap<>();
    List<WrapIdRevenueShare> wrapIdShares = wrapIdRevenueShareService.getRevenueShares(wrapIds);
    log.debug("Fetched wrapId revenue share for wrapIds={} and wrapIdShares={}", wrapIds,
        wrapIdShares);
    List<BidderWrapIdRevenueShare> bidderShares = bidderWrapIdRevenueShareService.getRevenueShares(
        wrapIds);
    log.debug("Fetched bidder revenue shares for wrapIds={} and bidderShares={}", wrapIds,
        bidderShares);

    List<String> bidders = bidderS3Service.getBidders();
    for (WrapIdRevenueShare wrapIdShare : wrapIdShares) {
      String wrapId = wrapIdShare.getWrapId();
      effectiveRevShares.put(wrapId, new HashMap<>());
      float value = wrapIdShare.getRevenueShare() == null ? DEFAULT_REVENUE_SHARE
          : wrapIdShare.getRevenueShare();
      for (String bidder : bidders) {
        effectiveRevShares.get(wrapId).put(bidder, value);
      }
    }

    for (BidderWrapIdRevenueShare bidderShare : bidderShares) {
      String wrapId = bidderShare.getWrapId();
      String bidderCode = bidderShare.getBidderCode();
      float revShare = bidderShare.getRevenueShare();
      effectiveRevShares.get(wrapId).put(bidderCode, revShare);
    }

    log.info("Computed effective revenue share for wrapIds={} and effectiveRevShares={}", wrapIds,
        effectiveRevShares);
    return effectiveRevShares;
  }

}
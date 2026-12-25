package com.ads.analytics.service.revenueshare;

import com.ads.analytics.entity.BidderWrapIdRevenueShare;
import com.ads.analytics.repository.BidderWrapIdRevenueShareRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class BidderWrapIdRevenueShareService {

  private final BidderWrapIdRevenueShareRepository repository;

  public BidderWrapIdRevenueShareService(BidderWrapIdRevenueShareRepository repository) {
    this.repository = repository;
  }

  @Transactional(rollbackFor = Exception.class)
  public List<BidderWrapIdRevenueShare> saveOrUpdateAll(String wrapId,
      List<BidderWrapIdRevenueShare> shares) {
    log.debug("Entering saveOrUpdateAll with wrapId={} and shares={}", wrapId, shares);
    if (shares == null || shares.isEmpty()) {
      log.warn("No shares provided to saveOrUpdateAll.");
      return Collections.emptyList();
    }

    // extract all bidderCodes for the given wrapId
    List<String> bidders = shares.stream()
        .map(BidderWrapIdRevenueShare::getBidderCode)
        .toList();
    log.debug("Extracted bidder codes={}", bidders);

    // fetch existing records for this wrapId and its bidders
    List<BidderWrapIdRevenueShare> existingRecords =
        repository.findByWrapIdAndBidderCodeIn(wrapId, bidders);
    log.debug("Fetched existing records={}", existingRecords);

    // map existing by bidderCode (since wrapId is fixed)
    Map<String, BidderWrapIdRevenueShare> existingMap = existingRecords.stream()
        .collect(Collectors.toMap(BidderWrapIdRevenueShare::getBidderCode, rec -> rec));

    List<BidderWrapIdRevenueShare> toSave = new ArrayList<>();

    for (BidderWrapIdRevenueShare share : shares) {
      share.setWrapId(wrapId); // ensure wrapId is always consistent
      if (existingMap.containsKey(share.getBidderCode())) {
        // update existing
        BidderWrapIdRevenueShare existing = existingMap.get(share.getBidderCode());
        existing.setRevenueShare(share.getRevenueShare());
        toSave.add(existing);
      } else {
        // insert new
        toSave.add(share);
      }
    }
    log.debug("Records to save or update={}", toSave);

    List<BidderWrapIdRevenueShare> savedRecords = repository.saveAll(toSave);
    log.info("Saved or updated records={}", savedRecords);

    return savedRecords;
  }

  public List<BidderWrapIdRevenueShare> getRevenueShares(List<String> wrapIds) {
    log.debug("Entering getRevenueShares with wrapIds={}", wrapIds);
    if (wrapIds == null || wrapIds.isEmpty()) {
      log.warn("No wrapIds provided to getRevenueShares.");
      return Collections.emptyList();
    }
    List<BidderWrapIdRevenueShare> revenueShares = repository.findByWrapIdIn(wrapIds);
    log.info("Fetched revenue shares={}", revenueShares);
    return revenueShares;
  }

  @Transactional(rollbackFor = Exception.class)
  public void deleteAll(String wrapId, List<BidderWrapIdRevenueShare> bidders) {
    log.debug("Entering deleteAll with wrapId={} and bidders={}", wrapId, bidders);
    if (wrapId == null || wrapId.isBlank() || bidders == null || bidders.isEmpty()) {
      log.warn("Invalid wrapId or bidders provided to deleteAll.");
      return;
    }

    List<String> bidderCodes = bidders.stream()
        .map(BidderWrapIdRevenueShare::getBidderCode)
        .toList();
    log.debug("Extracted bidder codes for deletion={}", bidderCodes);

    repository.deleteByWrapIdAndBidderCodeIn(wrapId, bidderCodes);
    log.info("Deleted revenue shares for wrapId={} and bidder codes={}", wrapId, bidderCodes);
  }

}
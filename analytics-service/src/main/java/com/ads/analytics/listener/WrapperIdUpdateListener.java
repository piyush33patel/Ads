package com.ads.analytics.listener;

import com.ads.analytics.event.WrapperIdUpdatedEvent;
import com.ads.analytics.repository.AccountManagerWrapperMappingRepository;
import com.ads.analytics.repository.BidderWrapIdRevenueShareRepository;
import com.ads.analytics.repository.EmailWrapperMappingRepository;
import com.ads.analytics.repository.WrapIdRevenueShareRepository;
import com.ads.analytics.repository.WrapperBidderOwnershipRepository;
import com.ads.analytics.service.WrapperBidderOwnershipService;
import com.ads.analytics.service.revenueshare.RevenueShareService;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class WrapperIdUpdateListener {

  private final AccountManagerWrapperMappingRepository accountManagerWrapperMappingRepository;
  private final BidderWrapIdRevenueShareRepository bidderWrapIdRevenueShareRepository;
  private final EmailWrapperMappingRepository emailWrapperMappingRepository;
  private final WrapIdRevenueShareRepository wrapIdRevenueShareRepository;
  private final WrapperBidderOwnershipRepository wrapperBidderOwnershipRepository;
  private final RevenueShareService revenueShareService;
  private final WrapperBidderOwnershipService wrapperBidderOwnershipService;

  @EventListener
  @Transactional
  public void handleWrapperIdUpdatedEvent(WrapperIdUpdatedEvent event) {
    String oldWrapperId = event.getOldWrapperId();
    String newWrapperId = event.getNewWrapperId();

    if (Objects.isNull(oldWrapperId) || Objects.isNull(newWrapperId) || oldWrapperId.equals(
        newWrapperId)) {
      return;
    }
    log.info("Updating wrapperId from {} to {} in dependent tables", oldWrapperId, newWrapperId);
    accountManagerWrapperMappingRepository.updateWrapperId(oldWrapperId, newWrapperId);
    bidderWrapIdRevenueShareRepository.updateWrapId(oldWrapperId, newWrapperId);
    emailWrapperMappingRepository.updateWrapperId(oldWrapperId, newWrapperId);
    wrapIdRevenueShareRepository.updateWrapId(oldWrapperId, newWrapperId);
    wrapperBidderOwnershipRepository.updateWrapId(oldWrapperId, newWrapperId);

    log.info("Synchronizing effective revenue shares to S3 after wrapperId update");
    revenueShareService.synchronizeEffectiveRevenueSharesToS3();

    log.info("Synchronizing bidder ownership to S3 after wrapperId update");
    wrapperBidderOwnershipService.synchronizeOwnershipToS3();
  }
}
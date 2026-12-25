package com.ads.analytics.listener;

import com.ads.analytics.event.WrapperMetadataChangedEvent;
import com.ads.analytics.service.revenueshare.RevenueShareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Regenerates the S3 revenue-share CSV on {@link WrapperMetadataChangedEvent} so its resolved
 * name columns do not go stale.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RevenueShareCsvSyncListener {

  private final RevenueShareService revenueShareService;

  /**
   * Runs after commit so only committed data is synced; {@code fallbackExecution = true} also covers
   * the non-transactional account-manager paths. The CSV is a derived cache, so an S3 failure is
   * logged, not propagated — it must not fail the edit; the next sync self-heals.
   */
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
  public void handleWrapperMetadataChanged(WrapperMetadataChangedEvent event) {
    try {
      log.info("Wrapper metadata changed; re-syncing revenue_share.csv to S3");
      revenueShareService.synchronizeEffectiveRevenueSharesToS3();
    } catch (Exception e) {
      log.error("Failed to re-sync revenue_share.csv to S3 after wrapper metadata change; "
          + "names may be stale until the next sync", e);
    }
  }
}

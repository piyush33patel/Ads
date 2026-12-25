package com.ads.analytics.event;

import org.springframework.context.ApplicationEvent;

/**
 * Signals that RDS-derived wrapper metadata has changed and the S3 revenue-share CSV
 * (<code>s3://ads-analytics-files/revenue-share-naming-file/revenue_share.csv</code>) must be regenerated so its
 * {@code domain_display_name} / {@code client} / {@code account_manager} columns stay fresh.
 *
 * <p>Published by {@code WrapperService} (wrapper create/update/delete) and
 * {@code AccountManagerService}
 * (mapping add/delete); handled by {@code RevenueShareCsvSyncListener} after commit.
 *
 * <p>Separate from {@link WrapperIdUpdatedEvent}: a wrapperId rename publishes that instead (it
 * re-keys
 * RDS tables and re-syncs the same file), so a rename must not also publish this event.
 */
public class WrapperMetadataChangedEvent extends ApplicationEvent {

  public WrapperMetadataChangedEvent(Object source) {
    super(source);
  }
}

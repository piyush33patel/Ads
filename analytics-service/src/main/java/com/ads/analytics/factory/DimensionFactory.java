package com.ads.analytics.factory;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.ReportType;
import java.util.Set;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public final class DimensionFactory extends FieldFactory {

  public DimensionFactory(ApplicationContext context) {
    super(context);
    super.init(ReportType.PREBID, Set.of(
        com.ads.analytics.model.dimension.prebid.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.prebid.AdUnitCodeDimension.class,
        com.ads.analytics.model.dimension.prebid.AdUnitDimension.class,
        com.ads.analytics.model.dimension.prebid.BidderCodeDimension.class,
        com.ads.analytics.model.dimension.prebid.BrowserDimension.class,
        com.ads.analytics.model.dimension.prebid.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.prebid.ClientDimension.class,
        com.ads.analytics.model.dimension.prebid.CountryDimension.class,
        com.ads.analytics.model.dimension.prebid.DomainDimension.class,
        com.ads.analytics.model.dimension.prebid.DateDimension.class,
        com.ads.analytics.model.dimension.prebid.DemandOwnershipDimension.class,
        com.ads.analytics.model.dimension.prebid.DeviceDimension.class,
        com.ads.analytics.model.dimension.prebid.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.prebid.DivIdDimension.class,
        com.ads.analytics.model.dimension.prebid.EventDimension.class,
        com.ads.analytics.model.dimension.prebid.HourDimension.class,
        com.ads.analytics.model.dimension.prebid.MediaTypeDimension.class,
        com.ads.analytics.model.dimension.prebid.MonthDimension.class,
        com.ads.analytics.model.dimension.prebid.NoDimension.class,
        com.ads.analytics.model.dimension.prebid.OperatingSystemDimension.class,
        com.ads.analytics.model.dimension.prebid.PartitionDateDimension.class,
        com.ads.analytics.model.dimension.prebid.RefreshCountDimension.class,
        com.ads.analytics.model.dimension.prebid.SizeDimension.class

    ));
    super.init(ReportType.ADX, Set.of(
        com.ads.analytics.model.dimension.adx.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.adx.AdUnitDimension.class,
        com.ads.analytics.model.dimension.adx.BidderCodeDimension.class,
        com.ads.analytics.model.dimension.adx.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.adx.ClientDimension.class,
        com.ads.analytics.model.dimension.adx.CountryDimension.class,
        com.ads.analytics.model.dimension.adx.DateDimension.class,
        com.ads.analytics.model.dimension.adx.DemandOwnershipDimension.class,
        com.ads.analytics.model.dimension.adx.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.adx.DomainDimension.class,
        com.ads.analytics.model.dimension.adx.MonthDimension.class,
        com.ads.analytics.model.dimension.adx.NoDimension.class,
        com.ads.analytics.model.dimension.adx.OperatingSystemDimension.class
    ));
    super.init(ReportType.APS, Set.of(
        com.ads.analytics.model.dimension.aps.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.aps.AdUnitDimension.class,
        com.ads.analytics.model.dimension.aps.BidderCodeDimension.class,
        com.ads.analytics.model.dimension.aps.ClientDimension.class,
        com.ads.analytics.model.dimension.aps.CountryDimension.class,
        com.ads.analytics.model.dimension.aps.DateDimension.class,
        com.ads.analytics.model.dimension.aps.DemandOwnershipDimension.class,
        com.ads.analytics.model.dimension.aps.DomainDimension.class,
        com.ads.analytics.model.dimension.aps.MonthDimension.class,
        com.ads.analytics.model.dimension.aps.NoDimension.class
    ));
    super.init(ReportType.OPEN_BIDDING, Set.of(
        com.ads.analytics.model.dimension.openbidding.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.openbidding.AdUnitDimension.class,
        com.ads.analytics.model.dimension.openbidding.BidderCodeDimension.class,
        com.ads.analytics.model.dimension.openbidding.ClientDimension.class,
        com.ads.analytics.model.dimension.openbidding.CountryDimension.class,
        com.ads.analytics.model.dimension.openbidding.DateDimension.class,
        com.ads.analytics.model.dimension.openbidding.DemandOwnershipDimension.class,
        com.ads.analytics.model.dimension.openbidding.DomainDimension.class,
        com.ads.analytics.model.dimension.openbidding.MonthDimension.class,
        com.ads.analytics.model.dimension.openbidding.NoDimension.class
    ));
    super.init(ReportType.PAGE_VIEW, Set.of(
        com.ads.analytics.model.dimension.pageview.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.pageview.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.pageview.ClientDimension.class,
        com.ads.analytics.model.dimension.pageview.CountryDimension.class,
        com.ads.analytics.model.dimension.pageview.DateDimension.class,
        com.ads.analytics.model.dimension.pageview.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.pageview.DomainDimension.class,
        com.ads.analytics.model.dimension.pageview.EventDimension.class,
        com.ads.analytics.model.dimension.pageview.HourDimension.class,
        com.ads.analytics.model.dimension.pageview.MonthDimension.class,
        com.ads.analytics.model.dimension.pageview.NoDimension.class,
        com.ads.analytics.model.dimension.pageview.OperatingSystemDimension.class,
        com.ads.analytics.model.dimension.pageview.PartitionDateDimension.class
    ));
    super.init(ReportType.SESSION, Set.of(
        com.ads.analytics.model.dimension.session.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.session.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.session.ClientDimension.class,
        com.ads.analytics.model.dimension.session.CountryDimension.class,
        com.ads.analytics.model.dimension.session.DateDimension.class,
        com.ads.analytics.model.dimension.session.HourDimension.class,
        com.ads.analytics.model.dimension.session.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.session.DomainDimension.class,
        com.ads.analytics.model.dimension.session.EventDimension.class,
        com.ads.analytics.model.dimension.session.MonthDimension.class,
        com.ads.analytics.model.dimension.session.NoDimension.class,
        com.ads.analytics.model.dimension.session.OperatingSystemDimension.class,
        com.ads.analytics.model.dimension.session.PartitionDateDimension.class
    ));
    super.init(ReportType.REPLICATED_SESSION, Set.of(
        com.ads.analytics.model.dimension.replicatedsession.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.ClientDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.DateDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.DomainDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.MonthDimension.class,
        com.ads.analytics.model.dimension.replicatedsession.OperatingSystemDimension.class,
        // country and noDimension are identical to the raw-log SESSION versions, so reuse them
        com.ads.analytics.model.dimension.session.CountryDimension.class,
        com.ads.analytics.model.dimension.session.NoDimension.class
    ));
    super.init(ReportType.PREBID_INSIGHTS, Set.of(
        com.ads.analytics.model.dimension.prebidinsights.AccountManagerDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.AdUnitDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.BidderCodeDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.ClientDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.CountryDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.DomainDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.DateDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.EventDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.UserIdDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.HourDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.MonthDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.NoDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.OperatingSystemDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.PartitionDateDimension.class,
        com.ads.analytics.model.dimension.prebidinsights.RefreshCountDimension.class
    ));
    super.init(ReportType.TOTAL_IMPRESSIONS, Set.of(
        com.ads.analytics.model.dimension.totalimpressions.DateDimension.class,
        com.ads.analytics.model.dimension.totalimpressions.DomainDimension.class,
        com.ads.analytics.model.dimension.totalimpressions.MonthDimension.class,
        com.ads.analytics.model.dimension.totalimpressions.NoDimension.class
    ));
    super.init(ReportType.HOME_STORAGE, Set.of(
        com.ads.analytics.model.dimension.homestorage.AdUnitDimension.class,
        com.ads.analytics.model.dimension.homestorage.BidderCodeDimension.class,
        com.ads.analytics.model.dimension.homestorage.BrowserCategoryDimension.class,
        com.ads.analytics.model.dimension.homestorage.CountryDimension.class,
        com.ads.analytics.model.dimension.homestorage.DomainDimension.class,
        com.ads.analytics.model.dimension.homestorage.DateDimension.class,
        com.ads.analytics.model.dimension.homestorage.DeviceCategoryDimension.class,
        com.ads.analytics.model.dimension.homestorage.HomeStorageDurationDimension.class,
        com.ads.analytics.model.dimension.homestorage.HomeStorageTypeDimension.class,
        com.ads.analytics.model.dimension.homestorage.OperatingSystemDimension.class
    ));
  }

} 
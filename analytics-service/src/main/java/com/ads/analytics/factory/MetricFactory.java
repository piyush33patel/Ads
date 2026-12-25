package com.ads.analytics.factory;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.ReportType;
import java.util.Set;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public final class MetricFactory extends FieldFactory {

  public MetricFactory(ApplicationContext context) {
    super(context);
    super.init(ReportType.PREBID, Set.of(
        com.ads.analytics.model.metric.prebid.CpmMetric.class,
        com.ads.analytics.model.metric.prebid.NetCpmMetric.class,
        com.ads.analytics.model.metric.prebid.ImpressionsMetric.class,
        com.ads.analytics.model.metric.prebid.RevenueMetric.class,
        com.ads.analytics.model.metric.prebid.NetRevenueMetric.class,
        com.ads.analytics.model.metric.prebid.RevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.prebid.NetRevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.prebid.RevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.prebid.NetRevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.prebid.ImpressionsPageDensityMetric.class,
        com.ads.analytics.model.metric.prebid.TimeToRespond.class
    ));
    super.init(ReportType.ADX, Set.of(
        com.ads.analytics.model.metric.adx.CpmMetric.class,
        com.ads.analytics.model.metric.adx.NetCpmMetric.class,
        com.ads.analytics.model.metric.adx.ImpressionsMetric.class,
        com.ads.analytics.model.metric.adx.RevenueMetric.class,
        com.ads.analytics.model.metric.adx.RevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.adx.RevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.adx.NetRevenueMetric.class,
        com.ads.analytics.model.metric.adx.NetRevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.adx.NetRevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.adx.ImpressionsPageDensityMetric.class,
        com.ads.analytics.model.metric.adx.ViewabilityMetric.class
    ));
    super.init(ReportType.APS, Set.of(
        com.ads.analytics.model.metric.aps.CpmMetric.class,
        com.ads.analytics.model.metric.aps.NetCpmMetric.class,
        com.ads.analytics.model.metric.aps.ImpressionsMetric.class,
        com.ads.analytics.model.metric.aps.RevenueMetric.class,
        com.ads.analytics.model.metric.aps.RevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.aps.RevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.aps.NetRevenueMetric.class,
        com.ads.analytics.model.metric.aps.NetRevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.aps.NetRevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.aps.ImpressionsPageDensityMetric.class,
        com.ads.analytics.model.metric.aps.ViewabilityMetric.class
    ));
    super.init(ReportType.OPEN_BIDDING, Set.of(
        com.ads.analytics.model.metric.openbidding.CpmMetric.class,
        com.ads.analytics.model.metric.openbidding.NetCpmMetric.class,
        com.ads.analytics.model.metric.openbidding.ImpressionsMetric.class,
        com.ads.analytics.model.metric.openbidding.RevenueMetric.class,
        com.ads.analytics.model.metric.openbidding.RevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.openbidding.RevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.openbidding.NetRevenueMetric.class,
        com.ads.analytics.model.metric.openbidding.NetRevenuePageRpmMetric.class,
        com.ads.analytics.model.metric.openbidding.NetRevenueSessionRpsMetric.class,
        com.ads.analytics.model.metric.openbidding.ImpressionsPageDensityMetric.class,
        com.ads.analytics.model.metric.openbidding.ViewabilityMetric.class
    ));
    super.init(ReportType.PAGE_VIEW, Set.of(
        com.ads.analytics.model.metric.pageview.PageViewMetric.class,
        com.ads.analytics.model.metric.pageview.PageViewPageRpmMetric.class,
        com.ads.analytics.model.metric.pageview.PageViewPageDensityMetric.class,
        com.ads.analytics.model.metric.pageview.PageNetRpmMetric.class,
        com.ads.analytics.model.metric.pageview.PageViewNetPageRpmMetric.class
    ));
    super.init(ReportType.SESSION, Set.of(
        com.ads.analytics.model.metric.session.SessionMetric.class,
        com.ads.analytics.model.metric.session.NetRpsMetric.class,
        com.ads.analytics.model.metric.session.RpsMetric.class,
        com.ads.analytics.model.metric.session.SessionNetRpsMetric.class,
        com.ads.analytics.model.metric.session.SessionRpsMetric.class
    ));
    super.init(ReportType.REPLICATED_SESSION, Set.of(
        com.ads.analytics.model.metric.replicatedsession.SessionsMetric.class,
        com.ads.analytics.model.metric.replicatedsession.SessionRpsMetric.class,
        com.ads.analytics.model.metric.replicatedsession.SessionNetRpsMetric.class,
        // rps and netRps are label-only computed markers, identical to the raw-log SESSION versions
        com.ads.analytics.model.metric.session.RpsMetric.class,
        com.ads.analytics.model.metric.session.NetRpsMetric.class
    ));
    super.init(ReportType.PREBID_INSIGHTS, Set.of(
        com.ads.analytics.model.metric.prebidinsights.AdRequestMetric.class,
        com.ads.analytics.model.metric.prebidinsights.ImpressionsMetric.class,
        com.ads.analytics.model.metric.prebidinsights.ExtrapolatedAdRequestMetric.class,
        com.ads.analytics.model.metric.prebidinsights.ZerothAdRequestMetric.class,
        com.ads.analytics.model.metric.prebidinsights.BidDensityMetric.class,
        com.ads.analytics.model.metric.prebidinsights.BidRateMetric.class,
        com.ads.analytics.model.metric.prebidinsights.BidRequestMetric.class,
        com.ads.analytics.model.metric.prebidinsights.BidResponseMetric.class,
        com.ads.analytics.model.metric.prebidinsights.UserIdSentMetric.class,
        com.ads.analytics.model.metric.prebidinsights.AvgTimeToRespond.class,
        com.ads.analytics.model.metric.prebidinsights.P99TimeToRespond.class,
        com.ads.analytics.model.metric.prebidinsights.P95TimeToRespond.class,
        com.ads.analytics.model.metric.prebidinsights.P90TimeToRespond.class,
        com.ads.analytics.model.metric.prebidinsights.WinRateMetric.class
    ));
    super.init(ReportType.TOTAL_IMPRESSIONS, Set.of(
        com.ads.analytics.model.metric.totalimpressions.ImpressionsMetric.class
    ));
    super.init(ReportType.HOME_STORAGE, Set.of(
        com.ads.analytics.model.metric.homestorage.CpmMetric.class,
        com.ads.analytics.model.metric.homestorage.ImpressionsMetric.class,
        com.ads.analytics.model.metric.homestorage.NetCpmMetric.class,
        com.ads.analytics.model.metric.homestorage.NetPageRpmMetric.class,
        com.ads.analytics.model.metric.homestorage.NetRevenueMetric.class,
        com.ads.analytics.model.metric.homestorage.NetRpsMetric.class,
        com.ads.analytics.model.metric.homestorage.PageRpmMetric.class,
        com.ads.analytics.model.metric.homestorage.PageViewsMetric.class,
        com.ads.analytics.model.metric.homestorage.RevenueMetric.class,
        com.ads.analytics.model.metric.homestorage.RpsMetric.class,
        com.ads.analytics.model.metric.homestorage.SessionsMetric.class
    ));
  }

} 
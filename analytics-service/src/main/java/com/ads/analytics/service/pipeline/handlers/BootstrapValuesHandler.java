package com.ads.analytics.service.pipeline.handlers;

import static com.ads.analytics.constant.BeanName.ADX_METRIC_IMPRESSIONS;
import static com.ads.analytics.constant.BeanName.ADX_METRIC_IMPRESSIONS_PAGE_DENSITY;
import static com.ads.analytics.constant.BeanName.ADX_METRIC_REVENUE_PAGE_RPM;

import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.model.metric.FillRateMetric;
import com.ads.analytics.model.metric.adx.ImpressionsMetric;
import com.ads.analytics.model.metric.adx.ImpressionsPageDensityMetric;
import com.ads.analytics.model.metric.adx.NetRevenuePageRpmMetric;
import com.ads.analytics.model.metric.adx.NetRevenueSessionRpsMetric;
import com.ads.analytics.model.metric.adx.RevenuePageRpmMetric;
import com.ads.analytics.model.metric.adx.RevenueSessionRpsMetric;
import com.ads.analytics.model.metric.pageview.PageDensityMetric;
import com.ads.analytics.model.metric.pageview.PageNetRpmMetric;
import com.ads.analytics.model.metric.pageview.PageRpmMetric;
import com.ads.analytics.model.metric.pageview.PageViewMetric;
import com.ads.analytics.model.metric.prebidinsights.ExtrapolatedAdRequestMetric;
import com.ads.analytics.model.metric.prebidinsights.RefreshRateMetric;
import com.ads.analytics.model.metric.session.NetRpsMetric;
import com.ads.analytics.model.metric.session.RpsMetric;
import com.ads.analytics.model.metric.session.SessionMetric;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class BootstrapValuesHandler implements DataProcessingHandler {

  private final PageViewMetric pageViewMetric;
  private final PageRpmMetric pageRpmMetric;
  private final PageNetRpmMetric pageNetRpmMetric;
  private final PageDensityMetric pageDensityMetric;

  private final RevenuePageRpmMetric revenuePageRpmMetric;
  private final NetRevenuePageRpmMetric netRevenuePageRpmMetric;
  private final RevenueSessionRpsMetric revenueSessionRpsMetric;
  private final NetRevenueSessionRpsMetric netRevenueSessionRpsMetric;
  private final ImpressionsPageDensityMetric impressionsPageDensityMetric;
  private final ImpressionsMetric impressionsMetric;

  private final SessionMetric sessionMetric;
  private final NetRpsMetric netRpsMetric;
  private final RpsMetric rpsMetric;

  private final ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric;
  private final FillRateMetric fillRateMetric;
  private final RefreshRateMetric refreshRateMetric;

  public BootstrapValuesHandler(PageViewMetric pageViewMetric, PageRpmMetric pageRpmMetric,
      PageNetRpmMetric pageNetRpmMetric,
      PageDensityMetric pageDensityMetric,
      NetRevenuePageRpmMetric netRevenuePageRpmMetric,
      @Qualifier(ADX_METRIC_REVENUE_PAGE_RPM) RevenuePageRpmMetric revenuePageRpmMetric,
      RevenueSessionRpsMetric revenueSessionRpsMetric,
      NetRevenueSessionRpsMetric netRevenueSessionRpsMetric,
      @Qualifier(ADX_METRIC_IMPRESSIONS_PAGE_DENSITY) ImpressionsPageDensityMetric impressionsPageDensityMetric,
      @Qualifier(ADX_METRIC_IMPRESSIONS)ImpressionsMetric impressionsMetric,
      SessionMetric sessionMetric, NetRpsMetric netRpsMetric, RpsMetric rpsMetric,
      ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric, FillRateMetric fillRateMetric,
      RefreshRateMetric refreshRateMetric) {
    this.pageViewMetric = pageViewMetric;
    this.pageRpmMetric = pageRpmMetric;
    this.pageNetRpmMetric = pageNetRpmMetric;
    this.pageDensityMetric = pageDensityMetric;
    this.revenuePageRpmMetric = revenuePageRpmMetric;
    this.netRevenuePageRpmMetric = netRevenuePageRpmMetric;
    this.revenueSessionRpsMetric = revenueSessionRpsMetric;
    this.netRevenueSessionRpsMetric = netRevenueSessionRpsMetric;
    this.impressionsPageDensityMetric = impressionsPageDensityMetric;
    this.impressionsMetric = impressionsMetric;
    this.sessionMetric = sessionMetric;
    this.netRpsMetric = netRpsMetric;
    this.rpsMetric = rpsMetric;
    this.extrapolatedAdRequestMetric = extrapolatedAdRequestMetric;
    this.fillRateMetric = fillRateMetric;
    this.refreshRateMetric = refreshRateMetric;
  }

  @Override
  public void handle(DataProcessingContext context) {
    QueryParams qp = context.getQueryParams();
    if (qp.getMetrics().contains(impressionsMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_IMPRESSION_METRIC, true);
    }
    if (qp.getMetrics().contains(pageViewMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_PAGE_VIEWS_METRIC, true);
      qp.getMetrics().remove(pageViewMetric.getLabel());
    }
    if (qp.getMetrics().contains(pageRpmMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_PAGE_RPM_METRIC, true);
      qp.getMetrics().remove(pageRpmMetric.getLabel());
      qp.getMetrics().add(revenuePageRpmMetric.getLabel());
    }
    if (qp.getMetrics().contains(pageDensityMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_PAGE_DENSITY_METRIC, true);
      qp.getMetrics().remove(pageDensityMetric.getLabel());
      qp.getMetrics().add(impressionsPageDensityMetric.getLabel());
    }
    if (qp.getMetrics().contains(pageNetRpmMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_NET_PAGE_RPM_METRIC, true);
      qp.getMetrics().remove(pageNetRpmMetric.getLabel());
      qp.getMetrics().add(netRevenuePageRpmMetric.getLabel());
    }
    if (qp.getMetrics().contains(sessionMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_SESSION_METRIC, true);
      qp.getMetrics().remove(sessionMetric.getLabel());
    }
    if (qp.getMetrics().contains(rpsMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_RPS_METRIC, true);
      qp.getMetrics().remove(rpsMetric.getLabel());
      qp.getMetrics().add(revenueSessionRpsMetric.getLabel());
    }
    if (qp.getMetrics().contains(netRpsMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_NET_RPS_METRIC, true);
      qp.getMetrics().remove(netRpsMetric.getLabel());
      qp.getMetrics().add(netRevenueSessionRpsMetric.getLabel());
    }
    if (qp.getMetrics().contains(extrapolatedAdRequestMetric.getLabel()) && !qp.getReports()
        .contains(ReportType.PREBID_INSIGHTS)) {
      context.putExtra(DataProcessingContext.HAS_EXTRAPOLATED_AD_REQUEST_METRIC_IN_NON_PREBID_INSIGHTS, true);
      qp.getMetrics().remove(extrapolatedAdRequestMetric.getLabel());
    }
    if (qp.getMetrics().contains(fillRateMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_FILL_RATE_METRIC, true);
      qp.getMetrics().remove(fillRateMetric.getLabel());
      if (!(boolean) context.getExtra(DataProcessingContext.HAS_IMPRESSION_METRIC, false)) {
        qp.getMetrics().add(impressionsMetric.getLabel());
      }
    }
    if (qp.getMetrics().contains(refreshRateMetric.getLabel())) {
      context.putExtra(DataProcessingContext.HAS_REFRESH_RATE_METRIC, true);
      qp.getMetrics().remove(refreshRateMetric.getLabel());
    }
  }
}
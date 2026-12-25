package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;
import static com.ads.analytics.constant.Number.ONE_MILLION;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_REVENUE_PAGE_RPM)
@Scope(PROTOTYPE)
public class RevenuePageRpmMetric extends Metric {

  private static final String SUFFIX = "_forPageRpm";

  public RevenuePageRpmMetric() {
    this.definition = "SUM(revenue) / "+ ONE_MILLION;
    this.column = "revenue";
    this.label = "revenue" + SUFFIX;
  }
} 
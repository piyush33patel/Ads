package com.ads.analytics.model.metric.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_METRIC_NET_REVENUE_PAGE_RPM)
@Scope(PROTOTYPE)
public class NetRevenuePageRpmMetric extends Metric {

  private static final String SUFFIX = "_forNetPageRpm";

  public NetRevenuePageRpmMetric() {
    this.definition = "CAST(SUM(CAST(cpm * multiplier AS DECIMAL(18,4)))/1000 AS DOUBLE)";
    this.column = "cpm";
    this.label = "netRevenue" + SUFFIX;
  }
}
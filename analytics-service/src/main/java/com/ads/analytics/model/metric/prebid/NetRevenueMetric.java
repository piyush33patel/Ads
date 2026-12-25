package com.ads.analytics.model.metric.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_METRIC_NET_REVENUE)
@Scope(PROTOTYPE)
public class NetRevenueMetric extends Metric {

  public NetRevenueMetric() {
    this.definition = "CAST(SUM(CAST(cpm * multiplier AS DECIMAL(18,4)))/1000 AS DOUBLE)";
    this.column = "cpm";
    this.label = "netRevenue";
  }

  public NetRevenueMetric withSuffix(String suffix) {
    this.label = this.label + suffix;
    return this;
  }
} 
package com.ads.analytics.model.metric.homestorage;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_METRIC_NET_REVENUE)
@Scope(PROTOTYPE)
public class NetRevenueMetric extends Metric {

  public NetRevenueMetric() {
    this.definition = "netRevenue";
    this.column = "netRevenue";
    this.label = "netRevenue";
  }

}
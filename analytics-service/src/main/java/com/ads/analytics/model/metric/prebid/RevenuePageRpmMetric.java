package com.ads.analytics.model.metric.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_METRIC_REVENUE_PAGE_RPM)
@Scope(PROTOTYPE)
public class RevenuePageRpmMetric extends Metric {

  private static final String SUFFIX = "_forPageRpm";

  public RevenuePageRpmMetric() {
    this.definition = "CAST(SUM(CAST(cpm AS DECIMAL(18,4)))/1000 AS DOUBLE)";
    this.column = "cpm";
    this.label = "revenue" + SUFFIX;
  }
}
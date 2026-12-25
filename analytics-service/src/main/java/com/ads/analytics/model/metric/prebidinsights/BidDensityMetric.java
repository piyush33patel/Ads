package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_BID_DENSITY)
public class BidDensityMetric extends Metric {

  public BidDensityMetric() {
    this.definition = "ROUND((bidResponses*1.0)/adRequests, 2)";
    this.column = "*";
    this.label = "bidDensity";
  }
}
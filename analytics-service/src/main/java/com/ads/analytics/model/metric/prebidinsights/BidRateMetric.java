package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_BID_RATE)
public class BidRateMetric extends Metric {

  public BidRateMetric() {
    this.definition = "ROUND(bidResponses*100.00/bidRequests, 2)";
    this.column = "*";
    this.label = "bidRate";
  }
}
package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_BID_RESPONSE)
public class BidResponseMetric extends Metric {

  public BidResponseMetric() {
    this.definition = "COUNT(*)";
    this.column = "*";
    this.label = "bidResponses";
  }
}
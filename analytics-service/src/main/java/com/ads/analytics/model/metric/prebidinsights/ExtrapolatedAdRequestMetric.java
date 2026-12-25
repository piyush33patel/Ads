package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_EXTRAPOLATED_AD_REQUEST)
public class ExtrapolatedAdRequestMetric extends Metric {

  public ExtrapolatedAdRequestMetric() {
    this.definition = "SUM(100/sample)";
    this.column = "sample";
    this.label = "extrapolatedAdRequests";
  }
}
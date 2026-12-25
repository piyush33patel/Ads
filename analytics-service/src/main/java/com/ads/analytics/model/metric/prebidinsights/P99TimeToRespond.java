package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_METRIC_P99_TIME_TO_RESPOND)
@Scope(PROTOTYPE)
public class P99TimeToRespond extends Metric {

  public P99TimeToRespond() {
    this.definition = "approx_percentile(timeToRespond, 0.99)";
    this.column = "timeToRespond";
    this.label = "p99TimeToRespond";
  }
}
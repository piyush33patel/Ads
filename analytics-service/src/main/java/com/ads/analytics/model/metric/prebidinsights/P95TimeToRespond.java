package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_METRIC_P95_TIME_TO_RESPOND)
@Scope(PROTOTYPE)
public class P95TimeToRespond extends Metric {

  public P95TimeToRespond() {
    this.definition = "approx_percentile(timeToRespond, 0.95)";
    this.column = "timeToRespond";
    this.label = "p95TimeToRespond";
  }
}
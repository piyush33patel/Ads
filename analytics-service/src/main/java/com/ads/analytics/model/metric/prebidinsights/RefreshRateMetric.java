package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_REFRESH_RATE)
public class RefreshRateMetric extends Metric {

  public RefreshRateMetric() {
    this.definition = "ROUND(adRequests*100.00/zerothAdRequests, 2)";
    this.column = "*";
    this.label = "refreshRate";
  }
}
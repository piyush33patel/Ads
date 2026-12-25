package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_WIN_RATE)
public class WinRateMetric extends Metric {

  public WinRateMetric() {
    this.definition = "ROUND(impressions*100.00/bidResponses, 2)";
    this.column = "*";
    this.label = "winRate";
  }
}
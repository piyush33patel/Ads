package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component(BeanName.PREBID_INSIGHTS_METRIC_ZEROTH_AD_REQUEST)
public class ZerothAdRequestMetric extends Metric {

  public ZerothAdRequestMetric() {
    this.definition = "SUM(CASE WHEN refreshCount=0 THEN 100/sample ELSE 0 END)";
    this.column = "refreshCount";
    this.label = "zerothAdRequests";
  }
}
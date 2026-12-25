package com.ads.analytics.model.metric.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_METRIC_IMPRESSIONS)
@Scope(PROTOTYPE)
public class ImpressionsMetric extends Metric {

  public ImpressionsMetric() {
    this.definition = "COUNT(*)";
    this.column = null;
    this.label = "impressions";
  }

} 
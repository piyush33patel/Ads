package com.ads.analytics.model.metric.totalimpressions;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.TOTAL_IMPRESSIONS_IMPRESSIONS)
@Scope(PROTOTYPE)
public class ImpressionsMetric extends Metric {

  public ImpressionsMetric() {
    this.definition = "SUM(impressions)";
    this.column = "impressions";
    this.label = "impressions";
  }
} 
package com.ads.analytics.model.metric.adx;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.ADX_METRIC_VIEWED_IMPRESSIONS)
@Scope(PROTOTYPE)
public class ViewedImpressionsMetric extends Metric {

  public ViewedImpressionsMetric() {
    this.definition = "SUM(viewedImpressions)";
    this.column = "viewedImpressions";
    this.label = "viewedImpressions";
  }
} 
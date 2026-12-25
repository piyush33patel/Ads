package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_MEASURED_IMPRESSIONS)
@Scope(PROTOTYPE)
public class MeasuredImpressionsMetric extends Metric {

  public MeasuredImpressionsMetric() {
    this.definition = "SUM(measuredImpressions)";
    this.column = "measuredImpressions";
    this.label = "measuredImpressions";
  }
} 
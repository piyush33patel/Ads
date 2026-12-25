package com.ads.analytics.model.metric;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Scope(PROTOTYPE)
@Component
public class FillRateMetric extends Metric {

  public FillRateMetric() {
    this.label = "fillRate";
  }
}
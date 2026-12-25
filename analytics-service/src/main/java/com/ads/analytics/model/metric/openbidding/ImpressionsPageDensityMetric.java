package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_IMPRESSIONS_PAGE_DENSITY)
@Scope(PROTOTYPE)
public class ImpressionsPageDensityMetric extends Metric {

  private static final String SUFFIX = "_forPageDensity";

  public ImpressionsPageDensityMetric() {
    this.definition = "SUM(impressions)";
    this.column = "impressions";
    this.label = "impressions" + SUFFIX;
  }
}
package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_CPM)
@Scope(PROTOTYPE)
public class CpmMetric extends Metric {

  private static final String SUFFIX = "_forCpm";

  public CpmMetric() {
    this.definition = "(SUM(revenue)/1000)/SUM(impressions)";
    this.column = "cpm";
    this.label = "cpm";
  }

  @Override
  public String toSelect() {
    String impressionsSelect = new ImpressionsMetric() {{
      this.label = this.label + SUFFIX;
    }}.toSelect();
    String revenueSelect = new RevenueMetric() {{
      this.label = this.label + SUFFIX;
    }}.toSelect();
    return impressionsSelect + ", " + revenueSelect;
  }
}

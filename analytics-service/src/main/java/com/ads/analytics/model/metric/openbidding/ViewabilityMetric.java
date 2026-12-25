package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_VIEWABILITY)
@Scope(PROTOTYPE)
public class ViewabilityMetric extends Metric {

  private static final String SUFFIX = "_forViewability";

  public ViewabilityMetric() {
    this.definition = "100*SUM(viewedImpressions)/SUM(measuredImpressions)";
    this.column = "viewability";
    this.label = "viewability";
  }

  @Override
  public String toSelect() {
    String viewedImpressionSelect = new ViewedImpressionsMetric() {{
      this.label = this.label + SUFFIX;
    }}.toSelect();
    String measuredImpressionSelect = new MeasuredImpressionsMetric() {{
      this.label = this.label + SUFFIX;
    }}.toSelect();
    return viewedImpressionSelect + ", " + measuredImpressionSelect;
  }
}

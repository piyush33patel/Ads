package com.ads.analytics.model.metric.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_METRIC_CPM)
@Scope(PROTOTYPE)
public class CpmMetric extends Metric {

  private static final String SUFFIX = "_forCpm";

  @Autowired
  private ApplicationContext applicationContext;

  public CpmMetric() {
    this.definition = "(SUM(CAST(cpm AS DECIMAL(18,4)))/1000) / NULLIF(COUNT(*),0)";
    this.column = "cpm";
    this.label = "cpm";
  }

  @Override
  public String toSelect() {
    ImpressionsMetric impressionsMetric = applicationContext.getBean(ImpressionsMetric.class);
    RevenueMetric revenueMetric = applicationContext.getBean(RevenueMetric.class);
    String impressionsSelect = impressionsMetric.withSuffix(SUFFIX).toSelect();
    String revenueSelect = revenueMetric.withSuffix(SUFFIX).toSelect();
    return impressionsSelect + ", " + revenueSelect;
  }
}

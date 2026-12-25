package com.ads.analytics.model.metric.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class PageViewMetric extends Metric {

  public PageViewMetric() {
    this.definition = "COUNT(*)";
    this.column = "*";
    this.label = "pageViews";
  }
} 
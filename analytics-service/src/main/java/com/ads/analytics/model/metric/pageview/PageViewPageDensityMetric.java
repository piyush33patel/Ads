package com.ads.analytics.model.metric.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class PageViewPageDensityMetric extends Metric {

  private static final String SUFFIX = "_forPageDensity";

  public PageViewPageDensityMetric() {
    this.definition = "COUNT(*)";
    this.column = "*";
    this.label = "pageViews" + SUFFIX;
  }
} 
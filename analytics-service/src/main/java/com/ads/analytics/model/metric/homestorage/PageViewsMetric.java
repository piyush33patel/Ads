package com.ads.analytics.model.metric.homestorage;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_METRIC_PAGE_VIEWS)
@Scope(PROTOTYPE)
public class PageViewsMetric extends Metric {

  public PageViewsMetric() {
    this.definition = "pageViews";
    this.column = "pageViews";
    this.label = "pageView";
  }
} 
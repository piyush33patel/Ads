package com.ads.analytics.model.metric.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class RpsMetric extends Metric {

  public RpsMetric() {
    this.label = "rps";
  }
}
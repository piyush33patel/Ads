package com.ads.analytics.model.metric.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class SessionRpsMetric extends Metric {

  private static final String SUFFIX = "_forRps";

  public SessionRpsMetric() {
    this.definition = "COUNT(DISTINCT uq_session_rn)";
    this.column = "uq_session_rn";
    this.label = "sessions" + SUFFIX;
  }
}
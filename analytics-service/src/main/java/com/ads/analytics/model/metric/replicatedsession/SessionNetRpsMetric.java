package com.ads.analytics.model.metric.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_METRIC_SESSIONS_FOR_NET_RPS)
@Scope(PROTOTYPE)
public class SessionNetRpsMetric extends Metric {

  private static final String SUFFIX = "_forNetRps";

  public SessionNetRpsMetric() {
    this.definition = "SUM(sessions)";
    this.column = "sessions";
    this.label = "sessions" + SUFFIX;
  }
}

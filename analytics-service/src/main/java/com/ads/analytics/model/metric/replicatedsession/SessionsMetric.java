package com.ads.analytics.model.metric.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_METRIC_SESSIONS)
@Scope(PROTOTYPE)
public class SessionsMetric extends Metric {

  public SessionsMetric() {
    this.definition = "SUM(sessions)";
    this.column = "sessions";
    this.label = "sessions";
  }
}

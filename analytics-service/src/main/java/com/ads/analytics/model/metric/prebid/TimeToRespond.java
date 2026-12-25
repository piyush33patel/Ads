package com.ads.analytics.model.metric.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_METRIC_TIME_TO_RESPOND)
@Scope(PROTOTYPE)
public class TimeToRespond extends Metric {

  public TimeToRespond() {
    this.definition = "AVG(timeToRespond)";
    this.column = "timeToRespond";
    this.label = "timeToRespond";
  }
} 
package com.ads.analytics.model.metric.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_METRIC_AVG_TIME_TO_RESPOND)
@Scope(PROTOTYPE)
public class AvgTimeToRespond extends Metric {

  public AvgTimeToRespond() {
    this.definition = "CAST(AVG(timeToRespond) AS INTEGER)";
    this.column = "timeToRespond";
    this.label = "avgTimeToRespond";
  }
}
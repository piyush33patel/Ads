package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_EVENT)
public class EventDimension extends Dimension {

  public EventDimension() {
    this.definition = "event";
    this.column = "event";
    this.label = "event";
  }
} 
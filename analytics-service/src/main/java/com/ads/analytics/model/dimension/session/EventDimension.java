package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_EVENT)
@Scope(PROTOTYPE)
public class EventDimension extends Dimension {

  public EventDimension() {
    this.definition = "event";
    this.column = "event";
    this.label = "event";
  }
} 
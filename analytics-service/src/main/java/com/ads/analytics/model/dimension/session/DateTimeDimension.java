package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_DATE_TIME)
@Scope(PROTOTYPE)
public class DateTimeDimension extends Dimension {

  public DateTimeDimension() {
    this.definition = "datetime";
    this.column = "datetime";
    this.label = "datetime";
  }
} 
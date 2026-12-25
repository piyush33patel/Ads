package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class TimeZonedDateTimeDimension extends Dimension {

  public TimeZonedDateTimeDimension() {
    this("GMT");
  }

  public TimeZonedDateTimeDimension(String timeZone) {
    this.definition = String.format("at_timezone(datetime, '%s')", timeZone);
    this.column = "datetime";
    this.label = "datetime";
  }
} 
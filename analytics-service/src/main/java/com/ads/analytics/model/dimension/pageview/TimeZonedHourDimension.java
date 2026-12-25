package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class TimeZonedHourDimension extends Dimension {

  public TimeZonedHourDimension() {
    this("GMT");
  }

  public TimeZonedHourDimension(String timeZone) {
    this.definition = String.format("DATE_FORMAT(at_timezone(datetime, '%s'), '%s')", timeZone, "%Y-%m-%d %H:00");
    this.column = "datetime";
    this.label = "hour";
  }
} 
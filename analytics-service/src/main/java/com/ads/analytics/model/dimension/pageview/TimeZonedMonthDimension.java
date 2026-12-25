package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class TimeZonedMonthDimension extends Dimension {

  public TimeZonedMonthDimension() {
    this("GMT");
  }

  public TimeZonedMonthDimension(String timeZone) {
    this.definition = String.format("DATE_FORMAT(at_timezone(datetime, '%s'), '%s')", timeZone, "%Y-%m");
    this.column = "datetime";
    this.label = "month";
  }
} 
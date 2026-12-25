package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class TimeZonedDateDimension extends Dimension {

  public TimeZonedDateDimension() {
    this("GMT");
  }

  public TimeZonedDateDimension(String timeZone) {
    this.definition = String.format("date(at_timezone(datetime, '%s'))", timeZone);
    this.column = "datetime";
    this.label = "date";
  }
} 
package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_TIME_ZONED_DATE_TIME)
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
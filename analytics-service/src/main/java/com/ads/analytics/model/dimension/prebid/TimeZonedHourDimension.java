package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_TIME_ZONED_HOUR)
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
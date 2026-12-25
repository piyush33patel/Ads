package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_TIME_ZONED_MONTH)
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
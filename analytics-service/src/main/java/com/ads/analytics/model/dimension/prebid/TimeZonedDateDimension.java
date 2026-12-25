package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_TIME_ZONED_DATE)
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
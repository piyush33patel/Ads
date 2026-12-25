package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_HOUR)
public class HourDimension extends Dimension {

  public HourDimension() {
    this.definition = "DATE_FORMAT(datetime, '%Y-%m-%d %H:00')";
    this.column = "datetime";
    this.label = "hour";
  }
} 
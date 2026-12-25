package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_DATE_TIME)
public class DateTimeDimension extends Dimension {

  public DateTimeDimension() {
    this.definition = "datetime";
    this.column = "datetime";
    this.label = "datetime";
  }
} 
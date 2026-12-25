package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_MONTH)
public class MonthDimension extends Dimension {

  public MonthDimension() {
    this.definition = "DATE_FORMAT(datetime, '%Y-%m')";
    this.column = "datetime";
    this.label = "month";
  }
} 
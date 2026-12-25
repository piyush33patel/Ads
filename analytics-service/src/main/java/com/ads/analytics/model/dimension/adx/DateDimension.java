package com.ads.analytics.model.dimension.adx;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.ADX_DIMENSION_DATE)
public class DateDimension extends Dimension {

  public DateDimension() {
    this.definition = "date(date)";
    this.column = "date";
    this.label = "date";
  }
} 
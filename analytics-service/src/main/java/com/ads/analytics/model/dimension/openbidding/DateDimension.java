package com.ads.analytics.model.dimension.openbidding;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_DIMENSION_DATE)
public class DateDimension extends Dimension {

  public DateDimension() {
    this.definition = "date(date)";
    this.column = "date";
    this.label = "date";
  }
}
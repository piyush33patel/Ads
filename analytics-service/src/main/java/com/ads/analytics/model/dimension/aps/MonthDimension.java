package com.ads.analytics.model.dimension.aps;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.APS_DIMENSION_MONTH)
public class MonthDimension extends Dimension {

  public MonthDimension() {
    this.definition = "DATE_FORMAT(date(date), '%Y-%m')";
    this.column = "date";
    this.label = "month";
  }
}
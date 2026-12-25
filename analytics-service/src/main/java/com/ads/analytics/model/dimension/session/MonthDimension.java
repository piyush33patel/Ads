package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_MONTH)
@Scope(PROTOTYPE)
public class MonthDimension extends Dimension {

  public MonthDimension() {
    this.definition = "DATE_FORMAT(datetime, '%Y-%m')";
    this.column = "datetime";
    this.label = "month";
  }
} 
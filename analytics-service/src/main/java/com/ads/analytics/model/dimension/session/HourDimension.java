package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_HOUR)
@Scope(PROTOTYPE)
public class HourDimension extends Dimension {

  public HourDimension() {
    this.definition = "DATE_FORMAT(datetime, '%Y-%m-%d %H:00')";
    this.column = "datetime";
    this.label = "hour";
  }
} 
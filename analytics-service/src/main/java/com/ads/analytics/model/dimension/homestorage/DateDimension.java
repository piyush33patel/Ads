package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DIMENSION_DATE)
@ToString(callSuper = true)
public class DateDimension extends Dimension {

  public DateDimension() {
    this.definition = "date";
    this.column = "date";
    this.label = "date";
  }
} 
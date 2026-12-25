package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_DATE)
@ToString(callSuper = true)
public class DateDimension extends Dimension {

  public DateDimension() {
    this.definition = "date(datetime)";
    this.column = "datetime";
    this.label = "date";
  }
} 
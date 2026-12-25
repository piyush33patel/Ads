package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_DIMENSION_DATE)
@Scope(PROTOTYPE)
public class DateDimension extends Dimension {

  public DateDimension() {
    this.definition = "date(date)";
    this.column = "date";
    this.label = "date";
  }
}

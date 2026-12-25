package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_DIMENSION_MONTH)
@Scope(PROTOTYPE)
public class MonthDimension extends Dimension {

  public MonthDimension() {
    this.definition = "DATE_FORMAT(date(date), '%Y-%m')";
    this.column = "date";
    this.label = "month";
  }
}

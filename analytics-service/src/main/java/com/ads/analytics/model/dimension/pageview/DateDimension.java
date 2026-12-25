package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
@ToString(callSuper = true)
public class DateDimension extends Dimension {

  public DateDimension() {
    this.definition = "date(datetime)";
    this.column = "datetime";
    this.label = "date";
  }
} 
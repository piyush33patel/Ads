package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
@ToString(callSuper = true)
public class CountryDimension extends Dimension {

  public CountryDimension() {
    this.definition = "country";
    this.column = "country";
    this.label = "country";
  }
} 
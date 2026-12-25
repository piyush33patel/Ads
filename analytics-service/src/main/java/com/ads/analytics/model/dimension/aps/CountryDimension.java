package com.ads.analytics.model.dimension.aps;

import static com.ads.analytics.constant.BeanName.APS_DIMENSION_COUNTRY;

import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(APS_DIMENSION_COUNTRY)
public class CountryDimension extends Dimension {

  public CountryDimension() {
    this.definition = "country";
    this.column = "country";
    this.label = "country";
  }
} 
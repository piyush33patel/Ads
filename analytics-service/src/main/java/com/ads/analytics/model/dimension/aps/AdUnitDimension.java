package com.ads.analytics.model.dimension.aps;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.APS_DIMENSION_AD_UNIT)
public class AdUnitDimension extends Dimension {

  public AdUnitDimension() {
    this.definition = "adUnit";
    this.column = "adUnit";
    this.label = "adUnit";
  }
} 
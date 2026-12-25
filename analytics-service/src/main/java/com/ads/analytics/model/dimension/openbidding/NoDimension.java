package com.ads.analytics.model.dimension.openbidding;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_DIMENSION_NO)
public class NoDimension extends Dimension {

  public NoDimension() {
    this.definition = String.format("'%s'", "noDimension");
    this.label = "noDimension";
  }
}
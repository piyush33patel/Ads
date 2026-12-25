package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_NO)
public class NoDimension extends Dimension {

  public NoDimension() {
    this.definition = String.format("'%s'", "noDimension");
    this.label = "noDimension";
  }
}
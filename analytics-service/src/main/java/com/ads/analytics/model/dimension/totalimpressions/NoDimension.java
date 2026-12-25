package com.ads.analytics.model.dimension.totalimpressions;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.TOTAL_IMPRESSIONS_DIMENSION_NO)
public class NoDimension extends Dimension {

  public NoDimension() {
    this.definition = String.format("'%s'", "noDimension");
    this.label = "noDimension";
  }
}
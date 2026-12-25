package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_AD_UNIT_CODE)
@ToString(callSuper = true)
public class AdUnitCodeDimension extends Dimension {

  public AdUnitCodeDimension() {
    this.definition = "adUnitCode";
    this.column = "adUnitCode";
    this.label = "adUnitCode";
  }
} 
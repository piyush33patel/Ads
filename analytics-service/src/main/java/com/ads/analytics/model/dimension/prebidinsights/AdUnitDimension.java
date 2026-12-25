package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_AD_UNIT)
@ToString(callSuper = true)
public class AdUnitDimension extends Dimension {

  public AdUnitDimension() {
    this.definition = "REGEXP_REPLACE(adUnit, '^/[0-9]+/', '')";
    this.column = "adUnit";
    this.label = "adUnit";
  }
}
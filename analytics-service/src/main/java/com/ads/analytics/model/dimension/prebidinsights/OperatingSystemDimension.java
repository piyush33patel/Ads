package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_OPERATING_SYSTEM)
public class OperatingSystemDimension extends Dimension {

  public OperatingSystemDimension() {
    this.definition = "CASE WHEN strpos(lower(operatingSystem), 'android') > 0 THEN 'Android' "
        + "WHEN strpos(lower(operatingSystem), 'ios') > 0 THEN 'Apple iOS' "
        + "ELSE 'Other' END";
    this.column = "operatingSystem";
    this.label = "operatingSystem";
  }
}
package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_COUNTRY_REGION)
@ToString(callSuper = true)
public class CountryRegionDimension extends Dimension {

  public CountryRegionDimension() {
    this.definition = "countryRegion";
    this.column = "countryRegion";
    this.label = "countryRegion";
  }
} 
package com.ads.analytics.model.dimension.prebid;

import static com.ads.analytics.constant.BeanName.PREBID_DIMENSION_COUNTRY;

import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@ToString(callSuper = true)
@Component(PREBID_DIMENSION_COUNTRY)
public class CountryDimension extends Dimension {

  public CountryDimension() {
    this.definition = "country";
    this.column = "country";
    this.label = "country";
  }
} 
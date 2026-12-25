package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_URL)
public class UrlDimension extends Dimension {

  public UrlDimension() {
    this.definition = "url";
    this.column = "url";
    this.label = "url";
  }
} 
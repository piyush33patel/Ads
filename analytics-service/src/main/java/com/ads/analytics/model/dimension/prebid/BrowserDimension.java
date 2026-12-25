package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_BROWSER)
public class BrowserDimension extends Dimension {

  public BrowserDimension() {
    this.definition = "browser";
    this.column = "browser";
    this.label = "browser";
  }
}
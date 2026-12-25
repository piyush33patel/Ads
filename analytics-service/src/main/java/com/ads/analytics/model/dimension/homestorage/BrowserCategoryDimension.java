package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DIMENSION_BROWSER)
public class BrowserCategoryDimension extends Dimension {

  public BrowserCategoryDimension() {
    this.definition = "browserCategory";
    this.column = "browserCategory";
    this.label = "browserCategory";
  }
}
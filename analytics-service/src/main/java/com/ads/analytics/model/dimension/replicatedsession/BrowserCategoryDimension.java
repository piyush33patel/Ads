package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_DIMENSION_BROWSER_CATEGORY)
@Scope(PROTOTYPE)
public class BrowserCategoryDimension extends Dimension {

  public BrowserCategoryDimension() {
    this.definition = "browserCategory";
    this.column = "browserCategory";
    this.label = "browserCategory";
  }
}

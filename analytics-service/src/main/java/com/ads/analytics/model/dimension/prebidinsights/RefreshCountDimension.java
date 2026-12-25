package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_REFRESH_COUNT)
public class RefreshCountDimension extends Dimension {

  public RefreshCountDimension() {
    this.definition = "refreshCount";
    this.column = "refreshCount";
    this.label = "refreshCount";
  }
} 
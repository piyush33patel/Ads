package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_SIZE)
public class SizeDimension extends Dimension {

  public SizeDimension() {
    this.definition = "CAST(width AS VARCHAR) || 'x' || CAST(height AS VARCHAR)";
    this.column = "size";
    this.label = "size";
  }
} 
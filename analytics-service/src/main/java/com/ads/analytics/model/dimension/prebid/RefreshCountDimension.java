package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_REFRESH_COUNT)
public class RefreshCountDimension extends Dimension {

  public RefreshCountDimension() {
    this.definition = """
        CASE\s
            WHEN refreshCount=0 THEN 'First'
            WHEN refreshCount>0 THEN 'Subsequent'
        END""";
    this.column = "refreshCount";
    this.label = "refreshCount";
  }
} 
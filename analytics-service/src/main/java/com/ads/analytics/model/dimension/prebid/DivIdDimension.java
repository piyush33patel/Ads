package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_DIV_ID)
@ToString(callSuper = true)
public class DivIdDimension extends Dimension {

  public DivIdDimension() {
    this.definition = "divId";
    this.column = "divId";
    this.label = "divId";
  }
} 
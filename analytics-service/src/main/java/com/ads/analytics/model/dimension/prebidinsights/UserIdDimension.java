package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_USER_ID)
public class UserIdDimension extends Dimension {

  public UserIdDimension() {
    this.definition = "eId";
    this.column = "eIds";
    this.label = "userId";
  }
}
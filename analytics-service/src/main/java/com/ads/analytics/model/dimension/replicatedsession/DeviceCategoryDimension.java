package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_DIMENSION_DEVICE_CATEGORY)
@Scope(PROTOTYPE)
public class DeviceCategoryDimension extends Dimension {

  public DeviceCategoryDimension() {
    this.definition = "deviceCategory";
    this.column = "deviceCategory";
    this.label = "deviceCategory";
  }
}

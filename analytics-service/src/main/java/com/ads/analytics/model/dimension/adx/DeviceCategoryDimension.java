package com.ads.analytics.model.dimension.adx;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.ADX_DIMENSION_DEVICE_CATEGORY)
public class DeviceCategoryDimension extends Dimension {

  public DeviceCategoryDimension() {
    this.definition = "deviceCategory";
    this.column = "deviceCategory";
    this.label = "deviceCategory";
  }
}
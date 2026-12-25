package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DIMENSION_DEVICE)
public class DeviceCategoryDimension extends Dimension {

  public DeviceCategoryDimension() {
    this.definition = "deviceCategory";
    this.column = "deviceCategory";
    this.label = "deviceCategory";
  }
}
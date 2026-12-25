package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DIMENSION_OS)
public class OperatingSystemDimension extends Dimension {

  public OperatingSystemDimension() {
    this.definition = "operatingSystem";
    this.column = "operatingSystem";
    this.label = "operatingSystem";
  }
}
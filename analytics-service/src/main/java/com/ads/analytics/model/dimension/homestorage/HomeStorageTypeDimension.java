package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_TYPE_DIMENSION)
public class HomeStorageTypeDimension extends Dimension {

  public HomeStorageTypeDimension() {
    this.definition = "homeStorageType";
    this.column = "homeStorageType";
    this.label = "homeStorageType";
  }
}
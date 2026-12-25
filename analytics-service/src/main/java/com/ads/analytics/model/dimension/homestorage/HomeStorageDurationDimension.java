package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DURATION_DIMENSION)
public class HomeStorageDurationDimension extends Dimension {

  public HomeStorageDurationDimension() {
    this.definition = "homeStorageDuration";
    this.column = "homeStorageDuration";
    this.label = "homeStorageDuration";
  }
}
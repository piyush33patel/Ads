package com.ads.analytics.model.dimension.homestorage;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DIMENSION_AD_UNIT)
@ToString(callSuper = true)
public class AdUnitDimension extends Dimension {

  public AdUnitDimension() {
    this.definition = "adUnit";
    this.column = "adUnit";
    this.label = "adUnit";
  }
}
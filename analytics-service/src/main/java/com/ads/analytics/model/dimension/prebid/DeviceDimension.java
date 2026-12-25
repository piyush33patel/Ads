package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_DEVICE)
public class DeviceDimension extends Dimension {

  public DeviceDimension() {
    this.definition = "device";
    this.column = "device";
    this.label = "device";
  }
}
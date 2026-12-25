package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.REPLICATED_SESSION_DIMENSION_OPERATING_SYSTEM)
@Scope(PROTOTYPE)
public class OperatingSystemDimension extends Dimension {

  public OperatingSystemDimension() {
    this.definition = "operatingSystem";
    this.column = "operatingSystem";
    this.label = "operatingSystem";
  }
}

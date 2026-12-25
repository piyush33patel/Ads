package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_OPERATING_SYSTEM)
@Scope(PROTOTYPE)
public class OperatingSystemDimension extends Dimension {

  public OperatingSystemDimension() {
    this.definition = "CASE WHEN strpos(lower(operatingSystem), 'android') > 0 THEN 'Android' "
        + "WHEN strpos(lower(operatingSystem), 'ios') > 0 THEN 'Apple iOS' "
        + "ELSE 'Other' END";
    this.column = "operatingSystem";
    this.label = "operatingSystem";
  }
}
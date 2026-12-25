package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_DEVICE_CATEGORY)
@Scope(PROTOTYPE)
public class DeviceCategoryDimension extends Dimension {

  public DeviceCategoryDimension() {
    this.definition = "CASE WHEN strpos(lower(deviceCategory), 'desktop') > 0 THEN 'Desktop'\n"
        + "WHEN strpos(lower(deviceCategory), 'smartphone') > 0 THEN 'Smartphone'\n"
        + "WHEN strpos(lower(deviceCategory), 'tablet') > 0 THEN 'Tablet'\n"
        + "WHEN strpos(lower(deviceCategory), 'connected') > 0 THEN 'Connected TV'\n"
        + "ELSE 'Other' END";
    this.column = "deviceCategory";
    this.label = "deviceCategory";
  }
}
package com.ads.analytics.model.dimension.prebid;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_MEDIA_TYPE)
@ToString(callSuper = true)
public class MediaTypeDimension extends Dimension {

  public MediaTypeDimension() {
    this.definition = "mediaType";
    this.column = "mediaType";
    this.label = "mediaType";
  }
} 
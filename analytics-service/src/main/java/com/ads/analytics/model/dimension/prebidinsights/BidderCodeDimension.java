package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_BIDDER_CODE)
@ToString(callSuper = true)
public class BidderCodeDimension extends Dimension {

  public BidderCodeDimension() {
    this.definition = "bidderCode";
    this.column = "bidderCode";
    this.label = "bidderCode";
  }
} 
package com.ads.analytics.model.dimension.openbidding;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_DIMENSION_BIDDER_CODE)
@ToString(callSuper = true)
public class BidderCodeDimension extends Dimension {

  public BidderCodeDimension() {
    this.definition = String.format("'%s'", "Open Bidding");
    this.column = "bidderCode";
    this.label = "bidderCode";
  }
}
package com.ads.analytics.model.dimension.adx;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import lombok.ToString;
import org.springframework.stereotype.Component;

@Component(BeanName.ADX_DIMENSION_BIDDER_CODE)
@ToString(callSuper = true)
public class BidderCodeDimension extends Dimension {

  public BidderCodeDimension() {
    this.definition = String.format("'%s'", "Adx");
    this.column = "bidderCode";
    this.label = "bidderCode";
  }
} 
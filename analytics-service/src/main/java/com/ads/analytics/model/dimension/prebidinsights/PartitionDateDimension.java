package com.ads.analytics.model.dimension.prebidinsights;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_PARTITION_DATE)
public class PartitionDateDimension extends Dimension {

  public PartitionDateDimension() {
    this.definition = "partition_date";
    this.column = "partition_date";
    this.label = "partition_date";
  }
} 
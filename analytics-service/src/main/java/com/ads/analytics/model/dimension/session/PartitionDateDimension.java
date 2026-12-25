package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_PARTITION_DATE)
@Scope(PROTOTYPE)
public class PartitionDateDimension extends Dimension {

  public PartitionDateDimension() {
    this.definition = "partition_date";
    this.column = "partition_date";
    this.label = "partition_date";
  }
}
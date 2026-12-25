package com.ads.analytics.model.dimension.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_DEMAND_OWNERSHIP)
@Scope(PROTOTYPE)
public class DemandOwnershipDimension extends Dimension {

  public DemandOwnershipDimension() {
    this.definition = "CASE WHEN isPlatformOwner=true THEN 'Platform' ELSE 'Publisher' END";
    this.column = "isPlatformOwner";
    this.label = "demandOwnership";
  }

} 
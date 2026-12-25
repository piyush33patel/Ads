package com.ads.analytics.model.dimension.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_DOMAIN)
@Scope(PROTOTYPE)
public class DomainDimension extends Dimension {

  public DomainDimension() {
    this.definition = "domain_display_name";
    this.column = "domain_display_name";
    this.label = "domain";
  }

}
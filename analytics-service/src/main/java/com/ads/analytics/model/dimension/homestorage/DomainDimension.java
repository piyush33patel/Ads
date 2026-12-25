package com.ads.analytics.model.dimension.homestorage;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_DIMENSION_DOMAIN)
@Scope(PROTOTYPE)
public class DomainDimension extends Dimension {

  public DomainDimension() {
    this.definition = "domain";
    this.column = "domain";
    this.label = "domain";
  }

}
package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(PROTOTYPE)
public class NoDimension extends Dimension {

  public NoDimension() {
    this.definition = String.format("'%s'", "noDimension");
    this.label = "noDimension";
  }
}
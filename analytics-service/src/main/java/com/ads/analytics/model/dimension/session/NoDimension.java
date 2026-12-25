package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_NO)
@Scope(PROTOTYPE)
public class NoDimension extends Dimension {

  public NoDimension() {
    this.definition = String.format("'%s'", "noDimension");
    this.label = "noDimension";
  }
}
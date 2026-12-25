package com.ads.analytics.model.dimension.totalimpressions;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.NameResolutionSqlUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component(BeanName.TOTAL_IMPRESSIONS_DIMENSION_DOMAIN)
public class DomainDimension extends Dimension {

  @Autowired
  private NameResolutionSqlUtil nameResolutionSqlUtil;

  public DomainDimension() {
    this.definition = "wrapId";
    this.column = "wrapId";
    this.label = "domain";
  }

  @Override
  public String toSelect() {
    return String.format("%s AS \"%s\"", nameResolutionSqlUtil.resolveDisplayNameByWrapId(), label);
  }

  @Override
  public String toGroupBy() {
    return nameResolutionSqlUtil.resolveDisplayNameByWrapId();
  }
}

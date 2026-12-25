package com.ads.analytics.model.dimension.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.QueryStatementUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_DOMAIN)
@Scope(PROTOTYPE)
public class DomainDimension extends Dimension {

  @Autowired
  private QueryStatementUtil queryStatementUtil;

  public DomainDimension() {
    this.definition = "domain";
    this.column = "domain";
    this.label = "domain";
  }

  @Override
  public String toSelect() {
    this.definition = queryStatementUtil.getDomainAliasQueryStatement();
    return super.toSelect();
  }
}
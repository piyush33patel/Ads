package com.ads.analytics.model.dimension.session;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.NameResolutionSqlUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.SESSION_DIMENSION_DOMAIN)
@Scope(PROTOTYPE)
public class DomainDimension extends Dimension {

  @Autowired
  private NameResolutionSqlUtil nameResolutionSqlUtil;

  public DomainDimension() {
    this.definition = "nm_domain_display_name";
    this.column = "nm_domain_display_name";
    this.label = "domain";
  }

  @Override
  public String toSelect() {
    return String.format("%s AS \"%s\"", nameResolutionSqlUtil.resolveDisplayNameByDomainHost(),
        label);
  }

  @Override
  public String toGroupBy() {
    return nameResolutionSqlUtil.resolveDisplayNameByDomainHost();
  }
} 
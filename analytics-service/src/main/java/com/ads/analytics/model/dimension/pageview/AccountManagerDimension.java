package com.ads.analytics.model.dimension.pageview;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.NameResolutionSqlUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PAGE_VIEW_DIMENSION_ACCOUNT_MANAGER)
@Scope(PROTOTYPE)
public class AccountManagerDimension extends Dimension {

  @Autowired
  private NameResolutionSqlUtil nameResolutionSqlUtil;

  public AccountManagerDimension() {
    this.definition = "nm_account_manager";
    this.column = "nm_account_manager";
    this.label = "accountManager";
  }

  @Override
  public String toSelect() {
    return String.format("%s AS \"%s\"",
        nameResolutionSqlUtil.resolveAccountManagerByDomainHost(), label);
  }

  @Override
  public String toGroupBy() {
    return nameResolutionSqlUtil.resolveAccountManagerByDomainHost();
  }
}

package com.ads.analytics.model.dimension.prebidinsights;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.AccountManagerDimensionStatementUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_INSIGHTS_DIMENSION_ACCOUNT_MANAGER)
@Scope(PROTOTYPE)
public class AccountManagerDimension extends Dimension {

  @Autowired
  private AccountManagerDimensionStatementUtil statementUtil;

  public AccountManagerDimension() {
    this.definition = "accountManager";
    this.column = "accountManager";
    this.label = "accountManager";
  }

  public String toSelect() {
    this.definition = statementUtil.getDomainAccountManagerQueryStatement();
    return super.toSelect();
  }
} 
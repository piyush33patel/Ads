package com.ads.analytics.model.dimension.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.AccountManagerDimensionStatementUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_DIMENSION_ACCOUNT_MANAGER)
@Scope(PROTOTYPE)
public class AccountManagerDimension extends Dimension {

  @Autowired
  private AccountManagerDimensionStatementUtil statementUtil;

  public AccountManagerDimension() {
    this.definition = "wrapId";
    this.column = "accountManager";
    this.label = "accountManager";
  }

  public String toSelect() {
    this.definition = statementUtil.getWrapperIdAccountManagerQueryStatement();
    return super.toSelect();
  }
} 
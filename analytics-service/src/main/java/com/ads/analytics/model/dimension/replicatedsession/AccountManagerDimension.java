package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.AccountManagerDimensionStatementUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Account manager is derived from the domain column, which in the replicated table already holds the
 * wrapper display name — so the CASE is keyed on display name rather than hostname.
 */
@Component(BeanName.REPLICATED_SESSION_DIMENSION_ACCOUNT_MANAGER)
@Scope(PROTOTYPE)
public class AccountManagerDimension extends Dimension {

  @Autowired
  private AccountManagerDimensionStatementUtil statementUtil;

  public AccountManagerDimension() {
    this.definition = "accountManager";
    this.column = "accountManager";
    this.label = "accountManager";
  }

  @Override
  public String toSelect() {
    this.definition = statementUtil.getDisplayNameAccountManagerQueryStatement();
    return super.toSelect();
  }
}

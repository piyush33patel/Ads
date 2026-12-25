package com.ads.analytics.model.dimension.prebid;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.PREBID_DIMENSION_ACCOUNT_MANAGER)
@Scope(PROTOTYPE)
public class AccountManagerDimension extends Dimension {

  public AccountManagerDimension() {
    // Resolved in the CTE via the query_revenue_share_naming join (see PrebidBaseStatementService).
    this.definition = "account_manager";
    this.column = "account_manager";
    this.label = "accountManager";
  }

}

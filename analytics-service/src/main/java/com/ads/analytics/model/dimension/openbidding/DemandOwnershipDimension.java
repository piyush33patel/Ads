package com.ads.analytics.model.dimension.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;
import static com.ads.analytics.constant.GenericConstants.OPEN_BIDDING_BIDDER_CODE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.QueryStatementUtil;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_DIMENSION_DEMAND_OWNERSHIP)
@Scope(PROTOTYPE)
public class DemandOwnershipDimension extends Dimension {

  @Autowired
  private QueryStatementUtil queryStatementUtil;

  public DemandOwnershipDimension() {
    this.definition = "%s";
    this.column = "demandOwnership";
    this.label = "demandOwnership";
  }

  @Override
  public String toSelect(Map<String, Object> params) {
    List<String> domains = (List<String>) params.get("domains");
    this.definition = String.format(this.definition,
        queryStatementUtil.getGamOwnershipQueryStatement(domains, OPEN_BIDDING_BIDDER_CODE));
    return super.toSelect();
  }

} 
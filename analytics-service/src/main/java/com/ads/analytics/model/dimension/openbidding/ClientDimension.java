package com.ads.analytics.model.dimension.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.ClientDimensionStatementUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_DIMENSION_CLIENT)
@Scope(PROTOTYPE)
public class ClientDimension extends Dimension {

  @Autowired
  private ClientDimensionStatementUtil statementUtil;

  public ClientDimension() {
    this.definition = "wrapId";
    this.column = "client";
    this.label = "client";
  }

  public String toSelect() {
    this.definition = statementUtil.getWrapperIdClientQueryStatement();
    return super.toSelect();
  }
} 
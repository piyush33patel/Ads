package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import com.ads.analytics.util.ClientDimensionStatementUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Client is derived from the domain column, which in the replicated table already holds the wrapper
 * display name — so the CASE is keyed on display name rather than hostname.
 */
@Component(BeanName.REPLICATED_SESSION_DIMENSION_CLIENT)
@Scope(PROTOTYPE)
public class ClientDimension extends Dimension {

  @Autowired
  private ClientDimensionStatementUtil statementUtil;

  public ClientDimension() {
    this.definition = "client";
    this.column = "client";
    this.label = "client";
  }

  @Override
  public String toSelect() {
    this.definition = statementUtil.getDisplayNameClientQueryStatement();
    return super.toSelect();
  }
}

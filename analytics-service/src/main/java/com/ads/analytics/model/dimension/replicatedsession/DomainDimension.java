package com.ads.analytics.model.dimension.replicatedsession;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.dimension.Dimension;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * The replicated session data stores the wrapper display name in the domain column (the alias
 * mapping was applied at replication time), so no host-to-display-name translation is needed here.
 */
@Component(BeanName.REPLICATED_SESSION_DIMENSION_DOMAIN)
@Scope(PROTOTYPE)
public class DomainDimension extends Dimension {

  public DomainDimension() {
    this.definition = "domain";
    this.column = "domain";
    this.label = "domain";
  }
}

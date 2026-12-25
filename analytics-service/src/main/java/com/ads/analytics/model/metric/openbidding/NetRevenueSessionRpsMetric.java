package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;
import static com.ads.analytics.constant.Number.ONE_MILLION;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import com.ads.analytics.util.QueryStatementUtil;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_NET_REVENUE_RPS)
@Scope(PROTOTYPE)
public class NetRevenueSessionRpsMetric extends Metric {

  private static final String SUFFIX = "_forNetRps";

  @Autowired
  private QueryStatementUtil queryStatementUtil;

  public NetRevenueSessionRpsMetric() {
    this.definition = "SUM(%s) / " + ONE_MILLION;
    this.column = "revenue";
    this.label = "netRevenue" + SUFFIX;
  }

  @Override
  public String toSelect(Map<String, Object> params) {
    List<String> domains = (List<String>) params.get("domains");
    this.definition = String.format(this.definition,
        queryStatementUtil.getOpenBiddingNetCpmQueryStatement(domains));
    return super.toSelect();
  }
}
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

@Component(BeanName.OPEN_BIDDING_METRIC_NET_REVENUE)
@Scope(PROTOTYPE)
public class NetRevenueMetric extends Metric {

  @Autowired
  private QueryStatementUtil queryStatementUtil;

  public NetRevenueMetric() {
    this.definition = "SUM(%s) / " + ONE_MILLION;
    this.column = "revenue";
    this.label = "netRevenue";
  }

  @Override
  public String toSelect(Map<String, Object> params) {
    List<String> domains = (List<String>) params.get("domains");
    this.definition = String.format(this.definition,
        queryStatementUtil.getOpenBiddingNetCpmQueryStatement(domains));
    return super.toSelect();
  }

  public NetRevenueMetric withSuffix(String suffix) {
    this.label = this.label + suffix;
    return this;
  }
} 
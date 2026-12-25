package com.ads.analytics.model.metric.openbidding;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.OPEN_BIDDING_METRIC_NET_CPM)
@Scope(PROTOTYPE)
public class NetCpmMetric extends Metric {

  private static final String SUFFIX = "_forNetCpm";

  @Autowired
  private ApplicationContext applicationContext;

  public NetCpmMetric() {
    this.definition = "(SUM(revenue)/1000)/SUM(impressions)";
    this.column = "cpm";
    this.label = "netCpm";
  }

  @Override
  public String toSelect(Map<String, Object> params) {
    ImpressionsMetric impressionsMetric = applicationContext.getBean(
        ImpressionsMetric.class);
    NetRevenueMetric netRevenueMetric = applicationContext.getBean(NetRevenueMetric.class);
    String impressionsSelect = impressionsMetric.withSuffix(SUFFIX).toSelect();
    String revenueSelect = netRevenueMetric.withSuffix(SUFFIX).toSelect(params);
    return impressionsSelect + ", " + revenueSelect;
  }

}
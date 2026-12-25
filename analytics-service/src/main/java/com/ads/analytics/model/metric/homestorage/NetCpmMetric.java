package com.ads.analytics.model.metric.homestorage;

import static com.ads.analytics.constant.BeanName.PROTOTYPE;

import com.ads.analytics.constant.BeanName;
import com.ads.analytics.model.metric.Metric;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component(BeanName.HOME_STORAGE_METRIC_NET_CPM)
@Scope(PROTOTYPE)
public class NetCpmMetric extends Metric {

  public NetCpmMetric() {
    this.definition = "netCpm";
    this.column = "netCpm";
    this.label = "netCpm";
  }

}
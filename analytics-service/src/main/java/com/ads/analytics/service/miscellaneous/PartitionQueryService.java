package com.ads.analytics.service.miscellaneous;

import com.ads.analytics.constant.Event;
import com.ads.analytics.constant.GlueTable;
import com.ads.analytics.service.util.AthenaQueryService;
import com.ads.analytics.util.PartitionQueryUtil;
import java.time.LocalDate;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PartitionQueryService {

  public final AthenaQueryService athenaQueryService;

  public PartitionQueryService(AthenaQueryService athenaQueryService) {
    this.athenaQueryService = athenaQueryService;
  }

  public void queryBidWonPartitions(List<String> domains, LocalDate dateFrom, LocalDate dateTo) {
    List<String> events = List.of(Event.BID_WON);
    String sql = PartitionQueryUtil.getStatementForEventAndDomainForEventLogs(
        GlueTable.QUERY_BID_WON,
        domains, events, dateFrom, dateTo);
    athenaQueryService.startQuery(sql, false, 0);
  }

  public void queryPageViewPartitions(List<String> domains, LocalDate dateFrom, LocalDate dateTo) {
    List<String> events = List.of(Event.PAGE_VIEW);
    String sql = PartitionQueryUtil.getStatementForEventAndDomainForEventLogs(
        GlueTable.QUERY_PAGE_VIEW,
        domains, events, dateFrom, dateTo);
    athenaQueryService.startQuery(sql, false, 0);
  }

  public void queryAuctionEndPartitions(List<String> domains, LocalDate dateFrom,
      LocalDate dateTo) {
    List<String> events = List.of(Event.AUCTION_END);
    String sql = PartitionQueryUtil.getStatementForEventAndDomainForEventLogs(
        GlueTable.QUERY_AUCTION_END,
        domains, events, dateFrom, dateTo);
    athenaQueryService.startQuery(sql, false, 0);
  }
}
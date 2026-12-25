package com.ads.analytics.service.impl;

import static com.ads.analytics.constant.GenericConstants.PREBID_INSIGHTS_REPORTING;

import com.ads.analytics.constant.Number;
import com.ads.analytics.constant.ReportType;
import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.Filter;
import com.ads.analytics.dto.QueryParams;
import com.ads.analytics.dto.ReportFetchResult;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.model.dimension.adx.DomainDimension;
import com.ads.analytics.model.metric.prebid.ImpressionsMetric;
import com.ads.analytics.model.metric.prebidinsights.AdRequestMetric;
import com.ads.analytics.model.metric.prebidinsights.AvgTimeToRespond;
import com.ads.analytics.model.metric.prebidinsights.BidDensityMetric;
import com.ads.analytics.model.metric.prebidinsights.BidRateMetric;
import com.ads.analytics.model.metric.prebidinsights.BidRequestMetric;
import com.ads.analytics.model.metric.prebidinsights.BidResponseMetric;
import com.ads.analytics.model.metric.prebidinsights.ExtrapolatedAdRequestMetric;
import com.ads.analytics.model.metric.prebidinsights.P90TimeToRespond;
import com.ads.analytics.model.metric.prebidinsights.P95TimeToRespond;
import com.ads.analytics.model.metric.prebidinsights.P99TimeToRespond;
import com.ads.analytics.model.metric.prebidinsights.UserIdSentMetric;
import com.ads.analytics.model.metric.prebidinsights.WinRateMetric;
import com.ads.analytics.model.metric.prebidinsights.ZerothAdRequestMetric;
import com.ads.analytics.service.IReportingService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.impl.prebidinsights.AdRequestService;
import com.ads.analytics.service.impl.prebidinsights.BidderRequestsService;
import com.ads.analytics.service.impl.prebidinsights.BidsReceivedService;
import com.ads.analytics.service.impl.prebidinsights.ImpressionService;
import com.ads.analytics.service.impl.prebidinsights.UserIdService;
import com.ads.analytics.service.util.AthenaQueryService;
import com.ads.analytics.service.util.AthenaTypedResult;
import com.ads.analytics.service.util.MultiTableJoinService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Slf4j
@Service(PREBID_INSIGHTS_REPORTING)
public class PrebidInsightsReportingService implements IReportingService {

  private final AthenaQueryService athenaQueryManagerService;
  private final ApplicationContext applicationContext;

  private final BidderRequestsService bidderRequestsService;
  private final BidsReceivedService bidsReceivedService;
  private final AdRequestService adRequestService;
  private final UserIdService userIdService;
  private final ImpressionService impressionService;
  private final MultiTableJoinService multiTableJoinService;

  private final AdRequestMetric adRequestMetric;
  private final ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric;
  private final ZerothAdRequestMetric zerothAdRequestMetric;
  private final BidDensityMetric bidDensityMetric;
  private final BidRateMetric bidRateMetric;
  private final BidRequestMetric bidRequestMetric;
  private final BidResponseMetric bidResponseMetric;
  private final WinRateMetric winRateMetric;
  private final ImpressionsMetric impressionsMetric;
  private final UserIdSentMetric userIdSentMetric;
  private final AvgTimeToRespond avgTimeToRespond;
  private final P99TimeToRespond p99TimeToRespond;
  private final P95TimeToRespond p95TimeToRespond;
  private final P90TimeToRespond p90TimeToRespond;

  public PrebidInsightsReportingService(AthenaQueryService athenaQueryManagerService,
      ApplicationContext applicationContext, BidderRequestsService bidderRequestsService,
      BidsReceivedService bidsReceivedService, AdRequestService adRequestService,
      UserIdService userIdService, ImpressionService impressionService,
      MultiTableJoinService multiTableJoinService,
      ExtrapolatedAdRequestMetric extrapolatedAdRequestMetric,
      ZerothAdRequestMetric zerothAdRequestMetric, BidDensityMetric bidDensityMetric,
      BidRateMetric bidRateMetric, BidResponseMetric bidResponseMetric,
      BidRequestMetric bidRequestMetric, WinRateMetric winRateMetric,
      AdRequestMetric adRequestMetric, ImpressionsMetric impressionsMetric,
      UserIdSentMetric userIdSentMetric, AvgTimeToRespond avgTimeToRespond,
      P99TimeToRespond p99TimeToRespond, P95TimeToRespond p95TimeToRespond,
      P90TimeToRespond p90TimeToRespond) {
    this.athenaQueryManagerService = athenaQueryManagerService;
    this.applicationContext = applicationContext;
    this.bidderRequestsService = bidderRequestsService;
    this.bidsReceivedService = bidsReceivedService;
    this.adRequestService = adRequestService;
    this.userIdService = userIdService;
    this.impressionService = impressionService;
    this.multiTableJoinService = multiTableJoinService;
    this.extrapolatedAdRequestMetric = extrapolatedAdRequestMetric;
    this.zerothAdRequestMetric = zerothAdRequestMetric;
    this.bidDensityMetric = bidDensityMetric;
    this.bidRateMetric = bidRateMetric;
    this.bidResponseMetric = bidResponseMetric;
    this.bidRequestMetric = bidRequestMetric;
    this.winRateMetric = winRateMetric;
    this.adRequestMetric = adRequestMetric;
    this.impressionsMetric = impressionsMetric;
    this.userIdSentMetric = userIdSentMetric;
    this.avgTimeToRespond = avgTimeToRespond;
    this.p99TimeToRespond = p99TimeToRespond;
    this.p95TimeToRespond = p95TimeToRespond;
    this.p90TimeToRespond = p90TimeToRespond;
  }

  @Override
  public String getQueryStatement(List<String> domains, Date dateFrom, Date dateTo,
      List<Date> dates, List<String> dimensions, List<String> metrics, List<Filter> filters) {
    // TODO: check if we can use `dates`
    List<String> tables = new ArrayList<>();
    List<String> labelOnlyMetrics = new ArrayList<>();
    List<String> cteQueries = new ArrayList<>();

    if (isBidRequestNeeded(metrics)) {
      cteQueries.add(bidderRequestsService.getCteQueryStatement(domains, dateFrom, dateTo,
          dimensions, List.of(bidRequestMetric.getLabel()), filters));
      tables.add(BidderRequestsService.BIDDER_REQUESTS_TABLE);
      labelOnlyMetrics.add(bidRequestMetric.getLabel());
    }
    if (isAuctionEndNeeded(metrics)) {
      cteQueries.add(adRequestService.getCteQueryStatement(domains, dateFrom, dateTo, dimensions,
          List.of(adRequestMetric.getLabel(), zerothAdRequestMetric.getLabel(),
              extrapolatedAdRequestMetric.getLabel()), filters));
      tables.add(AdRequestService.AD_REQUEST_TABLE);
      labelOnlyMetrics.add(adRequestMetric.getLabel());
      labelOnlyMetrics.add(extrapolatedAdRequestMetric.getLabel());
      labelOnlyMetrics.add(zerothAdRequestMetric.getLabel());
    }
    if (!getBidResponseRelatedMetrics(metrics).isEmpty()) {
      cteQueries.add(bidsReceivedService.getCteQueryStatement(domains, dateFrom, dateTo, dimensions,
          getBidResponseRelatedMetrics(metrics), filters));
      tables.add(BidsReceivedService.BID_RECEIVED_TABLE);
      labelOnlyMetrics.addAll(getBidResponseRelatedMetrics(metrics));
    }
    if (isBidWonNeeded(metrics)) {
      String stmt = impressionService.getCteQueryStatement(domains, dateFrom, dateTo, dimensions,
          List.of(impressionsMetric.getLabel()), filters);
      cteQueries.add(String.format("%s AS (%s)", ImpressionService.IMPRESSIONS_AUCTION_END, stmt));
      tables.add(ImpressionService.IMPRESSIONS_AUCTION_END);
      labelOnlyMetrics.add(impressionsMetric.getLabel());
    }
    if (isUserIdNeeded(metrics)) {
      //TODO: handle exceptions
      cteQueries.add(userIdService.getCteQueryStatement(domains, dateFrom, dateTo, dimensions,
          List.of(userIdSentMetric.getLabel()), filters));
      tables.add(UserIdService.USER_ID_SENT_TABLE);
      labelOnlyMetrics.add(userIdSentMetric.getLabel());
    }

    String joinStatement = multiTableJoinService.generateMultiTableJoinQuery(tables, dimensions,
        metrics, ReportType.PREBID_INSIGHTS, labelOnlyMetrics);

    String withClause = "";
    if (!cteQueries.isEmpty()) {
      withClause = "WITH " + String.join(", ", cteQueries);
    }
    return withClause + "\n" + joinStatement;
  }

  @Override
  public ReportFetchResult fetchReport(List<WrapperDto> domains, QueryParams queryParams) {
    String statement = getFetchStatement(domains, queryParams);

    // Cache for 8 hours (480 minutes)
    AthenaTypedResult<AnalyticsRowDto> athenaResult = athenaQueryManagerService.executeQuery(
        statement, true, Number.FOUR * Number.TWO * Number.SIX * Number.TEN, AnalyticsRowDto::new);
    return new ReportFetchResult(athenaResult.rows(), athenaResult.queryExecutionId());
  }

  /**
   * SQL for this report (extracted from {@link #fetchReport}); used by the serverless UNLOAD path.
   */
  public String getFetchStatement(List<WrapperDto> domains, QueryParams queryParams) {
    List<Filter> clonedFilters = queryParams.getFilters().stream()
        .map(Filter::clone)
        .toList();

    return getQueryStatement(WrapperService.getHostsFromWrapper(domains),
        queryParams.getDateFrom(), queryParams.getDateTo(), queryParams.getDates(),
        queryParams.getDimensions(), queryParams.getMetrics(),
        fixDomainFilter(clonedFilters, domains));
  }

  private boolean isBidRequestNeeded(List<String> metrics) {
    return metrics.contains(bidRequestMetric.getLabel()) || metrics.contains(
        bidRateMetric.getLabel()) || metrics.contains(winRateMetric.getLabel());
  }

  private List<String> getBidResponseRelatedMetrics(List<String> metrics) {
    List<String> cteMetrics = new ArrayList<>();
    if (metrics.contains(bidResponseMetric.getLabel()) || metrics.contains(bidRateMetric.getLabel())
        || metrics.contains(bidDensityMetric.getLabel())) {
      cteMetrics.add(bidResponseMetric.getLabel());
    }
    if (metrics.contains(avgTimeToRespond.getLabel())) {
      cteMetrics.add(avgTimeToRespond.getLabel());
    }
    if (metrics.contains(p99TimeToRespond.getLabel())) {
      cteMetrics.add(p99TimeToRespond.getLabel());
    }
    if (metrics.contains(p95TimeToRespond.getLabel())) {
      cteMetrics.add(p95TimeToRespond.getLabel());
    }
    if (metrics.contains(p90TimeToRespond.getLabel())) {
      cteMetrics.add(p90TimeToRespond.getLabel());
    }
    if ((metrics.contains(impressionsMetric.getLabel()) || metrics.contains(
        winRateMetric.getLabel())) && cteMetrics.isEmpty()) {
      cteMetrics.add(bidResponseMetric.getLabel());
    }
    return cteMetrics;
  }

  private boolean isAuctionEndNeeded(List<String> metrics) {
    return metrics.contains(adRequestMetric.getLabel()) || metrics.contains(
        extrapolatedAdRequestMetric.getLabel()) || metrics.contains(bidDensityMetric.getLabel())
        || metrics.contains(zerothAdRequestMetric.getLabel());
  }

  private boolean isUserIdNeeded(List<String> metrics) {
    return metrics.contains(userIdSentMetric.getLabel());
  }

  private boolean isBidWonNeeded(List<String> metrics) {
    return metrics.contains(winRateMetric.getLabel()) || metrics.contains(
        impressionsMetric.getLabel());
  }

  private List<Filter> fixDomainFilter(List<Filter> filters, List<WrapperDto> domains) {
    for (Filter filter : filters) {
      if (filter.getDimension()
          .equals(applicationContext.getBean(DomainDimension.class).getLabel())) {
        List<WrapperDto> wrappersForFilter = new ArrayList<>();
        for (String displayName : filter.getSelectFromList()) {
          List<WrapperDto> dto = domains.stream()
              .filter(wrapperDto -> wrapperDto.getDisplayName().equals(displayName)).toList();
          if (!dto.isEmpty()) {
            wrappersForFilter.add(dto.getFirst());
          }
        }
        filter.setSelectFromList(WrapperService.getHostsFromWrapper(wrappersForFilter));
      }
    }
    return filters;
  }
}
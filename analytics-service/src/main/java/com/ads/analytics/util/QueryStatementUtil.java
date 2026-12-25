package com.ads.analytics.util;

import static com.ads.analytics.constant.GenericConstants.ADX_BIDDER_CODE;
import static com.ads.analytics.constant.GenericConstants.APS_BIDDER_CODE;
import static com.ads.analytics.constant.GenericConstants.OPEN_BIDDING_BIDDER_CODE;

import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.WrapperBidderOwnership;
import com.ads.analytics.service.WrapperBidderOwnershipService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.revenueshare.RevenueShareService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class QueryStatementUtil {

  private final float MAX_PERCENT = 100.0f;

  private final ObjectProvider<RevenueShareService> requestScopedProvider;
  private final RevenueShareService defaultRevenueShareService;
  private final WrapperBidderOwnershipService ownershipService;
  private final WrapperService wrapperService;

  public QueryStatementUtil(ObjectProvider<RevenueShareService> requestScopedProvider,
      RevenueShareService defaultRevenueShareService,
      WrapperBidderOwnershipService ownershipService, WrapperService wrapperService) {
    this.requestScopedProvider = requestScopedProvider;
    this.defaultRevenueShareService = defaultRevenueShareService;
    this.ownershipService = ownershipService;
    this.wrapperService = wrapperService;
  }

  private RevenueShareService getRevenueShareService() {
    RevenueShareService requestScoped = requestScopedProvider.getIfAvailable();
    return (requestScoped != null) ? requestScoped : defaultRevenueShareService;
  }

  public String getAdxNetCpmQueryStatement(List<String> domains) {
    Map<String, Map<String, Float>> revShare = getRevenueShareService().getEffectiveRevenueShare(
        domains);
    try {
      StringBuilder query = new StringBuilder("CASE ");
      StringBuilder when = new StringBuilder();
      for (String domain : domains) {
        float share = revShare.get(domain).getOrDefault(ADX_BIDDER_CODE, 0.0f);
        when.append(String.format(" WHEN wrapId='%s' THEN %s*revenue ", domain,
            (MAX_PERCENT - share) / MAX_PERCENT));
      }
      query.append(when).append(" ELSE revenue END ");
      return query.toString();
    } catch (Exception e) {
      log.error("Could not create the adx net cpm query statement, exception={}",
          ExceptionUtils.getStackTrace(e));
      throw new RuntimeException();
    }
  }

  public String getGamOwnershipQueryStatement(List<String> domains, String bidderCode) {
    List<WrapperBidderOwnership> ownerships = ownershipService.getByBidderCode(bidderCode);
    Map<String, Boolean> ownershipByWrapId = ownerships.stream()
        .collect(Collectors.toMap(
            WrapperBidderOwnership::getWrapId,
            o -> Boolean.TRUE.equals(o.getIsPlatformOwner()),
            (a, b) -> a));
    try {
      StringBuilder query = new StringBuilder("CASE ");
      StringBuilder when = new StringBuilder();
      for (String domain : domains) {
        boolean isPlatformOwner = ownershipByWrapId.getOrDefault(domain, Boolean.TRUE);
        String label = isPlatformOwner ? "Platform" : "Publisher";
        when.append(String.format(" WHEN wrapId='%s' THEN '%s' ", domain, label));
      }
      query.append(when).append(" ELSE 'Publisher' END ");
      return query.toString();
    } catch (Exception e) {
      log.error("Could not create the adx ownership query statement, exception={}",
          ExceptionUtils.getStackTrace(e));
      throw new RuntimeException();
    }
  }

  public String getApsNetCpmQueryStatement(List<String> domains) {
    Map<String, Map<String, Float>> revShare = getRevenueShareService().getEffectiveRevenueShare(
        domains);
    try {
      StringBuilder query = new StringBuilder("CASE ");
      StringBuilder when = new StringBuilder();
      for (String domain : domains) {
        float share = revShare.get(domain).getOrDefault(APS_BIDDER_CODE, 0.0f);
        when.append(String.format(" WHEN wrapId='%s' THEN %s*revenue ", domain,
            (MAX_PERCENT - share) / MAX_PERCENT));
      }
      query.append(when).append(" ELSE revenue END ");
      return query.toString();
    } catch (Exception e) {
      log.error("Could not create the aps net cpm query statement, exception={}",
          ExceptionUtils.getStackTrace(e));
      throw new RuntimeException();
    }
  }

  public String getOpenBiddingNetCpmQueryStatement(List<String> domains) {
    Map<String, Map<String, Float>> revShare = getRevenueShareService().getEffectiveRevenueShare(
        domains);
    try {
      StringBuilder query = new StringBuilder("CASE ");
      StringBuilder when = new StringBuilder();
      for (String domain : domains) {
        float share = revShare.get(domain).getOrDefault(OPEN_BIDDING_BIDDER_CODE, 0.0f);
        when.append(String.format(" WHEN wrapId='%s' THEN %s*revenue ", domain,
            (MAX_PERCENT - share) / MAX_PERCENT));
      }
      query.append(when).append(" ELSE revenue END ");
      return query.toString();
    } catch (Exception e) {
      log.error("Could not create the open bidding net cpm query statement, exception={}",
          ExceptionUtils.getStackTrace(e));
      throw new RuntimeException();
    }
  }

  public String getDomainAliasQueryStatement() {
    StringBuilder query = new StringBuilder("CASE ");
    StringBuilder when = new StringBuilder();
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    for (WrapperDto wrapper : wrappers) {
      String displayName = wrapper.getDisplayName();
      for (UrlConfig urls : wrapper.getUrls()) {
        String hostName = urls.getHost();
        when.append(String.format(" WHEN domain='%s' THEN '%s' ", hostName, displayName));
      }
    }

    query.append(when).append(" ELSE domain END ");
    return query.toString();
  }

}
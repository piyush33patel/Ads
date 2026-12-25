package com.ads.analytics.service.pipeline.handlers;

import com.ads.analytics.dto.AnalyticsRowDto;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.WrapperBidderOwnership;
import com.ads.analytics.service.WrapperBidderOwnershipService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.pipeline.DataProcessingContext;
import com.ads.analytics.service.pipeline.DataProcessingHandler;
import com.ads.analytics.util.DateUtil;
import com.ads.analytics.util.GenericUtil;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PaymentsInclusionHandler implements DataProcessingHandler {

  private final WrapperBidderOwnershipService wrapperBidderOwnershipService;
  private Map<String, Map<String, Boolean>> platformOwnershipMap;

  public PaymentsInclusionHandler(WrapperBidderOwnershipService wrapperBidderOwnershipService) {
    this.wrapperBidderOwnershipService = wrapperBidderOwnershipService;
  }

  @Override
  public void handle(DataProcessingContext context) {
    createOwnershipMap(wrapperBidderOwnershipService.getAll());
    List<AnalyticsRowDto> platformOnlyRows = resolveInclusion(context.getRows(),
        context.getDomainsPermitted());
    log.debug("platformOnlyRows={} and originalRows={}", platformOnlyRows.size(),
        context.getRows().size());

    List<String> domains = WrapperService.getDisplayNamesFromWrapper(
        context.getDomainsPermitted());
    List<String> months = monthsBetween(context.getQueryParams().getDateFrom(),
        context.getQueryParams().getDateTo());

    List<AnalyticsRowDto> mergedRows = mergeDomains(platformOnlyRows, domains, months);
    context.setRows(mergedRows);
    log.info("Final row count={}", mergedRows.size());
  }

  private List<String> monthsBetween(Date dateFrom, Date dateTo) {
    List<String> months = new ArrayList<>();
    if (dateFrom == null || dateTo == null) {
      return months;
    }

    YearMonth start = YearMonth.from(DateUtil.toLocalDate(dateFrom));
    YearMonth end = YearMonth.from(DateUtil.toLocalDate(dateTo));
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
    for (YearMonth month = start; !month.isAfter(end); month = month.plusMonths(1)) {
      months.add(month.format(formatter));
    }
    return months;
  }

  private void createOwnershipMap(List<WrapperBidderOwnership> ownerships) {
    platformOwnershipMap = new HashMap<>();
    for (WrapperBidderOwnership ownership : ownerships) {
      String wrapId = ownership.getWrapId();
      String bidder = ownership.getBidderCode();
      if (!platformOwnershipMap.containsKey(wrapId)) {
        platformOwnershipMap.put(wrapId, new HashMap<>());
      }
      platformOwnershipMap.get(wrapId).put(bidder, ownership.getIsPlatformOwner());
    }
  }

  private List<AnalyticsRowDto> resolveInclusion(List<AnalyticsRowDto> rows,
      List<WrapperDto> wrapperDtos) {
    log.debug("Resolving inclusions for {} rows", rows.size());

    List<AnalyticsRowDto> resolvedRows = new ArrayList<>();
    int includedCount = 0;
    int excludedCount = 0;

    // Build a domain -> wrapId lookup once instead of re-streaming wrapperDtos per row.
    Map<String, String> wrapIdByDomain = new HashMap<>();
    for (WrapperDto wrapperDto : wrapperDtos) {
      wrapIdByDomain.putIfAbsent(wrapperDto.getDisplayName(), wrapperDto.getWrapperId());
    }

    for (AnalyticsRowDto row : rows) {
      String wrapId = wrapIdByDomain.get(row.getDomain());
      String bidderCode = row.getBidderCode();

      if (isPlatformOwned(wrapId, bidderCode)) {
        resolvedRows.add(row);
        includedCount++;
        log.debug("Including row: domain={}, bidder={}, wrapId={}", row.getDomain(), bidderCode,
            wrapId);
      } else {
        excludedCount++;
        log.debug("Excluding row: domain={}, bidder={}, wrapId={}", row.getDomain(), bidderCode,
            wrapId);
      }
    }

    log.info("Inclusion resolution completed: {} included, {} excluded", includedCount,
        excludedCount);
    return resolvedRows;
  }

  private List<AnalyticsRowDto> mergeDomains(List<AnalyticsRowDto> rows, List<String> domains,
      List<String> months) {
    log.debug("Merging {} rows by domain and month", rows.size());

    Map<String, AnalyticsRowDto> map = new HashMap<>();

    // Seed every permitted domain/month with zero net revenue so domains without any
    // Platform-owned revenue still appear in the report instead of being dropped.
    for (String domain : domains) {
      for (String month : months) {
        String key = String.format("%s::%s", domain, month);
        AnalyticsRowDto zeroDto = new AnalyticsRowDto();
        zeroDto.setDomain(domain);
        zeroDto.setMonth(month);
        zeroDto.setNetRevenue(0.0);
        map.put(key, zeroDto);
      }
    }

    for (AnalyticsRowDto row : rows) {
      String domain = row.getDomain(), month = row.getMonth();
      String key = String.format("%s::%s", domain, month);

      AnalyticsRowDto newDto = new AnalyticsRowDto();
      newDto.setDomain(domain);
      newDto.setMonth(month);
      newDto.setNetRevenue(row.getNetRevenue() != null ? row.getNetRevenue() : 0.0);

      if (map.containsKey(key)) {
        map.put(key, GenericUtil.add(map.get(key), newDto));
      } else {
        map.put(key, newDto);
      }
    }

    List<AnalyticsRowDto> mergedRows = new ArrayList<>(map.values());
    log.info("{} rows merged into {} unique combinations", rows.size(), mergedRows.size());

    return mergedRows;
  }

  private boolean isPlatformOwned(String wrapId, String bidder) {
    if (platformOwnershipMap.containsKey(wrapId) && platformOwnershipMap.get(wrapId)
        .containsKey(bidder)) {
      boolean isOwned = platformOwnershipMap.get(wrapId).get(bidder);
      log.debug("Publisher owned [wrapId={} bidder={} isPlatformOwned={}]", wrapId, bidder, isOwned);
      return isOwned;
    }

    // we are sure that if publisher is owning it, then it will be in DB
    // for all other cases it is considered to be Platform owned
    log.debug("Platform owned [wrapId={} bidder={}]", wrapId, bidder);
    return true;
  }

}
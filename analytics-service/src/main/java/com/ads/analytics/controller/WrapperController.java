package com.ads.analytics.controller;

import static com.ads.analytics.constant.GenericConstants.BID_LOGS_BUCKET;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.constant.Event;
import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.AccountManagerWrapperMapping;
import com.ads.analytics.service.AccountManagerService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.miscellaneous.PartitionQueryService;
import com.ads.analytics.util.S3Util;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/wrappers")
public class WrapperController {

  private final WrapperService wrapperService;
  private final AccountManagerService accountManagerService;
  private final PartitionQueryService partitionQueryService;
  private final S3Util s3Util;

  public WrapperController(WrapperService wrapperService,
      AccountManagerService accountManagerService,
      PartitionQueryService partitionQueryService, S3Util s3Util) {
    this.wrapperService = wrapperService;
    this.accountManagerService = accountManagerService;
    this.partitionQueryService = partitionQueryService;
    this.s3Util = s3Util;
  }

  @AdminOnly
  @PostMapping
  public ResponseEntity<WrapperDto> createWrapper(@RequestBody WrapperDto wrapperDto) {
    WrapperDto createdWrapper = wrapperService.createWrapper(wrapperDto);
    try {
      triggerPartitionQueries(createdWrapper);
    } catch (Exception e) {
      log.error(
          "Failed to trigger partition queries when creating wrapper with wrapperId={}, error={}",
          createdWrapper.getWrapperId(), ExceptionUtils.getStackTrace(e));
    }
    return ResponseEntity.ok(createdWrapper);
  }

  @AdminOnly
  @GetMapping
  public ResponseEntity<List<WrapperDto>> getAllWrappers() {
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    List<AccountManagerWrapperMapping> managers = accountManagerService.getAllMappings();
    Map<String, List<String>> managersByWrapperId = managers.stream()
        .collect(Collectors.groupingBy(
            AccountManagerWrapperMapping::getWrapperId,
            Collectors.mapping(this::getAccountManagerDisplayName, Collectors.toList())
        ));

    wrappers.forEach(wrapper -> wrapper.setAccountManagers(
        managersByWrapperId.getOrDefault(wrapper.getWrapperId(), List.of())));
    return ResponseEntity.ok(wrappers);
  }

  @AdminOnly
  @GetMapping("/{wrapperId}")
  public ResponseEntity<WrapperDto> getWrapperByWrapperId(@PathVariable String wrapperId) {
    WrapperDto wrapper = wrapperService.getWrapperByWrapperId(wrapperId);
    if (wrapper != null) {
      return ResponseEntity.ok(wrapper);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @AdminOnly
  @PutMapping("/{wrapperId}")
  public ResponseEntity<WrapperDto> updateWrapper(@PathVariable String wrapperId,
      @RequestBody WrapperDto wrapperDto) {
    WrapperDto updatedWrapper = wrapperService.updateWrapper(wrapperId, wrapperDto);
    if (updatedWrapper != null) {
      try {
        triggerPartitionQueries(updatedWrapper);
      } catch (Exception e) {
        log.error(
            "Failed to trigger partition queries when updating wrapper with wrapperId={}, error={}",
            updatedWrapper.getWrapperId(), ExceptionUtils.getStackTrace(e));
      }
      return ResponseEntity.ok(updatedWrapper);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @AdminOnly
  @DeleteMapping("/{wrapperId}")
  public ResponseEntity<Void> deleteWrapperByWrapperId(@PathVariable String wrapperId) {
    wrapperService.deleteWrapperByWrapperId(wrapperId);
    return ResponseEntity.noContent().build();
  }

  @AdminOnly
  @GetMapping("/displayName/{displayName}/urls")
  public ResponseEntity<List<UrlConfig>> getUrlsByDisplayName(@PathVariable String displayName) {
    List<UrlConfig> urls = wrapperService.getUrlsByDisplayName(displayName);
    return ResponseEntity.ok(urls);
  }

  private void triggerPartitionQueries(WrapperDto wrapperDto) {
    List<String> domains = extractDomains(wrapperDto);
    if (domains.isEmpty()) {
      log.warn("Skipping partition queries because no domains found for wrapperId={}",
          wrapperDto.getWrapperId());
      return;
    }
    LocalDate dateTo = LocalDate.now().plusDays(2);
    executePartitionQuery(domains, Event.BID_WON,
        dateFrom -> partitionQueryService.queryBidWonPartitions(domains, dateFrom, dateTo));
    executePartitionQuery(domains, Event.PAGE_VIEW,
        dateFrom -> partitionQueryService.queryPageViewPartitions(domains, dateFrom, dateTo));
    executePartitionQuery(domains, Event.AUCTION_END,
        dateFrom -> partitionQueryService.queryAuctionEndPartitions(domains, dateFrom, dateTo));
  }

  private void executePartitionQuery(List<String> domains, String event,
      Consumer<LocalDate> action) {
    LocalDate dateFrom = resolveEarliestDate(domains, event);
    if (dateFrom == null) {
      log.warn(
          "No earliest date found in S3 for event={} and domains={}. Skipping partition query.",
          event, domains);
      return;
    }
    action.accept(dateFrom);
  }

  private LocalDate resolveEarliestDate(List<String> domains, String event) {
    return domains.stream()
        .map(domain -> s3Util.getEarliestDate(BID_LOGS_BUCKET, buildPrefix(event, domain)))
        .filter(Objects::nonNull)
        .min(LocalDate::compareTo)
        .orElse(null);
  }

  private String buildPrefix(String event, String domain) {
    return "logs/event=" + event + "/domain=" + domain + "/";
  }

  private List<String> extractDomains(WrapperDto wrapperDto) {
    if (wrapperDto.getUrls() == null) {
      return List.of();
    }
    return wrapperDto.getUrls().stream()
        .map(UrlConfig::getHost)
        .filter(Objects::nonNull)
        .map(String::trim)
        .filter(host -> !host.isEmpty())
        .distinct()
        .collect(Collectors.toList());
  }

  private String getAccountManagerDisplayName(AccountManagerWrapperMapping manager) {
    return manager.getName() == null || manager.getName().isBlank()
        ? manager.getEmail()
        : manager.getName();
  }
}
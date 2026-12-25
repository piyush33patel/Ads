package com.ads.analytics.service;

import com.ads.analytics.constant.CountryConstant;
import com.ads.analytics.model.dimension.prebid.BidderCodeDimension;
import com.ads.analytics.model.dimension.prebid.BrowserCategoryDimension;
import com.ads.analytics.model.dimension.prebid.CountryDimension;
import com.ads.analytics.model.dimension.prebid.DeviceCategoryDimension;
import com.ads.analytics.model.dimension.prebid.DomainDimension;
import com.ads.analytics.model.dimension.prebid.MediaTypeDimension;
import com.ads.analytics.model.dimension.prebid.OperatingSystemDimension;
import com.ads.analytics.service.revenueshare.BidderS3Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SelectOptionService {

  private final BidderCodeDimension bidderCodeDimension;
  private final BrowserCategoryDimension browserCategoryDimension;
  private final CountryDimension countryDimension;
  private final DeviceCategoryDimension deviceCategoryDimension;
  private final DomainDimension domainDimension;
  private final MediaTypeDimension mediaTypeDimension;
  private final OperatingSystemDimension operatingSystemDimension;
  private final BidderS3Service bidderS3Service;

  @Getter
  private final Map<String, List<Map<String, String>>> options = new HashMap<>();

  public SelectOptionService(BidderCodeDimension bidderCodeDimension,
      BrowserCategoryDimension browserCategoryDimension, CountryDimension countryDimension,
      DeviceCategoryDimension deviceCategoryDimension, DomainDimension domainDimension,
      MediaTypeDimension mediaTypeDimension,
      OperatingSystemDimension operatingSystemDimension,
      BidderS3Service bidderS3Service) {
    this.bidderCodeDimension = bidderCodeDimension;
    this.browserCategoryDimension = browserCategoryDimension;
    this.countryDimension = countryDimension;
    this.deviceCategoryDimension = deviceCategoryDimension;
    this.domainDimension = domainDimension;
    this.mediaTypeDimension = mediaTypeDimension;
    this.operatingSystemDimension = operatingSystemDimension;
    this.bidderS3Service = bidderS3Service;
  }

  public SelectOptionService init() {
    options.put(bidderCodeDimension.getLabel(), getBidders());
    options.put(browserCategoryDimension.getLabel(), getBrowserCategory());
    options.put(countryDimension.getLabel(), getCountry());
    options.put(deviceCategoryDimension.getLabel(), getDeviceCategory());
    options.put(domainDimension.getLabel(), new ArrayList<>());
    options.put(mediaTypeDimension.getLabel(), getMediaType());
    options.put(operatingSystemDimension.getLabel(), getOperatingSystem());
    return this;
  }

  public SelectOptionService init(List<String> domainLabels) {
    this.init();
    options.put(domainDimension.getLabel(), getDomain(domainLabels));
    return this;
  }

  private List<Map<String, String>> getBidders() {
    return bidderS3Service.getBidders().stream()
        .map(
            bidder -> {
              Map<String, String> map = new HashMap<>();
              map.put("label", bidder);
              map.put("value", bidder);
              return map;
            })
        .collect(Collectors.toList());
  }

  private List<Map<String, String>> getBrowserCategory() {
    Map<String, String> browserMapping = new LinkedHashMap<>();
    browserMapping.put("Google Chrome", "chrome, google");
    browserMapping.put("Safari", "safari");
    browserMapping.put("In-app browser", "facebook");
    browserMapping.put("Firefox", "firefox");
    browserMapping.put("Microsoft Edge", "edge");
    browserMapping.put("Opera", "opera");

    return browserMapping.entrySet().stream()
        .map(
            entry -> {
              Map<String, String> map = new HashMap<>();
              map.put("label", entry.getKey());
              map.put("value", entry.getValue());
              return map;
            })
        .collect(Collectors.toList());
  }

  private List<Map<String, String>> getCountry() {
    return CountryConstant.getCountryCodeToNameMap().entrySet().stream()
        .map(
            entry -> {
              Map<String, String> map = new HashMap<>();
              map.put("label", entry.getValue());
              map.put("value", entry.getKey());
              return map;
            })
        .collect(Collectors.toList());
  }

  private List<Map<String, String>> getDeviceCategory() {
    Map<String, String> deviceMapping = new LinkedHashMap<>();
    deviceMapping.put("Desktop", "desktop");
    deviceMapping.put("Mobile", "mobile");
    deviceMapping.put("Tablet", "tablet");

    return deviceMapping.entrySet().stream()
        .map(
            entry -> {
              Map<String, String> map = new HashMap<>();
              map.put("label", entry.getKey());
              map.put("value", entry.getValue());
              return map;
            })
        .collect(Collectors.toList());
  }

  private List<Map<String, String>> getDomain(List<String> domainLabels) {
    return domainLabels.stream()
        .map(
            domain -> {
              Map<String, String> map = new HashMap<>();
              map.put("label", domain);
              map.put("value", domain);
              return map;
            })
        .collect(Collectors.toList());
  }

  private List<Map<String, String>> getMediaType() {
    return Stream.of("banner", "video", "native")
        .map(
            type -> {
              Map<String, String> map = new HashMap<>();
              map.put("label", type);
              map.put("value", type);
              return map;
            })
        .collect(Collectors.toList());
  }

  private List<Map<String, String>> getOperatingSystem() {
    Map<String, String> android = new HashMap<>();
    android.put("label", "android");
    android.put("value", "Android");
    Map<String, String> ios = new HashMap<>();
    ios.put("label", "Apple iOS");
    ios.put("value", "ios");
    return List.of(android, ios);
  }
}
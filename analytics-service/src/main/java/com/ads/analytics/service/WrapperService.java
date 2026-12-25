package com.ads.analytics.service;

import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.Wrapper;
import com.ads.analytics.event.WrapperIdUpdatedEvent;
import com.ads.analytics.event.WrapperMetadataChangedEvent;
import com.ads.analytics.repository.WrapperRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class WrapperService {

  private final WrapperRepository wrapperRepository;
  private final ApplicationEventPublisher eventPublisher;

  public WrapperService(WrapperRepository wrapperRepository,
      ApplicationEventPublisher eventPublisher) {
    this.wrapperRepository = wrapperRepository;
    this.eventPublisher = eventPublisher;
  }

  @Transactional
  public WrapperDto createWrapper(WrapperDto wrapperDto) {
    Wrapper wrapper = toEntity(wrapperDto);
    Wrapper savedWrapper = wrapperRepository.save(wrapper);
    eventPublisher.publishEvent(new WrapperMetadataChangedEvent(this));
    return toDto(savedWrapper);
  }

  @Transactional(readOnly = true)
  public List<WrapperDto> getAllWrappers() {
    return wrapperRepository.findAll().stream()
        .map(this::toDto)
        .collect(Collectors.toList());
  }

  public List<String> getAllHosts() {
    List<UrlConfig> wrapperUrlConfigs = getAllWrappers().stream()
        .flatMap(wrapper -> wrapper.getUrls().stream())
        .toList();
    return wrapperUrlConfigs.stream().map(UrlConfig::getHost).toList();
  }

  public List<String> getHostsByDomainDisplayName(List<String> domainDisplayNames) {
    List<String> hosts = new ArrayList<>();
    for (WrapperDto wrapper : getAllWrappers()) {
      if (domainDisplayNames.contains(wrapper.getDisplayName())) {
        hosts.addAll(wrapper.getUrls().stream().map(UrlConfig::getHost).toList());
      }
    }
    return hosts;
  }

  public List<String> getWrapperIdsByDomainDisplayName(List<String> domainDisplayNames) {
    List<String> wrapperIds = getAllWrappers().stream()
        .filter(wrapper -> domainDisplayNames.contains(wrapper.getDisplayName()))
        .map(WrapperDto::getWrapperId)
        .toList();
    log.info("Resolved {} wrapper ids by domainDisplayNames={}", wrapperIds.size(),
        domainDisplayNames);
    return wrapperIds;
  }

  public List<String> getWrapperIdsByClients(List<String> clients) {
    List<String> wrapperIds = getAllWrappers().stream()
        .filter(wrapper -> clients.contains(wrapper.getClient()))
        .map(WrapperDto::getWrapperId)
        .toList();
    log.info("Resolved {} wrapper ids by clients={}", wrapperIds.size(), clients);
    return wrapperIds;
  }

  public String getWrapperIdByDomainDisplayName(String domainDisplayName) {
    return getAllWrappers().stream()
        .filter(wrapper -> wrapper.getDisplayName().equals(domainDisplayName))
        .map(WrapperDto::getWrapperId)
        .findFirst()
        .orElse(null);
  }

  @Transactional(readOnly = true)
  public WrapperDto getWrapperByWrapperId(String wrapperId) {
    return wrapperRepository.findByWrapperId(wrapperId)
        .map(this::toDto)
        .orElse(null); // Or throw an exception
  }

  @Transactional(readOnly = true)
  public Wrapper findEntityByWrapperId(String wrapperId) {
    return wrapperRepository.findByWrapperId(wrapperId).orElse(null);
  }

  @Transactional
  public WrapperDto updateWrapper(String wrapperId, WrapperDto wrapperDto) {
    return wrapperRepository.findByWrapperId(wrapperId)
        .map(existingWrapper -> {
          String oldWrapperId = existingWrapper.getWrapperId();
          updateEntityFromDto(existingWrapper, wrapperDto);
          Wrapper updatedWrapper = wrapperRepository.save(existingWrapper);

          if (Objects.nonNull(oldWrapperId) && !oldWrapperId.equals(
              updatedWrapper.getWrapperId())) {
            // Rename: WrapperIdUpdateListener re-keys dependent tables AND already re-syncs the CSV,
            // so we must NOT also publish WrapperMetadataChangedEvent (that would sync twice).
            eventPublisher.publishEvent(
                new WrapperIdUpdatedEvent(this, oldWrapperId, updatedWrapper.getWrapperId()));
          } else {
            // Non-rename edit (displayName / client / URLs) can change the naming columns, so re-sync.
            eventPublisher.publishEvent(new WrapperMetadataChangedEvent(this));
          }

          return toDto(updatedWrapper);
        })
        .orElse(null); // Or throw an exception
  }

  @Transactional
  public void deleteWrapper(Long id) {
    wrapperRepository.deleteById(id);
    eventPublisher.publishEvent(new WrapperMetadataChangedEvent(this));
  }

  @Transactional
  public void deleteWrapperByWrapperId(String wrapperId) {
    wrapperRepository.deleteByWrapperId(wrapperId);
    eventPublisher.publishEvent(new WrapperMetadataChangedEvent(this));
  }

  @Transactional(readOnly = true)
  public List<UrlConfig> getUrlsByDisplayName(String displayName) {
    return wrapperRepository.findByDisplayName(displayName)
        .map(Wrapper::getUrls)
        .orElse(Collections.emptyList());
  }

  public static List<String> getHostsFromWrapper(List<WrapperDto> wrappers) {
    List<String> hosts = new ArrayList<>();
    for (WrapperDto wrapper : wrappers) {
      hosts.addAll(wrapper.getUrls().stream().map(UrlConfig::getHost).toList());
    }
    return hosts;
  }

  public static List<String> getDisplayNamesFromWrapper(List<WrapperDto> wrappers) {
    return wrappers.stream().map(WrapperDto::getDisplayName).toList();
  }

  public static List<String> getWrapperIdsFromWrapper(List<WrapperDto> wrappers) {
    return wrappers.stream().map(WrapperDto::getWrapperId).toList();
  }

  private WrapperDto toDto(Wrapper wrapper) {
    return WrapperDto.builder()
        .id(wrapper.getId())
        .displayName(wrapper.getDisplayName())
        .wrapperId(wrapper.getWrapperId())
        .networkCode(wrapper.getNetworkCode())
        .client(wrapper.getClient())
        .urls(wrapper.getUrls())
        .build();
  }

  private Wrapper toEntity(WrapperDto wrapperDto) {
    Wrapper wrapper = new Wrapper();
    updateEntityFromDto(wrapper, wrapperDto);
    return wrapper;
  }

  private void updateEntityFromDto(Wrapper wrapper, WrapperDto wrapperDto) {
    wrapper.setDisplayName(wrapperDto.getDisplayName());
    wrapper.setWrapperId(wrapperDto.getWrapperId());
    wrapper.setNetworkCode(wrapperDto.getNetworkCode());
    wrapper.setClient(wrapperDto.getClient());
    wrapper.setUrls(wrapperDto.getUrls());
  }
}
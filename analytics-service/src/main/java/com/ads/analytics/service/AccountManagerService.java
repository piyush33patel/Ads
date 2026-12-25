package com.ads.analytics.service;

import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.AccountManagerWrapperMapping;
import com.ads.analytics.event.WrapperMetadataChangedEvent;
import com.ads.analytics.repository.AccountManagerWrapperMappingRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AccountManagerService {

  private final AccountManagerWrapperMappingRepository repository;
  private final WrapperService wrapperService;
  private final ApplicationEventPublisher eventPublisher;

  public AccountManagerService(AccountManagerWrapperMappingRepository repository,
      WrapperService wrapperService, ApplicationEventPublisher eventPublisher) {
    this.repository = repository;
    this.wrapperService = wrapperService;
    this.eventPublisher = eventPublisher;
  }

  public List<AccountManagerWrapperMapping> addMapping(String email, String name,
      List<String> wrapperIds) {
    log.info("Adding account manager wrapper mappings - email={}, wrapperIds={}", email,
        wrapperIds);
    List<AccountManagerWrapperMapping> existingMappings = repository.findByEmail(email);
    List<String> existingWrapperIds = existingMappings.stream()
        .map(AccountManagerWrapperMapping::getWrapperId)
        .toList();

    List<AccountManagerWrapperMapping> newMappings = wrapperIds.stream()
        .filter(wrapperId -> !existingWrapperIds.contains(wrapperId))
        .map(wrapperId -> {
          AccountManagerWrapperMapping mapping = new AccountManagerWrapperMapping();
          mapping.setEmail(email);
          mapping.setName(name);
          mapping.setWrapperId(wrapperId);
          return mapping;
        })
        .collect(Collectors.toList());

    if (newMappings.isEmpty()) {
      log.warn("No new account manager wrapper mappings to save - email={}, existingWrapperIds={}",
          email, existingWrapperIds);
      return newMappings;
    }

    List<AccountManagerWrapperMapping> savedMappings = repository.saveAll(newMappings);
    log.info("Saved {} account manager wrapper mappings - email={}", savedMappings.size(), email);
    eventPublisher.publishEvent(new WrapperMetadataChangedEvent(this));
    return savedMappings;
  }

  public List<AccountManagerWrapperMapping> getAllMappings() {
    List<AccountManagerWrapperMapping> mappings = repository.findAll();
    log.info("Fetched {} account manager wrapper mappings", mappings.size());
    return mappings;
  }

  public void deleteMapping(String email, String wrapperId) {
    log.info("Deleting account manager wrapper mapping - email={}, wrapperId={}", email,
        wrapperId);
    repository.deleteByEmailAndWrapperId(email, wrapperId);
    eventPublisher.publishEvent(new WrapperMetadataChangedEvent(this));
  }

  /**
   * Maps each wrapperId to a single display string for its account manager(s): the manager name, or
   * the email when the name is blank, with multiple managers for one wrapperId collapsed into a
   * comma-separated string. Used both by the account-manager dimension SQL and by the S3
   * revenue-share CSV sync so both resolve account managers identically.
   */
  public Map<String, String> getWrapperIdToManagerNameMap() {
    return repository.findAll().stream()
        .collect(Collectors.toMap(AccountManagerWrapperMapping::getWrapperId, mapping -> {
          String name = mapping.getName();
          return (name != null && !name.isBlank()) ? name : mapping.getEmail();
        }, (existing, replacement) -> existing + ", " + replacement));
  }

  public Map<String, List<String>> getDomainToManagersMappings() {
    List<AccountManagerWrapperMapping> allMappings = repository.findAll();
    Map<String, String> wrapperIdToDisplayName = wrapperService.getAllWrappers().stream()
        .collect(Collectors.toMap(WrapperDto::getWrapperId, WrapperDto::getDisplayName));

    Map<String, List<String>> domainToManagers = new HashMap<>();
    allMappings.forEach(mapping -> {
      String displayName = wrapperIdToDisplayName.get(mapping.getWrapperId());
      if (displayName != null) {
        domainToManagers.computeIfAbsent(displayName, k -> new ArrayList<>())
            .add(mapping.getEmail());
      }
    });
    return domainToManagers;
  }
}

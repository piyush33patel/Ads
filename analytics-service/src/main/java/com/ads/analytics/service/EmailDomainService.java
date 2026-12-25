package com.ads.analytics.service;

import com.ads.analytics.dto.WrapperDto;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class EmailDomainService {

  private final EmailWrapperService emailWrapperService;
  private final WrapperService wrapperService;

  public EmailDomainService(EmailWrapperService emailWrapperService,
      WrapperService wrapperService) {
    this.emailWrapperService = emailWrapperService;
    this.wrapperService = wrapperService;
  }

  public List<String> getDomainsByEmail(String email) {
    List<String> wrapperIds = emailWrapperService.getWrapperIdsByEmail(email);
    List<WrapperDto> allWrappers = wrapperService.getAllWrappers();
    return allWrappers.stream()
        .filter(wrapper -> wrapperIds.contains(wrapper.getWrapperId()))
        .map(WrapperDto::getDisplayName).toList();
  }

  public List<WrapperDto> getWrapperByEmail(String email) {
    List<String> wrapperIds = emailWrapperService.getWrapperIdsByEmail(email);
    List<WrapperDto> allWrappers = wrapperService.getAllWrappers();
    return allWrappers.stream()
        .filter(wrapper -> wrapperIds.contains(wrapper.getWrapperId())).toList();
  }

  public List<String> getAllDistinctEmails() {
    return emailWrapperService.getAllDistinctEmails();
  }

  public Map<String, List<String>> getAllEmailDomainMappings() {
    Map<String, List<String>> emailToWrapperIds = emailWrapperService.getAllEmailWrapperMappings();
    List<WrapperDto> allWrappers = wrapperService.getAllWrappers();
    Map<String, String> wrapperIdToDisplayName = allWrappers.stream()
        .collect(Collectors.toMap(WrapperDto::getWrapperId, WrapperDto::getDisplayName));

    return emailToWrapperIds.entrySet().stream()
        .collect(Collectors.toMap(
            Map.Entry::getKey,
            entry -> entry.getValue().stream()
                .map(wrapperIdToDisplayName::get)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList())
        ));
  }

  public Map<String, List<String>> getDomainToEmailsMappings() {
    Map<String, List<String>> emailToWrapperIds = emailWrapperService.getAllEmailWrapperMappings();
    List<WrapperDto> allWrappers = wrapperService.getAllWrappers();
    Map<String, String> wrapperIdToDisplayName = allWrappers.stream()
        .collect(Collectors.toMap(WrapperDto::getWrapperId, WrapperDto::getDisplayName));

    // Create a map to accumulate emails for each domain
    Map<String, List<String>> domainToEmails = new java.util.HashMap<>();
    
    emailToWrapperIds.forEach((email, wrapperIds) -> {
      wrapperIds.stream()
          .map(wrapperIdToDisplayName::get)
          .filter(java.util.Objects::nonNull)
          .forEach(displayName -> {
            domainToEmails.computeIfAbsent(displayName, k -> new java.util.ArrayList<>())
                .add(email);
          });
    });
    
    return domainToEmails;
  }
}
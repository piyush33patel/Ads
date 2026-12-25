package com.ads.analytics.service;

import com.ads.analytics.entity.EmailWrapperMapping;
import com.ads.analytics.repository.EmailWrapperMappingRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class EmailWrapperService {

  private final EmailWrapperMappingRepository repository;

  public EmailWrapperService(EmailWrapperMappingRepository repository) {
    this.repository = repository;
  }

  public List<EmailWrapperMapping> addMapping(String email, List<String> wrapperIds) {
    List<EmailWrapperMapping> existingMappings = repository.findByEmail(email);
    List<String> existingWrapperIds = existingMappings.stream()
        .map(EmailWrapperMapping::getWrapperId)
        .toList();
    List<EmailWrapperMapping> newMappings = wrapperIds.stream()
        .filter(wrapperId -> !existingWrapperIds.contains(wrapperId))
        .map(wrapperId -> {
          EmailWrapperMapping emailWrapperMapping = new EmailWrapperMapping();
          emailWrapperMapping.setEmail(email);
          emailWrapperMapping.setWrapperId(wrapperId);
          return emailWrapperMapping;
        })
        .collect(Collectors.toList());
    return repository.saveAll(newMappings);
  }

  public void deleteMapping(String email, String wrapperId) {
    repository.deleteByEmailAndWrapperId(email, wrapperId);
  }

  public List<String> getWrapperIdsByEmail(String email) {
    return repository.findByEmail(email).stream()
        .map(EmailWrapperMapping::getWrapperId)
        .collect(Collectors.toList());
  }

  public List<String> getAllDistinctEmails() {
    return repository.findDistinctEmails();
  }

  public Map<String, List<String>> getAllEmailWrapperMappings() {
    return repository.findAll().stream()
        .collect(Collectors.groupingBy(
            EmailWrapperMapping::getEmail,
            Collectors.mapping(EmailWrapperMapping::getWrapperId, Collectors.toList())
        ));
  }
}
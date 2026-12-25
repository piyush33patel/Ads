package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.dto.AccountManagerWrapperMappingDto;
import com.ads.analytics.dto.DomainAccessMappingDto;
import com.ads.analytics.dto.EmailWrapperMappingDto;
import com.ads.analytics.dto.User;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.entity.AccountManagerWrapperMapping;
import com.ads.analytics.entity.EmailWrapperMapping;
import com.ads.analytics.service.AccountManagerService;
import com.ads.analytics.service.EmailDomainService;
import com.ads.analytics.service.EmailWrapperService;
import com.ads.analytics.service.SelectOptionService;
import com.ads.analytics.service.UserAccessService;
import com.ads.analytics.service.WrapperService;
import com.ads.analytics.service.impl.CognitoService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/users")
@RestController
@Slf4j
public class UserAccessController {

  private final CognitoService cognitoService;
  private final UserAccessService userAccessService;
  private final EmailDomainService emailDomainService;
  private final SelectOptionService selectOptionService;
  private final WrapperService wrapperService;
  private final EmailWrapperService emailWrapperService;
  private final AccountManagerService accountManagerService;

  public UserAccessController(CognitoService cognitoService, UserAccessService userAccessService,
      EmailDomainService emailDomainService, SelectOptionService selectOptionService,
      WrapperService wrapperService, EmailWrapperService emailWrapperService,
      AccountManagerService accountManagerService) {
    this.cognitoService = cognitoService;
    this.userAccessService = userAccessService;
    this.emailDomainService = emailDomainService;
    this.selectOptionService = selectOptionService;
    this.wrapperService = wrapperService;
    this.emailWrapperService = emailWrapperService;
    this.accountManagerService = accountManagerService;
  }

  @AdminOnly
  @GetMapping
  public List<User> listUsersAndMetadata() {
    return userAccessService.listUserAndMetadata();
  }

  @AdminOnly
  @GetMapping("/groups")
  public List<String> listGroups() {
    return cognitoService.listGroups();
  }

  @AdminOnly
  @PostMapping("/wrapper-mapping")
  public ResponseEntity<List<EmailWrapperMapping>> addMapping(
      @RequestBody EmailWrapperMappingDto mappingDto) {
    List<String> wrapperIds = wrapperService.getWrapperIdsByDomainDisplayName(
        mappingDto.getDomainDisplayNames());
    List<EmailWrapperMapping> mappings = emailWrapperService.addMapping(mappingDto.getEmail(),
        wrapperIds);
    return new ResponseEntity<>(mappings, HttpStatus.CREATED);
  }

  @AdminOnly
  @PostMapping("/account-manager-wrapper-mapping")
  public ResponseEntity<List<AccountManagerWrapperMapping>> addAccountManagerMapping(
      @RequestBody AccountManagerWrapperMappingDto mappingDto) {
    if (CollectionUtils.isEmpty(mappingDto.getClients()) && CollectionUtils.isEmpty(
        mappingDto.getDomainDisplayNames())) {
      log.warn("Account manager mapping missing clients/domains, request={}", mappingDto);
      throw new IllegalArgumentException("Either clients or domainDisplayNames must be provided");
    }

    boolean hasClients = !CollectionUtils.isEmpty(mappingDto.getClients());
    List<String> wrapperIds = hasClients
        ? wrapperService.getWrapperIdsByClients(mappingDto.getClients())
        : wrapperService.getWrapperIdsByDomainDisplayName(mappingDto.getDomainDisplayNames());

    if (wrapperIds.isEmpty()) {
      log.warn("No wrapper ids resolved for account manager mapping, reqeust={}", mappingDto);
      throw new IllegalArgumentException("No wrappers found for provided ");
    }

    List<AccountManagerWrapperMapping> mappings = accountManagerService.addMapping(
        mappingDto.getEmail(), mappingDto.getName(), wrapperIds);
    log.info("Created {} account manager wrapper mappings - email={}, wrapperIds={}",
        mappings.size(), mappingDto.getEmail(), wrapperIds);
    return new ResponseEntity<>(mappings, HttpStatus.CREATED);
  }

  @AdminOnly
  @GetMapping("/account-manager-wrapper-mapping")
  public ResponseEntity<List<AccountManagerWrapperMapping>> getAccountManagerMappings() {
    List<AccountManagerWrapperMapping> mappings = accountManagerService.getAllMappings();
    log.info("GET /api/users/account-manager-wrapper-mapping - count={}", mappings.size());
    return ResponseEntity.ok(mappings);
  }

  @AdminOnly
  @DeleteMapping("/wrapper-mapping")
  public ResponseEntity<Void> deleteMapping(@RequestBody EmailWrapperMappingDto mappingDto) {
    List<String> wrapperIds = wrapperService.getWrapperIdsByDomainDisplayName(
        mappingDto.getDomainDisplayNames());
    emailWrapperService.deleteMapping(mappingDto.getEmail(), wrapperIds.getFirst());
    return ResponseEntity.noContent().build();
  }

  @AdminOnly
  @DeleteMapping("/account-manager-wrapper-mapping")
  public ResponseEntity<Void> deleteAccountManagerMapping(
      @RequestBody AccountManagerWrapperMappingDto mappingDto) {
    List<String> wrapperIds = wrapperService.getWrapperIdsByDomainDisplayName(
        mappingDto.getDomainDisplayNames());
    accountManagerService.deleteMapping(mappingDto.getEmail(), wrapperIds.getFirst());
    return ResponseEntity.noContent().build();
  }

  @Authenticate
  @GetMapping("/profile")
  public ResponseEntity<User> getProfile(HttpServletRequest request) {
    String userEmail = (String) request.getAttribute("user_email");
    Boolean isAdmin = (Boolean) request.getAttribute("is_admin");
    Map<String, List<Map<String, String>>> reportFilterOptions;
    List<String> domains;
    Map<String, List<String>> emailDomainMapping = null;
    if (isAdmin) {
      List<WrapperDto> wrapperList = wrapperService.getAllWrappers();
      domains = wrapperList.stream().map(WrapperDto::getDisplayName).toList();
      emailDomainMapping = emailDomainService.getAllEmailDomainMappings();
    } else {
      domains = emailDomainService.getDomainsByEmail(userEmail);
    }
    reportFilterOptions = selectOptionService.init(domains).getOptions();
    User user = User.builder()
        .email(userEmail)
        .isAdmin(isAdmin)
        .domains(domains)
        .emailDomainMapping(emailDomainMapping)
        .reportFilterOptions(reportFilterOptions)
        .build();
    return ResponseEntity.ok(user);
  }

  @AdminOnly
  @GetMapping("/domain-mappings")
  public ResponseEntity<Map<String, DomainAccessMappingDto>> getDomainToUsersMappings() {
    Map<String, List<String>> domainToPublishers = emailDomainService.getDomainToEmailsMappings();
    Map<String, List<String>> domainToManagers = accountManagerService.getDomainToManagersMappings();

    Set<String> allDomains = new java.util.HashSet<>();
    allDomains.addAll(domainToPublishers.keySet());
    allDomains.addAll(domainToManagers.keySet());

    Map<String, DomainAccessMappingDto> result = allDomains.stream()
        .collect(Collectors.toMap(
            domain -> domain,
            domain -> new DomainAccessMappingDto(
                domainToPublishers.getOrDefault(domain, List.of()),
                domainToManagers.getOrDefault(domain, List.of())
            )
        ));
    return ResponseEntity.ok(result);
  }

}
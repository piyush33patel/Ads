package com.ads.analytics.service;

import com.ads.analytics.dto.User;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.impl.CognitoService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class UserAccessService {

  private final CognitoService cognitoService;
  private final EmailDomainService emailDomainService;
  private final WrapperService wrapperService;

  public UserAccessService(CognitoService cognitoService, EmailDomainService emailDomainService,
      WrapperService wrapperService) {
    this.cognitoService = cognitoService;
    this.emailDomainService = emailDomainService;
    this.wrapperService = wrapperService;
  }

  public List<User> listUserAndMetadata() {
    List<String> allUsers = cognitoService.listUsers();
    List<String> adminUsers = cognitoService.getAdminUsers();
    List<WrapperDto> wrapperDtos = wrapperService.getAllWrappers();

    List<User> users = new ArrayList<>();
    for (String userEmail : allUsers) {
      User userAndMetadata = User.builder().email(userEmail).build();
      List<String> domains = new ArrayList<>();
      List<String> clients = new ArrayList<>();
      if (adminUsers.contains(userEmail)) {
        userAndMetadata.setAdmin(true);
      } else {
        userAndMetadata.setAdmin(false);
        domains = emailDomainService.getDomainsByEmail(userEmail);
        clients = getClientFromWrapper(domains, wrapperDtos);
      }
      userAndMetadata.setDomains(domains);
      userAndMetadata.setClients(clients);
      users.add(userAndMetadata);
    }
    return users;
  }

  public List<String> getClientFromWrapper(List<String> domains, List<WrapperDto> wrapperDtos) {
    Set<String> clients = new HashSet<>();
    for (WrapperDto wrapperDto : wrapperDtos) {
      if (domains.contains(wrapperDto.getDisplayName()) && Objects.nonNull(
          wrapperDto.getClient())) {
        clients.add(wrapperDto.getClient());
      }
    }
    return clients.stream().toList();
  }
}
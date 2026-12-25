package com.ads.analytics.config;

import java.io.Serializable;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CustomPermissionEvaluator implements PermissionEvaluator {

  @Override
  public boolean hasPermission(Authentication authentication, Object targetDomainObject,
      Object permission) {
    if (authentication == null || targetDomainObject == null) {
      return false;
    }
    String domain = targetDomainObject.toString();

    List<String> userRoles = authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .toList();
//    DOMAIN=GLOBAL and userRoles=[SCOPE_phone, SCOPE_openid, SCOPE_email, admin, voiceofmotown]
    log.info("DOMAIN={} and userRoles={}", domain, userRoles);
    return true;
  }

  @Override
  public boolean hasPermission(Authentication authentication, Serializable targetId,
      String targetType, Object permission) {
    return false;
  }
}
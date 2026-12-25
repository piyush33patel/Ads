package com.ads.analytics.util;

import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.AccountManagerService;
import com.ads.analytics.service.WrapperService;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AccountManagerDimensionStatementUtil {

  private final AccountManagerService accountManagerService;
  private final WrapperService wrapperService;
  private final NameResolutionSqlUtil nameResolutionSqlUtil;

  public AccountManagerDimensionStatementUtil(AccountManagerService accountManagerService,
      WrapperService wrapperService, NameResolutionSqlUtil nameResolutionSqlUtil) {
    this.accountManagerService = accountManagerService;
    this.wrapperService = wrapperService;
    this.nameResolutionSqlUtil = nameResolutionSqlUtil;
  }

  public String getWrapperIdAccountManagerQueryStatement() {
    return nameResolutionSqlUtil.resolveAccountManagerByWrapId();
  }

  public String getDomainAccountManagerQueryStatement() {
    StringBuilder query = new StringBuilder("CASE ");
    StringBuilder when = new StringBuilder();
    Map<String, String> wrapperIdToManager = getWrapperIdToManagerNameMap();
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    for (WrapperDto wrapper : wrappers) {
      String wrapperId = wrapper.getWrapperId();
      String manager = wrapperIdToManager.get(wrapperId);
      if (manager != null) {
        for (UrlConfig urls : wrapper.getUrls()) {
          String hostName = urls.getHost();
          when.append(String.format(" WHEN domain='%s' THEN '%s' ", hostName, manager));
        }
      }
    }
    query.append(when).append(" ELSE 'No Account Manager' END ");
    return query.toString();
  }

  /**
   * Same as {@link #getDomainAccountManagerQueryStatement()} but keyed on the wrapper display name
   * instead of the hostname. Used by the replicated session table, whose domain column already holds
   * the display name (the host→display-name alias was applied at replication time).
   */
  public String getDisplayNameAccountManagerQueryStatement() {
    StringBuilder query = new StringBuilder("CASE ");
    StringBuilder when = new StringBuilder();
    Map<String, String> wrapperIdToManager = getWrapperIdToManagerNameMap();
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    for (WrapperDto wrapper : wrappers) {
      String manager = wrapperIdToManager.get(wrapper.getWrapperId());
      if (manager != null) {
        when.append(String.format(" WHEN domain='%s' THEN '%s' ", wrapper.getDisplayName(),
            manager));
      }
    }
    query.append(when).append(" ELSE 'No Account Manager' END ");
    return query.toString();
  }

  private Map<String, String> getWrapperIdToManagerNameMap() {
    return accountManagerService.getWrapperIdToManagerNameMap();
  }
}

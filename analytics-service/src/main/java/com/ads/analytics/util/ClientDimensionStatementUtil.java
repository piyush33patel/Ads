package com.ads.analytics.util;

import com.ads.analytics.dto.UrlConfig;
import com.ads.analytics.dto.WrapperDto;
import com.ads.analytics.service.WrapperService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ClientDimensionStatementUtil {

  private final WrapperService wrapperService;
  private final NameResolutionSqlUtil nameResolutionSqlUtil;

  public ClientDimensionStatementUtil(WrapperService wrapperService,
      NameResolutionSqlUtil nameResolutionSqlUtil) {
    this.wrapperService = wrapperService;
    this.nameResolutionSqlUtil = nameResolutionSqlUtil;
  }

  public String getWrapperIdClientQueryStatement() {
    return nameResolutionSqlUtil.resolveClientByWrapId();
  }

  public String getDomainDisplayNameClientQueryStatement() {
    StringBuilder query = new StringBuilder("CASE ");
    StringBuilder when = new StringBuilder();
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    for (WrapperDto wrapper : wrappers) {
      String client = wrapper.getClient();
      for (UrlConfig urls : wrapper.getUrls()) {
        String hostName = urls.getHost();
        when.append(String.format(" WHEN domain='%s' THEN '%s' ", hostName, client));
      }
    }
    query.append(when).append(" ELSE domain END ");
    return query.toString();
  }

  /**
   * Same as {@link #getDomainDisplayNameClientQueryStatement()} but keyed on the wrapper display
   * name instead of the hostname. Used by the replicated session table, whose domain column already
   * holds the display name (the host→display-name alias was applied at replication time).
   */
  public String getDisplayNameClientQueryStatement() {
    StringBuilder query = new StringBuilder("CASE ");
    StringBuilder when = new StringBuilder();
    List<WrapperDto> wrappers = wrapperService.getAllWrappers();
    for (WrapperDto wrapper : wrappers) {
      when.append(String.format(" WHEN domain='%s' THEN '%s' ", wrapper.getDisplayName(),
          wrapper.getClient()));
    }
    query.append(when).append(" ELSE domain END ");
    return query.toString();
  }

}
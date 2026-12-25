package com.ads.analytics.util;

import org.springframework.stereotype.Component;

/**
 * Builds the SQL fragments that resolve wrapper names (displayName / client / accountManager) via a
 * JOIN against the revenue-share CSV external table.
 *
 * <p>The lookup projects one row per key with a {@code GROUP BY}, so the {@code LEFT JOIN} is strictly
 * 1:1 and can never inflate metric sums. The projected columns are renamed with an {@code nm_} prefix
 * so they never collide with the base table's own columns — which is why no base-table alias or column
 * qualification is needed anywhere except the JOIN's ON clause.
 */
@Component
public class NameResolutionSqlUtil {

  public static final String REVENUE_SHARE_NAMING_TABLE = "query_revenue_share_naming";
  public static final String WRAP_ID_LOOKUP = "name_by_wrapid";
  private static final String NO_ACCOUNT_MANAGER = "No Account Manager";

  /**
   * {@code WITH name_by_wrapid AS (...)} prefix: one row per wrapId with its resolved names. Prefix
   * this to a single-table query that has no CTE of its own.
   */
  public String wrapIdNameCteWith() {
    // NULLIF(..., '') because Athena's OpenCSVSerde reads an empty CSV field as an empty string, not
    // NULL. Without it, COALESCE would return '' (an unmanaged wrapper would show a blank cell instead
    // of falling back to 'No Account Manager' / the raw wrapId).
    return "WITH " + WRAP_ID_LOOKUP + " AS ("
        + " SELECT wrapid AS nm_wrapid,"
        + " NULLIF(MAX(domain_display_name), '') AS nm_domain_display_name,"
        + " NULLIF(MAX(client), '') AS nm_client,"
        + " NULLIF(MAX(account_manager), '') AS nm_account_manager"
        + " FROM " + REVENUE_SHARE_NAMING_TABLE
        + " GROUP BY wrapid) ";
  }

  public String domainHostNameCteWith() {
    return "WITH " + domainHostNameCte();
  }

  /**
   * The lookup CTE without the leading {@code WITH}, for appending to a query that already has its
   * own CTE chain (e.g. {@code WITH a AS (...), <this>}).
   */
  public String domainHostNameCte() {
    return WRAP_ID_LOOKUP + " AS ("
        + " SELECT domain AS nm_domain,"
        + " NULLIF(MAX(domain_display_name), '') AS nm_domain_display_name,"
        + " NULLIF(MAX(client), '') AS nm_client,"
        + " NULLIF(MAX(account_manager), '') AS nm_account_manager"
        + " FROM " + REVENUE_SHARE_NAMING_TABLE
        + " GROUP BY domain) ";
  }

  /** {@code LEFT JOIN name_by_wrapid ON <baseTable>.wrapId = name_by_wrapid.nm_wrapid}. */
  public String wrapIdNameJoin(String baseTable) {
    return " LEFT JOIN " + WRAP_ID_LOOKUP + " ON " + baseTable + ".wrapId = "
        + WRAP_ID_LOOKUP + ".nm_wrapid ";
  }

  public String domainHostNameJoin(String baseTable) {
    return " LEFT JOIN " + WRAP_ID_LOOKUP + " ON " + baseTable + ".domain = "
        + WRAP_ID_LOOKUP + ".nm_domain ";
  }

  /** Resolved display name, falling back to the raw wrapId (mirrors the legacy {@code ELSE wrapId}). */
  public String resolveDisplayNameByWrapId() {
    return "COALESCE(" + WRAP_ID_LOOKUP + ".nm_domain_display_name, wrapId)";
  }

  /** Resolved display name from the host join; NULL when the host is not in the naming table. */
  public String resolveDisplayNameByDomainHost() {
    return WRAP_ID_LOOKUP + ".nm_domain_display_name";
  }

  /** Resolved client, falling back to the raw wrapId (mirrors the legacy {@code ELSE wrapId}). */
  public String resolveClientByWrapId() {
    return "COALESCE(" + WRAP_ID_LOOKUP + ".nm_client, wrapId)";
  }

  /** Resolved client from the host join; NULL when the host is not in the naming table. */
  public String resolveClientByDomainHost() {
    return WRAP_ID_LOOKUP + ".nm_client";
  }

  /** Resolved account manager, falling back to {@code 'No Account Manager'} (mirrors the legacy CASE). */
  public String resolveAccountManagerByWrapId() {
    return "COALESCE(" + WRAP_ID_LOOKUP + ".nm_account_manager, '" + NO_ACCOUNT_MANAGER + "')";
  }

  /** Resolved account manager from the host join; NULL when the host is not in the naming table. */
  public String resolveAccountManagerByDomainHost() {
    return WRAP_ID_LOOKUP + ".nm_account_manager";
  }
}

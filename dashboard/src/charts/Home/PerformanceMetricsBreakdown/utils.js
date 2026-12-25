// ─── Math helpers ─────────────────────────────────────────────────────────────

export const r2 = (n) => Math.round(n * 100) / 100;

// ─── Formatters ───────────────────────────────────────────────────────────────

export function formatRevenue(v) {
  if (v >= 1e6) return `$${(v / 1e6).toFixed(2)}M`;
  if (v >= 1e3) return `$${(v / 1e3).toFixed(2)}k`;
  return `$${v?.toFixed(2) ?? 0}`;
}

export function formatNumber(v) {
  if (v >= 1e6) return `${(v / 1e6).toFixed(1)}M`;
  if (v >= 1e3) return `${(v / 1e3).toFixed(1)}k`;
  return String(Math.round(v ?? 0));
}

export function formatCpm(v) {
  return typeof v === 'number' ? `$${v.toFixed(2)}` : `$${v ?? '0'}`;
}

export function formatShare(v) {
  return typeof v === 'number' ? `${v.toFixed(2)}%` : '0%';
}

// ─── Data transform ───────────────────────────────────────────────────────────

/**
 * Aggregates raw API rows into one entry per category value, deriving CPM from
 * the raw revenue and impression sums to avoid rounding accumulation errors.
 *
 * @param {object}   rawData        - RTK Query result object ({ data: [] })
 * @param {string}   categoryField  - field used as the grouping key
 * @param {boolean}  grossMode      - when true use gross revenue instead of net
 * @param {string[]} selectedDomain - active domain filter (empty = no filter)
 */
export function transformToTableData(rawData, categoryField, grossMode, selectedDomain) {
  const allItems = rawData?.data ?? [];

  const items =
    selectedDomain?.length > 0 && allItems.some((r) => r.domain)
      ? allItems.filter((row) => selectedDomain.includes(row.domain))
      : allItems;

  const revenueField = grossMode ? 'revenue' : 'netRevenue';

  const byCategory = {};
  for (const row of items) {
    const cat = row[categoryField] ?? 'Unknown';
    if (!byCategory[cat]) {
      byCategory[cat] = {
        key: cat,
        name: cat,
        revenue: 0,
        impressions: 0,
        sessions: 0,
        pageViews: 0,
        extrapolatedAdRequests: 0,
        _revSum: 0,
        _impSum: 0,
      };
    }
    const agg = byCategory[cat];
    agg.revenue                = r2(agg.revenue + (row[revenueField] ?? 0));
    agg.impressions           += row.impressions ?? 0;
    agg.sessions              += row.sessions    ?? 0;
    agg.pageViews             += row.pageViews   ?? 0;
    agg.extrapolatedAdRequests += row.extrapolatedAdRequests ?? 0;
    agg._revSum               += row[revenueField] ?? 0;
    agg._impSum               += row.impressions   ?? 0;
  }

  const rows = Object.values(byCategory);
  const totalRev = rows.reduce((sum, r) => sum + r._revSum, 0);
  const totalImp = rows.reduce((sum, r) => sum + r._impSum, 0);

  return rows.map(({ _revSum, _impSum, ...row }) => ({
    ...row,
    cpm:             _impSum        > 0 ? r2((_revSum / _impSum) * 1000) : 0,
    impressionShare: totalImp       > 0 ? r2((_impSum / totalImp) * 100) : 0,
    revenueShare:    totalRev       > 0 ? r2((_revSum / totalRev) * 100) : 0,
    pageRpm:         row.pageViews  > 0 ? r2((_revSum / row.pageViews) * 1000) : 0,
    rps:             row.sessions   > 0 ? r2((_revSum / row.sessions) * 1000) : 0,
    pageDensity:     row.pageViews  > 0 ? r2(_impSum / row.pageViews) : 0,
    fillRate:        row.extrapolatedAdRequests > 0 ? r2((_impSum / row.extrapolatedAdRequests) * 100) : 0,
  }));
}

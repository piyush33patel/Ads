import { TOP_N } from './constants';

const r2 = (n) => Math.round(n * 100) / 100;

/**
 * Aggregates raw API rows into per-category { category, value } entries,
 * keeping the top N and collapsing the rest into a single "Others" row.
 *
 * @param {object}   rawData        - RTK Query result ({ data: [] })
 * @param {string}   categoryField  - field used as the grouping key
 * @param {string}   metric         - 'revenue' | 'impressions' | 'cpm'
 * @param {boolean}  showGrossMode  - when true, use gross revenue
 * @param {string[]} selectedDomain - active domain filter (empty = no filter)
 */
export function transformBreakdownData(rawData, categoryField, metric, showGrossMode, selectedDomain) {
  const items = rawData?.data ?? [];

  const filtered =
    selectedDomain?.length > 0 && items.some((r) => r.domain)
      ? items.filter((row) => selectedDomain.includes(row.domain))
      : items;

  if (metric === 'impressionShare' || metric === 'revenueShare') {
    const valueField = metric === 'revenueShare'
      ? (showGrossMode ? 'revenue' : 'netRevenue')
      : 'impressions';

    const byCategory = {};
    let total = 0;
    for (const row of filtered) {
      const cat = row[categoryField] ?? 'Unknown';
      const v = row[valueField] ?? 0;
      if (!byCategory[cat]) byCategory[cat] = { category: cat, raw: 0 };
      byCategory[cat].raw += v;
      total += v;
    }

    const entries = Object.values(byCategory).map((entry) => ({
      category: entry.category,
      value: total > 0 ? r2((entry.raw / total) * 100) : 0,
    }));

    const sorted = entries.sort((a, b) => b.value - a.value);
    if (sorted.length <= TOP_N) return sorted;

    const top = sorted.slice(0, TOP_N);
    const othersShare = r2(sorted.slice(TOP_N).reduce((sum, e) => sum + e.value, 0));
    if (othersShare > 0) top.push({ category: 'Others', value: othersShare });
    return top;
  }

  if (metric === 'cpm') {
    const revenueField = showGrossMode ? 'revenue' : 'netRevenue';
    const byCategory = {};
    for (const row of filtered) {
      const cat = row[categoryField] ?? 'Unknown';
      if (!byCategory[cat]) byCategory[cat] = { category: cat, revenue: 0, impressions: 0 };
      byCategory[cat].revenue += row[revenueField] ?? 0;
      byCategory[cat].impressions += row.impressions ?? 0;
    }

    const entries = Object.values(byCategory).map((entry) => ({
      ...entry,
      value: entry.impressions > 0 ? r2((entry.revenue / entry.impressions) * 1000) : 0,
    }));

    const sorted = entries.sort((a, b) => b.value - a.value);
    if (sorted.length <= TOP_N) return sorted.map(({ category, value }) => ({ category, value }));

    const top  = sorted.slice(0, TOP_N);
    const rest = sorted.slice(TOP_N);
    const othersRevenue     = rest.reduce((sum, e) => sum + e.revenue, 0);
    const othersImpressions = rest.reduce((sum, e) => sum + e.impressions, 0);
    const othersCpm = othersImpressions > 0 ? r2((othersRevenue / othersImpressions) * 1000) : 0;

    const result = top.map(({ category, value }) => ({ category, value }));
    if (othersCpm > 0) result.push({ category: 'Others', value: othersCpm });
    return result;
  }

  const valueField = metric === 'revenue'
    ? (showGrossMode ? 'revenue' : 'netRevenue')
    : 'impressions';

  const byCategory = {};
  for (const row of filtered) {
    const cat = row[categoryField] ?? 'Unknown';
    if (!byCategory[cat]) byCategory[cat] = { category: cat, value: 0 };
    byCategory[cat].value = r2(byCategory[cat].value + (row[valueField] ?? 0));
  }

  const sorted = Object.values(byCategory).sort((a, b) => b.value - a.value);
  if (sorted.length <= TOP_N) return sorted;

  const top         = sorted.slice(0, TOP_N);
  const othersValue = r2(sorted.slice(TOP_N).reduce((sum, row) => sum + row.value, 0));
  if (othersValue > 0) top.push({ category: 'Others', value: othersValue });

  return top;
}

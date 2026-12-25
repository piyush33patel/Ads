import { useRef } from 'react';
import { useSelector } from 'react-redux';
import { useGetHomeStorageQuery, STORAGE_TYPES } from '../../../store/analyticsApi';
import { useAuth } from '../../../hooks/useAuth';
import { r2, deriveRates, getBidderReportType } from './utils';
import { REPORT_TYPE_ORDER, COMPARISON_DATE_RANGE_MAP } from './constants';

/**
 * Fetches and processes OVERALL_PERFORMANCE, DATE_BIDDER_BREAKDOWN, and
 * comparison OVERALL_PERFORMANCE data, returning ready-to-render chart rows,
 * aggregate totals, and positionally-aligned comparison data.
 */
export function useOverallPerformanceData() {
  const { userEmail } = useAuth();
  const { isAdmin, isPublisherMode, selectedPublisherEmail } = useSelector((s) => s.auth);
  const selectedDateRange = useSelector((s) => s.dateRange.selectedDateRange);
  const selectedDomain    = useSelector((s) => s.domain.selectedDomain);

  const canToggleGross = isAdmin && !isPublisherMode;
  const emailForQuery  = isPublisherMode ? selectedPublisherEmail : (isAdmin ? 'admin' : userEmail);
  const skipQuery      = isAdmin === null || (isPublisherMode && !selectedPublisherEmail);

  const comparisonDateRange = COMPARISON_DATE_RANGE_MAP[selectedDateRange.toUpperCase()] ?? null;

  const queryArgs = { email: emailForQuery, dateRange: selectedDateRange.toUpperCase() };
  const queryOpts = { skip: skipQuery };

  // ── All queries fire in parallel; RTK Query deduplicates & caches ─────────────
  const { data: overallRaw, isLoading: isOverallLoading, isFetching: isOverallFetching } = useGetHomeStorageQuery(
    { ...queryArgs, storageType: STORAGE_TYPES.OVERALL_PERFORMANCE },
    queryOpts,
  );
  const { data: dateBidderRaw, isLoading: isDateBidderLoading, isFetching: isDateBidderFetching } = useGetHomeStorageQuery(
    { ...queryArgs, storageType: STORAGE_TYPES.DATE_BIDDER_BREAKDOWN },
    queryOpts,
  );
  const { data: comparisonRaw, isFetching: isComparisonFetching } = useGetHomeStorageQuery(
    { email: emailForQuery, dateRange: comparisonDateRange, storageType: STORAGE_TYPES.OVERALL_PERFORMANCE },
    { skip: skipQuery || !comparisonDateRange },
  );

  const overallRawRef = useRef();
  const dateBidderRawRef = useRef();
  const comparisonRawRef = useRef();

  if (overallRaw) overallRawRef.current = overallRaw;
  if (dateBidderRaw) dateBidderRawRef.current = dateBidderRaw;
  if (comparisonRaw) comparisonRawRef.current = comparisonRaw;

  const overallDisplayRaw = overallRaw ?? overallRawRef.current;
  const dateBidderDisplayRaw = dateBidderRaw ?? dateBidderRawRef.current;
  const comparisonDisplayRaw = comparisonRaw ?? comparisonRawRef.current;

  // ── OVERALL_PERFORMANCE ─ pageViews, sessions, netRpm, netRps ─────────────────
  const overallItems = overallDisplayRaw?.data ?? [];
  const overallFiltered = selectedDomain?.length > 0
    ? overallItems.filter((row) => selectedDomain.includes(row.domain))
    : overallItems;

  const overallByDate = {};
  for (const row of overallFiltered) {
    if (!overallByDate[row.date]) {
      overallByDate[row.date] = { date: row.date, impressions: 0, pageViews: 0, sessions: 0, netRevenue: 0, revenue: 0, _adRequests: 0 };
    }
    const agg = overallByDate[row.date];
    agg.impressions  = r2(agg.impressions  + (row.impressions ?? 0));
    agg.pageViews    = r2(agg.pageViews    + (row.pageViews   ?? 0));
    agg.sessions     = r2(agg.sessions     + (row.sessions    ?? 0));
    agg.netRevenue   = r2(agg.netRevenue   + (row.netRevenue  ?? 0));
    agg.revenue      = r2(agg.revenue      + (row.revenue     ?? 0));
    const rowFill = row.fillRate ?? 0;
    agg._adRequests  = r2(agg._adRequests  + (rowFill > 0 ? ((row.impressions ?? 0) / rowFill) * 100 : 0));
  }

  const overallChartData = Object.values(overallByDate)
    .sort((a, b) => a.date.localeCompare(b.date))
    .map(deriveRates);

  const overallSums = overallChartData.reduce(
    (acc, row) => {
      acc.impressions  = r2(acc.impressions  + row.impressions);
      acc.pageViews    = r2(acc.pageViews    + row.pageViews);
      acc.sessions     = r2(acc.sessions     + row.sessions);
      acc.netRevenue   = r2(acc.netRevenue   + row.netRevenue);
      acc.revenue      = r2(acc.revenue      + row.revenue);
      acc._adRequests  = r2(acc._adRequests  + (row._adRequests ?? 0));
      return acc;
    },
    { impressions: 0, pageViews: 0, sessions: 0, netRevenue: 0, revenue: 0, _adRequests: 0 },
  );
  const overallTotals = deriveRates(overallSums);

  // ── DATE_BIDDER_BREAKDOWN ─ grouped by date + bidder group, aggregated across domains
  const dateBidderItems = dateBidderDisplayRaw?.data ?? [];
  let dateBidderGrouped = [];
  let bidderTotals = { impressions: 0, netRevenue: 0, revenue: 0, netCpm: 0, cpm: 0 };

  if (dateBidderItems.length) {
    const dbFiltered = selectedDomain?.length > 0 && dateBidderItems.some((r) => r.domain)
      ? dateBidderItems.filter((row) => selectedDomain.includes(row.domain))
      : dateBidderItems;

    const byDateBidder = {};
    let totalImpressions = 0;
    let totalNetRevenue = 0;
    let totalRevenue = 0;

    for (const row of dbFiltered) {
      const bidderCode = getBidderReportType(row.bidderCode);
      const date = row.date ?? 'unknown';
      const key  = `${date}__${bidderCode}`;

      if (!byDateBidder[key]) {
        byDateBidder[key] = { date, bidderCode, impressions: 0, netRevenue: 0, revenue: 0 };
      }
      const agg = byDateBidder[key];
      agg.impressions = r2(agg.impressions + (row.impressions ?? 0));
      agg.netRevenue  = r2(agg.netRevenue  + (row.netRevenue  ?? 0));
      agg.revenue     = r2(agg.revenue     + (row.revenue     ?? 0));

      totalImpressions = r2(totalImpressions + (row.impressions ?? 0));
      totalNetRevenue = r2(totalNetRevenue + (row.netRevenue ?? 0));
      totalRevenue = r2(totalRevenue + (row.revenue ?? 0));
    }

    dateBidderGrouped = Object.values(byDateBidder)
      .map((agg) => ({
        ...agg,
        impressions: r2(agg.impressions),
        netRevenue:  r2(agg.netRevenue),
        revenue:     r2(agg.revenue),
        netCpm: agg.impressions > 0 ? r2((agg.netRevenue / agg.impressions) * 1000) : 0,
        cpm:    agg.impressions > 0 ? r2((agg.revenue    / agg.impressions) * 1000) : 0,
      }))
      .sort(
        (a, b) =>
          a.date.localeCompare(b.date) ||
          REPORT_TYPE_ORDER.indexOf(a.bidderCode) - REPORT_TYPE_ORDER.indexOf(b.bidderCode),
      );

    bidderTotals = {
      impressions: totalImpressions,
      netRevenue: r2(totalNetRevenue),
      revenue: r2(totalRevenue),
      netCpm: totalImpressions > 0 ? r2((totalNetRevenue / totalImpressions) * 1000) : 0,
      cpm: totalImpressions > 0 ? r2((totalRevenue / totalImpressions) * 1000) : 0,
    };
  }

  // ── COMPARISON OVERALL_PERFORMANCE ─ aligned by position to primary dates ────
  const comparisonItems = comparisonDisplayRaw?.data ?? [];
  const comparisonFiltered = selectedDomain?.length > 0
    ? comparisonItems.filter((row) => selectedDomain.includes(row.domain))
    : comparisonItems;

  const comparisonByDate = {};
  for (const row of comparisonFiltered) {
    if (!comparisonByDate[row.date]) {
      comparisonByDate[row.date] = { date: row.date, impressions: 0, pageViews: 0, sessions: 0, netRevenue: 0, revenue: 0, _adRequests: 0 };
    }
    const agg = comparisonByDate[row.date];
    agg.impressions  = r2(agg.impressions  + (row.impressions ?? 0));
    agg.pageViews    = r2(agg.pageViews    + (row.pageViews   ?? 0));
    agg.sessions     = r2(agg.sessions     + (row.sessions    ?? 0));
    agg.netRevenue   = r2(agg.netRevenue   + (row.netRevenue  ?? 0));
    agg.revenue      = r2(agg.revenue      + (row.revenue     ?? 0));
    const rowFill = row.fillRate ?? 0;
    agg._adRequests  = r2(agg._adRequests  + (rowFill > 0 ? ((row.impressions ?? 0) / rowFill) * 100 : 0));
  }

  const comparisonSorted = Object.values(comparisonByDate)
    .sort((a, b) => a.date.localeCompare(b.date))
    .map(deriveRates);

  const comparisonChartData = overallChartData.map((primaryRow, i) => ({
    date: primaryRow.date,
    ...(comparisonSorted[i]
      ? { ...comparisonSorted[i], date: primaryRow.date, comparisonDate: comparisonSorted[i].date }
      : {}),
  }));

  const hasComparisonData = comparisonSorted.length > 0;
  const comparisonActualDateRange = hasComparisonData
    ? { from: comparisonSorted[0].date, to: comparisonSorted[comparisonSorted.length - 1].date }
    : null;

  const comparisonSums = comparisonSorted.reduce(
    (acc, row) => {
      acc.impressions  = r2(acc.impressions  + row.impressions);
      acc.pageViews    = r2(acc.pageViews    + row.pageViews);
      acc.sessions     = r2(acc.sessions     + row.sessions);
      acc.netRevenue   = r2(acc.netRevenue   + row.netRevenue);
      acc.revenue      = r2(acc.revenue      + row.revenue);
      acc._adRequests  = r2(acc._adRequests  + (row._adRequests ?? 0));
      return acc;
    },
    { impressions: 0, pageViews: 0, sessions: 0, netRevenue: 0, revenue: 0, _adRequests: 0 },
  );
  const comparisonTotals = hasComparisonData ? deriveRates(comparisonSums) : null;

  const isInitialLoading = isOverallLoading || isDateBidderLoading;
  const isFetching = isOverallFetching || isDateBidderFetching || isComparisonFetching;

  return {
    overallChartData,
    overallTotals,
    bidderTotals,
    dateBidderGrouped,
    comparisonChartData: hasComparisonData ? comparisonChartData : [],
    comparisonTotals,
    comparisonDateRange,
    comparisonActualDateRange,
    isInitialLoading,
    isFetching,
    isBusy: isInitialLoading || isFetching,
    canToggleGross,
  };
}

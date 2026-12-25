import { useMemo } from 'react';
import { useSelector } from 'react-redux';
import { useHomeDimensionQueries } from '../useHomeDimensionQueries';
import { transformToTableData } from './utils';
import { DIMENSION_TABS, METRICS } from './constants';

const showAdminMetric = (isAdmin, isPublisherMode) => (m) =>
  !m.adminOnly || (isAdmin && !isPublisherMode);

/**
 * Processes the active dimension's query result into table rows and derives
 * available metrics + max revenue for the column bar renderer.
 *
 * Query firing is delegated to the shared useHomeDimensionQueries hook.
 *
 * @param {{ dimension: string, showGrossMode: boolean }} params
 */
export function usePerformanceMetricsData({ dimension, showGrossMode }) {
  const selectedDomain = useSelector((s) => s.domain.selectedDomain);
  const { isAdmin, isPublisherMode } = useSelector((s) => s.auth);

  const { dimensionDataMap, canToggleGross, isBusy: allDimensionsBusy } = useHomeDimensionQueries();

  const activeDim = DIMENSION_TABS.find((d) => d.key === dimension);
  const activeEntry = dimensionDataMap[dimension];
  const { displayRaw: activeRaw, isInitialLoading: activeInitialLoading, isFetching: activeFetching, isBusy: activeBusy } = activeEntry;

  const rawData = useMemo(
    () => transformToTableData(activeRaw, activeDim?.categoryField, showGrossMode, selectedDomain),
    [activeRaw, activeDim, showGrossMode, selectedDomain],
  );

  const availableMetrics = useMemo(
    () => METRICS.filter((m) => {
      if (!showAdminMetric(isAdmin, isPublisherMode)(m)) return false;
      if (m.onlyForDimensions && !m.onlyForDimensions.includes(dimension)) return false;
      return rawData.some((row) => (row[m.key] ?? 0) !== 0);
    }),
    [rawData, dimension, isAdmin, isPublisherMode],
  );

  const maxRev = useMemo(
    () => Math.max(...rawData.map((r) => r.revenue), 1),
    [rawData],
  );

  return {
    rawData,
    availableMetrics,
    maxRev,
    activeDim,
    activeInitialLoading,
    activeFetching,
    activeBusy,
    allDimensionsBusy,
    canToggleGross,
  };
}

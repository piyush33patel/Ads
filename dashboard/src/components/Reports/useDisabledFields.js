import { useMemo } from 'react';
import { getAllDimensions, getAllMetrics, FILTERS } from '../../constants/reports';
import { DIMENSION_CONFIG, METRIC_CONFIG } from '../../constants/reportCompatibility';

/**
 * Returns the filter dimensions that are incompatible with any of the given
 * metrics, per METRIC_CONFIG. A metric without a declared `dimensions` list
 * is compatible with every filter dimension.
 *
 * Pure function — exported so callers (e.g. handleMetricsChange) can evaluate
 * a prospective metric selection before committing it to state.
 */
export const getDisabledFiltersForMetrics = (metrics) =>
  FILTERS.map(f => f.dimensionValue).filter(dim =>
    metrics.some(metric => {
      const cfg = METRIC_CONFIG[metric];
      return cfg?.dimensions && !cfg.dimensions.includes(dim);
    })
  );

/**
 * Returns the filter dimensions that are unavailable for the given report
 * selection (a dimension must be supported by EVERY selected report). Used to
 * drop active filters that become invalid when report types change.
 */
export const getUnavailableFilterDimsForReports = (reports) =>
  FILTERS.map(f => f.dimensionValue).filter(dim =>
    reports.some(report => !DIMENSION_CONFIG[dim].reports.includes(report))
  );

/**
 * Pairs each active filter with the metrics (from the given selection) that
 * are incompatible with its dimension. Returns only the filters that would
 * be cleared, so the confirm modal can list exactly what gets removed and why.
 */
export const getConflictingFilters = (metrics, activeFilters) =>
  activeFilters
    .map(filter => ({
      filter,
      conflictingMetrics: metrics.filter(metric => {
        const cfg = METRIC_CONFIG[metric];
        return cfg?.dimensions && !cfg.dimensions.includes(filter.dimension);
      }),
    }))
    .filter(({ conflictingMetrics }) => conflictingMetrics.length > 0);

/**
 * useDisabledFields – computes which dimensions, metrics, and filters
 * should be disabled based on the current report/dimension/metric selections.
 *
 * All rules are declared in `constants/reportCompatibility.js`; this hook is
 * pure lookups against that config:
 *  - a dimension is disabled unless every selected report supports it;
 *  - a metric is disabled unless every selected report supports it AND every
 *    selected dimension is in its compatibility list (when declared);
 *  - a filter dimension is disabled when any selected metric declares it
 *    incompatible.
 */
const useDisabledFields = ({
  checkedReports,
  checkedDimensions,
  checkedMetrics,
  isAdmin,
  isPublisherMode,
}) => {
  const allMetrics = useMemo(() => getAllMetrics(isAdmin, isPublisherMode), [isAdmin, isPublisherMode]);
  const allDimensions = useMemo(() => getAllDimensions(isAdmin, isPublisherMode), [isAdmin, isPublisherMode]);

  const disabledDimensions = useMemo(() =>
    allDimensions
      .map(d => d.value)
      .filter(value => checkedReports.some(report => !DIMENSION_CONFIG[value].reports.includes(report))),
    [allDimensions, checkedReports]);

  const disabledMetrics = useMemo(() =>
    allMetrics
      .map(m => m.value)
      .filter(value => {
        const cfg = METRIC_CONFIG[value];
        return (
          checkedReports.some(report => !cfg.reports.includes(report)) ||
          (cfg.dimensions && checkedDimensions.some(dim => !cfg.dimensions.includes(dim)))
        );
      }),
    [allMetrics, checkedReports, checkedDimensions]);

  const disabledFilters = useMemo(
    () => getDisabledFiltersForMetrics(checkedMetrics),
    [checkedMetrics]
  );

  // ── Available filter dimensions (non‑disabled) ───────────────────────
  const availableDimensions = useMemo(() => {
    const filterableDimensions = FILTERS.map(f => ({ value: f.dimensionValue, label: f.dimensionLabel }));
    return filterableDimensions.filter(d => !disabledDimensions.includes(d.value));
  }, [disabledDimensions]);

  return {
    allMetrics,
    allDimensions,
    disabledDimensions,
    disabledMetrics,
    disabledFilters,
    availableDimensions,
  };
};

export default useDisabledFields;

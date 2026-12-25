import { useState, useEffect, useMemo, useCallback, useRef } from 'react';
import { message } from 'antd';
import { useAuth } from '../../hooks/useAuth';
import { useSelector } from 'react-redux';
import useDisabledFields, { getConflictingFilters, getUnavailableFilterDimsForReports } from '../reports/useDisabledFields';
import { FILTERS, FILTER_OPERATOR } from '../../constants/reports';

/**
 * useReportsForm – encapsulates all state and business logic for the Reports form.
 *
 * Accepts refs and callbacks from the parent, returns everything the
 * presentational ReportsForm component needs.
 */
const useReportsForm = ({
  onRun,
  dateRangeRef,
  filterRef,
  onApplySortingOrder,
  onApplyColumnOrder,
  initialValues,
}) => {
  const { userEmail } = useAuth();
  const selectedPublisherEmail = useSelector((state) => state.auth.selectedPublisherEmail);
  const { isAdmin, isPublisherMode, reportFilterOptions, emailDomainMapping } = useSelector((state) => state.auth);

  const [formKey, setFormKey] = useState(0);
  const [metricsRevertKey, setMetricsRevertKey] = useState(0);
  const lastAppliedValues = useRef(null);

  const [checkedReports, setCheckedReports] = useState(initialValues?.reports || []);
  const [checkedDimensions, setDimensions] = useState(initialValues?.dimensions || []);
  const [checkedMetrics, setCheckedMetrics] = useState(initialValues?.metrics || []);
  const [sortingOrderQueue, setSortingOrderQueue] = useState([]);
  const [columnOrderQueue, setColumnOrderQueue] = useState([]);

  useEffect(() => {
    if (initialValues && initialValues !== lastAppliedValues.current) {
      lastAppliedValues.current = initialValues;
      setCheckedReports(initialValues.reports || []);
      setDimensions(initialValues.dimensions || []);
      setCheckedMetrics(initialValues.metrics || []);
      setFormKey((k) => k + 1);
    }
  }, [initialValues]);

  const [confirmModalVisible, setConfirmModalVisible] = useState(false);
  const [pendingMetrics, setPendingMetrics] = useState([]);
  // Display-ready details of the filters the pending metric selection would
  // clear: [{ dimensionLabel, operatorLabel, values, metricLabels }]
  const [pendingFilterConflicts, setPendingFilterConflicts] = useState([]);

  const {
    allMetrics,
    allDimensions,
    disabledDimensions,
    disabledMetrics,
    disabledFilters,
    availableDimensions,
  } = useDisabledFields({
    checkedReports,
    checkedDimensions,
    checkedMetrics,
    isAdmin,
    isPublisherMode,
  });

  const fetchValueOptions = useCallback((dimension) => {
    // In publisher mode, domain filter options are scoped to the selected publisher's
    // emailDomainMapping. All other dimensions (country, bidderCode, etc.) use the
    // global reportFilterOptions from the admin's profile API.
    if (dimension === 'domain' && isAdmin && isPublisherMode && selectedPublisherEmail) {
      return emailDomainMapping[selectedPublisherEmail].map(domain => ({ value: domain, label: domain }));
    }
    return reportFilterOptions[dimension] || [];
  }, [reportFilterOptions, emailDomainMapping, selectedPublisherEmail, isAdmin, isPublisherMode]);

  const dimensionLabelMap = useMemo(() => {
    return new Map(allDimensions.map(({ value, label }) => [value, label]));
  }, [allDimensions]);

  const metricsLabelMap = useMemo(() => {
    return new Map(allMetrics.map(({ value, label }) => [value, label]));
  }, [allMetrics]);

  const syncQueueWithSelections = useCallback((prevQueue) => {
    const existingMap = new Map(prevQueue.map(item => [item.id, item]));
    const activeDimensionIds = checkedDimensions.map(value => `dimension:${value}`);
    const activeMetricIds = checkedMetrics.map(value => `metric:${value}`);
    const activeIds = new Set([...activeDimensionIds, ...activeMetricIds]);

    const nextQueue = [];
    const existingIds = new Set();

    prevQueue.forEach(item => {
      if (activeIds.has(item.id)) {
        const [type, value] = item.id.split(':');
        const label =
          type === 'dimension'
            ? (dimensionLabelMap.get(value) || value)
            : (metricsLabelMap.get(value) || value);
        const direction = existingMap.get(item.id)?.direction || 'asc';
        nextQueue.push({ id: item.id, label, direction });
        existingIds.add(item.id);
      }
    });

    checkedDimensions.forEach(value => {
      const id = `dimension:${value}`;
      if (!existingIds.has(id)) {
        nextQueue.push({ id, label: dimensionLabelMap.get(value) || value, direction: 'asc' });
        existingIds.add(id);
      }
    });

    checkedMetrics.forEach(value => {
      const id = `metric:${value}`;
      if (!existingIds.has(id)) {
        nextQueue.push({ id, label: metricsLabelMap.get(value) || value, direction: 'asc' });
        existingIds.add(id);
      }
    });

    return nextQueue;
  }, [checkedDimensions, checkedMetrics, dimensionLabelMap, metricsLabelMap]);

  useEffect(() => {
    setSortingOrderQueue(prev => syncQueueWithSelections(prev));
  }, [syncQueueWithSelections]);

  useEffect(() => {
    setColumnOrderQueue(prev => syncQueueWithSelections(prev));
  }, [syncQueueWithSelections]);

  const reorderQueue = (queue, fieldId, direction) => {
    const currentIndex = queue.findIndex(item => item.id === fieldId);
    if (currentIndex === -1) return queue;

    const targetIndex = direction === 'up' ? currentIndex - 1 : currentIndex + 1;
    if (targetIndex < 0 || targetIndex >= queue.length) return queue;

    const nextQueue = [...queue];
    [nextQueue[currentIndex], nextQueue[targetIndex]] = [nextQueue[targetIndex], nextQueue[currentIndex]];
    return nextQueue;
  };

  const moveSortingField = useCallback((fieldId, direction) => {
    setSortingOrderQueue(prev => reorderQueue(prev, fieldId, direction));
  }, []);

  const moveColumnField = useCallback((fieldId, direction) => {
    setColumnOrderQueue(prev => reorderQueue(prev, fieldId, direction));
  }, []);

  const handleApplySortingOrder = useCallback(() => {
    if (onApplySortingOrder) {
      onApplySortingOrder(sortingOrderQueue);
    }
  }, [onApplySortingOrder, sortingOrderQueue]);

  const handleApplyColumnOrder = useCallback(() => {
    if (onApplyColumnOrder) {
      onApplyColumnOrder(columnOrderQueue);
    }
  }, [onApplyColumnOrder, columnOrderQueue]);

  const toggleSortingDirection = useCallback((fieldId) => {
    setSortingOrderQueue(prev =>
      prev.map(item =>
        item.id === fieldId
          ? { ...item, direction: item.direction === 'desc' ? 'asc' : 'desc' }
          : item
      )
    );
  }, []);

  const handleReportTypesChange = useCallback((values) => {
    // Filters on dimensions not supported by every selected report are
    // invalid — remove them, mirroring how incompatible dimension/metric
    // checkboxes auto-uncheck on report change.
    const unavailableDims = getUnavailableFilterDimsForReports(values);
    const activeFilters = filterRef.current?.getFilters?.() || [];
    const removedFilters = activeFilters.filter(f => unavailableDims.includes(f.dimension));

    // Also drops incomplete rows on invalid dimensions; no-ops when none match.
    filterRef.current?.removeFiltersByDimensions?.(unavailableDims);

    if (removedFilters.length > 0) {
      const removedLabels = removedFilters
        .map(f => FILTERS.find(x => x.dimensionValue === f.dimension)?.dimensionLabel || f.dimension)
        .join(', ');
      message.info(`Removed ${removedLabels} filter${removedFilters.length > 1 ? 's' : ''} — not available for the selected report types`);
    }

    setCheckedReports(values);
  }, [filterRef]);

  const handleDimensionsChange = (values) => {
    setDimensions(values);
  };

  // Memoized so the metrics CheckboxList effect only fires when the user
  // actually toggles a checkbox — not on every parent re-render. An unstable
  // reference here re-fires the effect while the confirm modal is open, which
  // reopens the modal and breaks the Cancel button.
  const handleMetricsChange = useCallback((values) => {
    // Evaluate the prospective selection: if it would disable filter
    // dimensions that currently have active filters, confirm before clearing.
    const activeFilters = filterRef.current?.getFilters?.() || [];
    const conflicts = getConflictingFilters(values, activeFilters);

    if (conflicts.length > 0) {
      setPendingMetrics(values);
      setPendingFilterConflicts(conflicts.map(({ filter, conflictingMetrics }) => ({
        dimensionLabel: FILTERS.find(f => f.dimensionValue === filter.dimension)?.dimensionLabel || filter.dimension,
        operatorLabel: FILTER_OPERATOR[filter.operator]?.label || filter.operator,
        values: Array.isArray(filter.values) ? filter.values : [filter.values],
        metricLabels: conflictingMetrics.map(m => metricsLabelMap.get(m) || m),
      })));
      setConfirmModalVisible(true);
    } else {
      setCheckedMetrics(values);
    }
  }, [filterRef, metricsLabelMap]);

  const handleConfirmClearFilters = () => {
    filterRef.current?.clearFilters?.();
    setCheckedMetrics(pendingMetrics);
    setConfirmModalVisible(false);
    setPendingFilterConflicts([]);
  };

  // Cancel: keep the active filters and discard the pending metric change by
  // remounting the metrics list back to the currently applied selection.
  const handleCancelMetricChange = () => {
    setConfirmModalVisible(false);
    setPendingMetrics([]);
    setPendingFilterConflicts([]);
    setMetricsRevertKey((k) => k + 1);
  };

  const validateConfig = useCallback(() => {
    const dateRange = dateRangeRef.current?.getDateRange?.();
    if (!dateRange) {
      message.error('Please select a date range');
      return null;
    }
    if (!checkedReports.length) {
      message.error('Please select at least one report');
      return null;
    }
    if (!checkedDimensions.length) {
      message.error('Please select at least one dimension');
      return null;
    }
    if (!checkedMetrics.length) {
      message.error('Please select at least one metric');
      return null;
    }
    return dateRange;
  }, [dateRangeRef, checkedReports, checkedDimensions, checkedMetrics]);

  const handleRun = async () => {
    const dateRange = validateConfig();
    if (!dateRange) return;

    const filters = filterRef.current?.getFilters?.();

    const transformedFilters = filters
      ? filters
          .filter(f => f.dimension && f.operator && (Array.isArray(f.values) ? f.values.length : f.values))
          .map(({ dimension, operator, values }) => {
            if (['isAnyOf', 'isNoneOf'].includes(operator)) {
              return { dimension, operator, values };
            }
            if (['contains', 'doesNotContains'].includes(operator)) {
              return { dimension, operator, pattern: values };
            }
            return null;
          })
          .filter(Boolean)
      : [];

    const params = {
      reports: checkedReports,
      dateRange: dateRange.preset,
      dateFrom: dateRange.dateFrom.format('YYYY-MM-DD'),
      dateTo: dateRange.dateTo.format('YYYY-MM-DD'),
      dimensions: checkedDimensions,
      metrics: checkedMetrics,
      filters: transformedFilters,
      timeZone: '+0000',
      email: selectedPublisherEmail
        ? selectedPublisherEmail
        : (isAdmin ? 'admin' : userEmail),
    };

    await onRun(params);
  };

  return {
    formKey,

    allMetrics,
    allDimensions,
    checkedReports,
    checkedDimensions,
    checkedMetrics,
    disabledDimensions,
    disabledMetrics,
    disabledFilters,

    availableDimensions,
    fetchValueOptions,

    sortingOrderQueue,
    columnOrderQueue,
    moveSortingField,
    moveColumnField,
    handleApplySortingOrder,
    handleApplyColumnOrder,
    toggleSortingDirection,

    handleReportTypesChange,
    handleDimensionsChange,
    handleMetricsChange,
    handleRun,
    validateConfig,

    confirmModalVisible,
    setConfirmModalVisible,
    handleConfirmClearFilters,
    handleCancelMetricChange,
    pendingFilterConflicts,
    metricsRevertKey,
  };
};

export default useReportsForm;
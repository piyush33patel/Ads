import { useState, useCallback } from 'react';
import { message } from 'antd';
import dayjs from 'dayjs';
import { useLazyGetAnalyticsV2Query } from '../store/analyticsApi';

export const useAnalytics = () => {
  const [analyticsData, setAnalyticsData] = useState(null);
  const [isLoading, setIsLoading] = useState(false);

  // RTK Query hook
  const [getAnalytics, { isLoading: isApiLoading }] = useLazyGetAnalyticsV2Query();

  const formatDateForDisplay = (value) => {
    if (!value) return value;
    const parsed = dayjs(value);
    if (parsed.isValid()) {
      return parsed.format('MM/DD/YYYY');
    }
    const fallback = dayjs(value, ['YYYY-MM-DD', 'YYYY-MM']);
    return fallback.isValid() ? fallback.format('MM/DD/YYYY') : value;
  };

  const transformAnalyticsData = (rawData = [], dimensions = []) => {
    if (!Array.isArray(rawData) || rawData.length === 0) {
      return rawData;
    }

    const dateLikeDimensions = dimensions.filter((dim) => {
      if (!dim) return false;
      const lower = dim.toLowerCase();
      return lower.includes('date') || lower === 'month';
    });

    if (dateLikeDimensions.length === 0) {
      return rawData;
    }

    return rawData.map((row) => {
      const newRow = { ...row };
      dateLikeDimensions.forEach((dim) => {
        if (newRow[dim]) {
          newRow[dim] = formatDateForDisplay(newRow[dim]);
        }
      });
      return newRow;
    });
  };

  const runAnalytics = async (params) => {
    setIsLoading(true);

    try {
      const result = await getAnalytics(params).unwrap();
      const transformedResult = {
        ...result,
        data: transformAnalyticsData(result?.data, params?.dimensions),
      };
      setAnalyticsData(transformedResult);
      message.success('Analytics data loaded successfully');
      return true;
    } catch (err) {
      console.error('Analytics API error:', err);
      const errorMsg = err?.message || err?.data?.message || err?.error || 'Failed to load analytics data';
      message.error(errorMsg, 7);
      return false;
    } finally {
      setIsLoading(false);
    }
  };

  const normalizeOrderQueue = useCallback((queue = []) => {
    return queue
      .map((item) => {
        if (!item) return null;
        if (typeof item === 'string') {
          return { id: item, direction: 'asc' };
        }
        if (typeof item === 'object' && item.id) {
          return { id: item.id, direction: item.direction === 'desc' ? 'desc' : 'asc' };
        }
        return null;
      })
      .filter(Boolean);
  }, []);

  const compareValues = (aVal, bVal, fieldKey) => {
    if (aVal === bVal) return 0;
    if (aVal === undefined || aVal === null) return 1;
    if (bVal === undefined || bVal === null) return -1;
    if (typeof aVal === 'number' && typeof bVal === 'number') {
      return aVal - bVal;
    }

    if (fieldKey) {
      const lowerKey = fieldKey.toLowerCase();
      if (lowerKey === 'date' || lowerKey === 'month' || lowerKey === 'hour') {
        const dateA = new Date(aVal);
        const dateB = new Date(bVal);
        if (!isNaN(dateA.getTime()) && !isNaN(dateB.getTime())) {
          return dateA - dateB;
        }
      }
    }

    return aVal.toString().localeCompare(bVal.toString(), undefined, { sensitivity: 'base' });
  };

  const applySortingOrder = useCallback((queue = []) => {
    const normalizedQueue = normalizeOrderQueue(queue);
    if (!normalizedQueue.length) {
      message.info('Add at least one field to sort by.');
      return;
    }

    setAnalyticsData(prev => {
      if (!prev || !Array.isArray(prev.data)) {
        message.warning('Run a report before applying sorting.');
        return prev;
      }

      const sortedData = [...prev.data].sort((rowA, rowB) => {
        for (const { id: fieldId, direction } of normalizedQueue) {
          const [, fieldKey] = fieldId.split(':');
          const result = compareValues(rowA?.[fieldKey], rowB?.[fieldKey], fieldKey);
          if (result !== 0) {
            return direction === 'desc' ? -result : result;
          }
        }
        return 0;
      });

      message.success('Sorting order applied');
      return {
        ...prev,
        data: sortedData,
      };
    });
  }, [normalizeOrderQueue]);

  const setPreloadedData = useCallback((result) => {
    setAnalyticsData(result);
  }, []);

  return {
    analyticsData,
    isLoading: isLoading || isApiLoading,
    runAnalytics,
    applySortingOrder,
    setPreloadedData,
  };
}; 
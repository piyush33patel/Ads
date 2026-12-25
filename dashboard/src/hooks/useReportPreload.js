import { useMemo, useCallback, useRef } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';

/**
 * useReportPreload – reusable hook for pre-loading the Reports page.
 *
 * Any caller can navigate to `/reports` with location state shaped as:
 *   { reportPreload: { queryParams: {...}, result: {...} } }
 * and this hook will surface it to the Reports page.
 *
 * Returns:
 *  - isPreloaded:    boolean – whether preload data is present
 *  - formValues:     parsed form fields (reports, dimensions, metrics, dates, filters)
 *  - analyticsResult: the pre-fetched analytics data for the table
 *  - clearPreload:   call to clear location state (prevents re-trigger on remount)
 */
const useReportPreload = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const consumedRef = useRef(false);

  const preload = location.state?.reportPreload;
  const isPreloaded = !!preload && !consumedRef.current;

  const formValues = useMemo(() => {
    if (!preload?.queryParams) return null;

    const params = preload.queryParams;
    const reports = params.reports
      ? (Array.isArray(params.reports) ? params.reports : params.reports.split(','))
      : [];
    const dimensions = params.dimensions
      ? (Array.isArray(params.dimensions) ? params.dimensions : params.dimensions.split(','))
      : [];
    const metrics = params.metrics
      ? (Array.isArray(params.metrics) ? params.metrics : params.metrics.split(','))
      : [];
    const dateFrom = params.dateFrom || '';
    const dateTo = params.dateTo || '';

    let filters = [];
    if (params.filters) {
      try {
        const raw = typeof params.filters === 'string'
          ? JSON.parse(params.filters)
          : params.filters;
        if (Array.isArray(raw)) {
          filters = raw.map((f, i) => ({
            id: Date.now() + i,
            dimension: f.dimension,
            operator: f.operator,
            values: f.values || f.pattern || [],
            valueOptions: [],
          }));
        }
      } catch {
        // filters stay empty
      }
    }

    const dateRange = params.dateRange || 'custom';

    return { reports, dimensions, metrics, dateRange, dateFrom, dateTo, filters };
  }, [preload]);

  const analyticsResult = useMemo(() => {
    return preload?.result ?? null;
  }, [preload]);

  // Whether the preloaded report has a downloadable full-result CSV (serverless v2). Legacy reports
  // are not downloadable, so the Reports page disables CSV export for them.
  const downloadable = preload?.downloadable ?? false;

  const clearPreload = useCallback(() => {
    consumedRef.current = true;
    navigate(location.pathname, { replace: true, state: {} });
  }, [navigate, location.pathname]);

  return { isPreloaded, formValues, analyticsResult, downloadable, clearPreload };
};

export default useReportPreload;

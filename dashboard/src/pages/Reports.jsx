import { useRef, useState, useEffect, useCallback } from 'react';
import { Card, Alert, message } from 'antd';
import { useNavigate } from 'react-router-dom';
import ReportsForm from '../components/Reports/ReportsForm';
import AnalyticsTable from '../components/Reports/AnalyticsTable';
import { useAnalytics } from '../hooks/useAnalytics';
import useReportPreload from '../hooks/useReportPreload';
import { buildSheetsColumns } from '../utils/functions';
import { useSheetsExport, useSheetsExportResult } from '../hooks/useSheetsExport';
import { useReportCsvExport } from '../hooks/useReportCsvExport';

const validPresets = ['today', 'yesterday', 'last_7_days', 'last_14_days', 'last_30_days', 'month_to_date', 'last_month', 'year_to_date', 'custom'];

const Reports = () => {
  // refs to child components to retrieve data
  const dateRangeRef = useRef(null);
  const filterRef = useRef(null);

  const [ranDimensions, setRanDimensions] = useState([]);
  const [ranMetrics, setRanMetrics] = useState([]);
  const [columnOrder, setColumnOrder] = useState([]);
  // Whether the currently shown report has a downloadable full-result CSV. Fresh runs go through the
  // serverless (v2) path so they always do; a report loaded from history is downloadable only if it
  // was a serverless report (legacy reports have no single CSV).
  const [ranDownloadable, setRanDownloadable] = useState(true);

  // Custom hook for analytics logic
  const { analyticsData, isLoading, runAnalytics, applySortingOrder, setPreloadedData } = useAnalytics();
  const navigate = useNavigate();
  const { exportOrConnect, isExporting: isExportingSheets } = useSheetsExport();
  // Surfaces the "Open Sheet" notification after a connect-first export round trip
  useSheetsExportResult();

  // The serverless (v2) table is a bounded PREVIEW when the report is large: only the first rows are
  // shown here (sorting still applies to those rows client-side) and the full result is fetched from
  // S3 via a presigned download URL.
  const isPreviewTruncated = !!analyticsData?.previewTruncated;
  const { downloadReportCsv, isExportingCsv } = useReportCsvExport();

  // Pre-load support (from history or saved configs)
  const { isPreloaded, formValues, analyticsResult, downloadable, clearPreload } = useReportPreload();
  const [loadedConfig, setLoadedConfig] = useState(null);

  const handleLoadConfig = useCallback((queryParams) => {
    const parsed = {
      reports: queryParams.reports || [],
      dimensions: queryParams.dimensions || [],
      metrics: queryParams.metrics || [],
      dateRange: validPresets.includes(queryParams.dateRange) ? queryParams.dateRange : 'custom',
      dateFrom: queryParams.dateFrom || '',
      dateTo: queryParams.dateTo || '',
      filters: Array.isArray(queryParams.filters)
        ? queryParams.filters.map((f, i) => ({
            id: Date.now() + i,
            dimension: f.dimension,
            operator: f.operator,
            values: f.values || f.pattern || [],
            valueOptions: [],
          }))
        : [],
    };
    setLoadedConfig(parsed);
    message.success('Configuration loaded');
  }, []);

  const activeInitialValues = loadedConfig || formValues;

  useEffect(() => {
    if (isPreloaded && formValues && analyticsResult) {
      setPreloadedData(analyticsResult);
      setRanDimensions(formValues.dimensions);
      setRanMetrics(formValues.metrics);
      setRanDownloadable(!!downloadable);
      setColumnOrder([
        ...formValues.dimensions.map((d) => `dimension:${d}`),
        ...formValues.metrics.map((m) => `metric:${m}`),
      ]);
      clearPreload();
    }
  }, [isPreloaded, formValues, analyticsResult, downloadable, setPreloadedData, clearPreload]);

  const handleRun = async (params) => {
    const success = await runAnalytics(params);
    if (success) {
      setRanDimensions(params.dimensions);
      setRanMetrics(params.metrics);
      // Fresh runs use the serverless path, so the full-CSV download is always available.
      setRanDownloadable(true);
      setColumnOrder([
        ...params.dimensions.map((dimension) => `dimension:${dimension}`),
        ...params.metrics.map((metric) => `metric:${metric}`),
      ]);
    }
  };

  const handleApplySortingOrder = (orderQueue) => {
    // Sorting is applied client-side to the rows currently shown in the table (the preview when the
    // report is large). Download the full CSV for a complete, sorted result.
    applySortingOrder(orderQueue);
  };

  const handleApplyColumnOrder = (orderQueue = []) => {
    const normalized = orderQueue
      .map((item) => {
        if (!item) return null;
        if (typeof item === 'string') return item;
        if (typeof item === 'object' && item.id) return item.id;
        return null;
      })
      .filter(Boolean);

    if (!normalized.length) {
      message.info('Add fields to column order first.');
      return;
    }

    setColumnOrder(normalized);
    message.success('Column order applied');
  };

  // Export to CSV. The on-screen table is only a preview, so for real accounts this downloads the
  // FULL result straight from S3 via a presigned URL (leveraging the serverless path's ability to
  // serve reports larger than the legacy row cap). The demo account keeps the client-side export of
  // the masked preview; legacy reports (not downloadable) prompt a re-run. See useReportCsvExport.
  const handleExportCsv = useCallback(() => {
    if (!analyticsData?.data || analyticsData.data.length === 0) {
      message.error('There is no data to export');
      return;
    }
    downloadReportCsv({
      correlationId: analyticsData?.correlationId,
      downloadable: ranDownloadable,
      data: analyticsData.data,
      columnOrder,
    });
  }, [analyticsData?.data, analyticsData?.correlationId, ranDownloadable, columnOrder, downloadReportCsv]);

  const handleExportSheets = useCallback(() => {
    if (!analyticsData?.data || analyticsData.data.length === 0) {
      message.error('There is no data to export');
      return;
    }
    if (!analyticsData?.correlationId) {
      message.error('This report can no longer be exported — please re-run it');
      return;
    }
    exportOrConnect({
      type: 'report',
      origin: '/reports',
      payload: {
        correlationId: analyticsData.correlationId,
        columns: buildSheetsColumns(columnOrder),
      },
    });
  }, [analyticsData?.data, analyticsData?.correlationId, columnOrder, exportOrConnect]);

  return (
    <div style={{ padding: '10px 10px 10px' }}>
      <ReportsForm
        onRun={handleRun}
        loading={isLoading}
        dateRangeRef={dateRangeRef}
        filterRef={filterRef}
        onExportCsv={handleExportCsv}
        onExportSheets={handleExportSheets}
        isExportingSheets={isExportingSheets}
        isExportingCsv={isExportingCsv}
        onHistory={() => navigate('/reports/history')}
        onApplySortingOrder={handleApplySortingOrder}
        onApplyColumnOrder={handleApplyColumnOrder}
        initialValues={activeInitialValues}
        onLoadConfig={handleLoadConfig}
      />

      {isPreviewTruncated && !isLoading && (
        <Alert
          type="warning"
          showIcon
          style={{ marginBottom: 12, borderRadius: 12 }}
          message={
            <span>
              Displaying only the first 1,000 rows. To view the complete dataset please{' '}
              <a
                onClick={() => {
                  if (!isExportingCsv) handleExportCsv();
                }}
                style={{
                  fontWeight: 600,
                  textDecoration: 'underline',
                  cursor: isExportingCsv ? 'default' : 'pointer',
                }}
              >
                export the report
              </a>
              .
            </span>
          }
        />
      )}

      <Card
        style={{
          minHeight: 240,
          background: '#fff',
          border: '1px solid #e6e9ee',
          borderRadius: 16,
        }}
        styles={{ body: { padding: 24 } }}
      >
        <AnalyticsTable
          data={analyticsData?.data}
          totals={analyticsData?.totals}
          dimensions={ranDimensions}
          metrics={ranMetrics}
          columnOrder={columnOrder}
          loading={isLoading}
          correlationId={analyticsData?.correlationId}
          previewTruncated={isPreviewTruncated}
        />
      </Card>
    </div>
  );
};

export default Reports; 
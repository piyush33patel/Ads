import { useState, useEffect, useCallback, useRef } from 'react';
import { useSelector } from 'react-redux';
import { Button, Modal, Typography, Divider, Switch, Space } from 'antd';
import { FilterOutlined, TableOutlined, SettingOutlined, InfoCircleOutlined, PlayCircleOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { DEEP_BLUE } from '../theme';
import { SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS } from '../constants';
import PresetDateRangePicker from '../components/PresetDateRangePicker';
import PrebidDailyPerformance from '../charts/PrebidDailyPerformance';
import PrebidBidderPerformance from '../charts/PrebidBidderPerformance';
import PrebidBidderPieChart from '../charts/PrebidBidderPieChart';
import PrebidTimeToRespond from '../charts/PrebidTimeToRespond';
import UserIdsPerformance from '../charts/UserIdsPerformance';
import { useLazyGetAnalyticsV1Query } from '../store/analyticsApi';
import { PREBID_INSIGHTS_FILTERS } from '../constants/reports';
import FilterBuilder from '../components/FilterBuilder';
import MetricColorSettings from '../components/MetricColorSettings';
import { loadColorConfig, saveColorConfig } from '../constants/colorConfig';
import { useSheetsExportResult } from '../hooks/useSheetsExport';
import { useAuth } from '../hooks/useAuth';

const { Title } = Typography;

const CHART_CONFIG = {
  common: {
    reports: ['prebid_insights'],
  },
  dailyPerformance: {
    dimensions: ['date'],
    metrics: ['adRequests', 'bidRequests', 'bidResponses'],
  },
  bidderPerformance: {
    dimensions: ['bidderCode'],
    metrics: ['bidRequests', 'bidResponses', 'bidRate', 'impressions', 'winRate'],
  },
  timeToRespond: {
    dimensions: ['bidderCode'],
    metrics: ['avgTimeToRespond', ...(SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? ['p99TimeToRespond', 'p95TimeToRespond', 'p90TimeToRespond'] : [])],
  },
  userIds: {
    dimensions: ['userId'],
    metrics: ['userIdSent'],
  },
};

const PrebidInsights = () => {
  const [dateRange, setDateRange] = useState({
    dateFrom: dayjs().subtract(7, 'day').startOf('day'),
    dateTo: dayjs().subtract(1, 'day').endOf('day'),
  });
  const [pendingDateRange, setPendingDateRange] = useState(dateRange);
  const { userEmail } = useAuth();
  const { isAdmin, isPublisherMode, selectedPublisherEmail, reportFilterOptions } = useSelector((state) => state.auth);
  // Surfaces the "Open Sheet" notification after a connect-first export round trip
  useSheetsExportResult();

  const [getDailyData, { data: dailyData, isFetching: isFetchingDaily, isError: isErrorDaily }] = useLazyGetAnalyticsV1Query();
  const [getBidderData, { data: bidderData, isFetching: isFetchingBidder, isError: isErrorBidder }] = useLazyGetAnalyticsV1Query();
  const [getTimeToRespondData, { data: timeToRespondData, isFetching: isFetchingTimeToRespond, isError: isErrorTimeToRespond }] = useLazyGetAnalyticsV1Query();
  const [getUserIdsData, { data: userIdsData, isFetching: isFetchingUserIds, isError: isErrorUserIds }] = useLazyGetAnalyticsV1Query();

  const [tableMode, setTableMode] = useState(() => {
    try { return localStorage.getItem('prebidInsightsTableMode') === 'true'; }
    catch { return false; }
  });
  const [dailyDimension, setDailyDimension] = useState('date');
  const [ttrDimension, setTtrDimension] = useState('bidderCode');
  const [userIdDimension, setUserIdDimension] = useState('userId');
  const [isFilterModalVisible, setIsFilterModalVisible] = useState(false);
  const [isSettingsModalVisible, setIsSettingsModalVisible] = useState(false);
  const [colorConfig, setColorConfig] = useState(() => loadColorConfig());
  const [appliedFilters, setAppliedFilters] = useState({});
  const [modalFilters, setModalFilters] = useState({});

  const fetchValueOptions = useCallback((dimension) => {
    return reportFilterOptions[dimension] || [];
  }, [reportFilterOptions]);

  const dailyDimensionRef = useRef(dailyDimension);
  dailyDimensionRef.current = dailyDimension;

  const ttrDimensionRef = useRef(ttrDimension);
  ttrDimensionRef.current = ttrDimension;

  const userIdDimensionRef = useRef(userIdDimension);
  userIdDimensionRef.current = userIdDimension;

  const fetchData = useCallback(async (fromDate, toDate, filters, chartsToUpdate = ['dailyPerformance', 'bidderPerformance', 'timeToRespond', 'userIds'], overrides = {}) => {
    const emailForApi = isPublisherMode ? selectedPublisherEmail : (isAdmin ? 'admin' : userEmail);
    if (!emailForApi) return;

    const commonParams = {
      dateFrom: fromDate.format('YYYY-MM-DD'),
      dateTo: toDate.format('YYYY-MM-DD'),
      email: emailForApi,
    };
    
    if (chartsToUpdate.includes('dailyPerformance')) {
      const dimension = overrides.dailyDimension || dailyDimensionRef.current;
      getDailyData({ ...commonParams, ...CHART_CONFIG.common, dimensions: [dimension], metrics: CHART_CONFIG.dailyPerformance.metrics, filters: filters.dailyPerformance || [] });
    }
    if (chartsToUpdate.includes('bidderPerformance')) {
      getBidderData({ ...commonParams, ...CHART_CONFIG.common, ...CHART_CONFIG.bidderPerformance, filters: filters.bidderPerformance || [] });
    }
    if (chartsToUpdate.includes('timeToRespond')) {
      const dim = overrides.ttrDimension || ttrDimensionRef.current;
      const dimensions = dim === 'bidderCode' ? ['bidderCode'] : ['bidderCode', dim];
      getTimeToRespondData({ ...commonParams, ...CHART_CONFIG.common, dimensions, metrics: CHART_CONFIG.timeToRespond.metrics, filters: filters.timeToRespond || [] });
    }
    if (chartsToUpdate.includes('userIds')) {
      const dim = overrides.userIdDimension || userIdDimensionRef.current;
      const dimensions = dim === 'userId' ? ['userId'] : ['userId', dim];
      getUserIdsData({ ...commonParams, ...CHART_CONFIG.common, dimensions, metrics: CHART_CONFIG.userIds.metrics, filters: filters.userIds || [] });
    }

  }, [userEmail, isAdmin, isPublisherMode, selectedPublisherEmail, getDailyData, getBidderData, getTimeToRespondData, getUserIdsData]);

  const appliedFiltersRef = useRef(appliedFilters);
  appliedFiltersRef.current = appliedFilters;

  // Date-range changes are applied via the Run button rather than auto-fetched, so the
  // identity effect below reads the committed range through a ref instead of depending on it.
  const dateRangeRef = useRef(dateRange);
  dateRangeRef.current = dateRange;

  // Load on mount and whenever the API identity changes — entering/leaving publisher mode,
  // switching the impersonated publisher, or isAdmin resolving. (Waits for isAdmin so admins
  // resolve to 'admin' rather than briefly to their own email.) Without re-firing on identity
  // change, switching modes left stale/empty data on screen until a full reload.
  useEffect(() => {
    if (isAdmin === null) return;
    const emailForApi = isPublisherMode ? selectedPublisherEmail : (isAdmin ? 'admin' : userEmail);
    if (!emailForApi) return;
    fetchData(dateRangeRef.current.dateFrom, dateRangeRef.current.dateTo, appliedFiltersRef.current);
  }, [userEmail, isAdmin, isPublisherMode, selectedPublisherEmail, fetchData]);


  const handleDateRangeChange = useCallback((from, to) => {
    setPendingDateRange({ dateFrom: from, dateTo: to });
  }, []);

  const handleRunReport = useCallback(() => {
    setDateRange(pendingDateRange);
    fetchData(pendingDateRange.dateFrom, pendingDateRange.dateTo, appliedFiltersRef.current);
  }, [pendingDateRange, fetchData]);

  const isFetchingAny = isFetchingDaily || isFetchingBidder || isFetchingTimeToRespond || isFetchingUserIds;
  const hasError = isErrorDaily || isErrorBidder || isErrorTimeToRespond || isErrorUserIds;
  const hasPendingDateChange =
    !pendingDateRange.dateFrom.isSame(dateRange.dateFrom) ||
    !pendingDateRange.dateTo.isSame(dateRange.dateTo);

  const handleDailyDimensionChange = useCallback((dimension) => {
    setDailyDimension(dimension);
    fetchData(dateRange.dateFrom, dateRange.dateTo, appliedFiltersRef.current, ['dailyPerformance'], { dailyDimension: dimension });
  }, [dateRange, fetchData]);

  const handleTtrDimensionChange = useCallback((dimension) => {
    setTtrDimension(dimension);
    fetchData(dateRange.dateFrom, dateRange.dateTo, appliedFiltersRef.current, ['timeToRespond'], { ttrDimension: dimension });
  }, [dateRange, fetchData]);

  const handleUserIdDimensionChange = useCallback((dimension) => {
    setUserIdDimension(dimension);
    fetchData(dateRange.dateFrom, dateRange.dateTo, appliedFiltersRef.current, ['userIds'], { userIdDimension: dimension });
  }, [dateRange, fetchData]);

  const handleTableModeToggle = useCallback((newTableMode) => {
    const nextTableMode = typeof newTableMode === 'boolean' ? newTableMode : !tableMode;
    setTableMode(nextTableMode);
    try { localStorage.setItem('prebidInsightsTableMode', String(nextTableMode)); } catch (e) { void e; }
    if (!nextTableMode) {
      if (dailyDimension === 'domain') {
        handleDailyDimensionChange('date');
      }
      if (userIdDimension !== 'userId') {
        handleUserIdDimensionChange('userId');
      }
    }
  }, [tableMode, dailyDimension, handleDailyDimensionChange, userIdDimension, handleUserIdDimensionChange]);

  const handleSaveColorConfig = useCallback((newConfig) => {
    setColorConfig(newConfig);
    saveColorConfig(newConfig);
  }, []);

  const showFilterModal = () => {
    setModalFilters(JSON.parse(JSON.stringify(appliedFilters)));
    setIsFilterModalVisible(true);
  };

  const handleFiltersChange = (chartKey, filters) => {
    setModalFilters(prev => ({
      ...prev,
      [chartKey]: filters,
    }));
  };

  const cloneFilterForChart = (filter, chartKey) => {
    const uniqueId = `${chartKey}-${filter.dimension || 'filter'}-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`;
    return {
      ...filter,
      id: uniqueId,
      values: Array.isArray(filter.values) ? [...filter.values] : filter.values,
      valueOptions: Array.isArray(filter.valueOptions)
        ? filter.valueOptions.map((option) =>
            typeof option === 'object' && option !== null ? { ...option } : option
          )
        : filter.valueOptions,
    };
  };

  const handleApplyFilterToAllCharts = (filterToApply) => {
    const { dimension, operator, values } = filterToApply || {};
    const hasValues = Array.isArray(values) ? values.length > 0 : !!values;
    if (!dimension || !operator || !hasValues) return;
  
    setModalFilters(currentModalFilters => {
      const newModalFilters = { ...currentModalFilters };
  
      for (const key in PREBID_INSIGHTS_FILTERS) {
        const chartDimensions = PREBID_INSIGHTS_FILTERS[key].dimensions.map(d => d.dimensionValue);
        if (chartDimensions.includes(dimension)) {
          const otherFilters = (newModalFilters[key] || []).filter(f => f.dimension !== dimension);
          const clonedFilter = cloneFilterForChart(filterToApply, key);
          newModalFilters[key] = [...otherFilters, clonedFilter];
        }
      }
      return newModalFilters;
    });
  };

  const handleApplyFilters = () => {
    const newFilters = {};
    const chartsToUpdate = [];
    for (const key in PREBID_INSIGHTS_FILTERS) {
      const rawFilters = modalFilters[key] || [];
        // Transform filters to the format expected by the API
        const transformed = rawFilters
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
          .filter(Boolean);
        newFilters[key] = transformed;
        
        if (JSON.stringify(transformed) !== JSON.stringify(appliedFilters[key] || [])) {
          chartsToUpdate.push(key);
        }
    }
    
    if (chartsToUpdate.length > 0) {
      fetchData(dateRange.dateFrom, dateRange.dateTo, newFilters, chartsToUpdate);
    }
    
    setAppliedFilters(newFilters);
    setIsFilterModalVisible(false);
  };

  return (
    <div style={{ padding: '24px 40px 40px' }}>
      <div
        style={{
          position: 'sticky',
          top: 0,
          zIndex: 10,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          background: '#fff',
          borderRadius: 12,
          padding: '12px 20px',
          marginBottom: 28,
          boxShadow: '0 1px 4px rgba(0, 0, 0, 0.06)',
          border: '1px solid #eee',
          flexWrap: 'wrap',
          gap: 12,
        }}
      >
        <Space size={12}>
          <PresetDateRangePicker onDateRangeChange={handleDateRangeChange} maxRangeDays={31} />
          <Button
            type="primary"
            icon={<PlayCircleOutlined />}
            onClick={handleRunReport}
            loading={isFetchingAny}
            disabled={!hasPendingDateChange && !hasError}
          >
            Run
          </Button>
        </Space>
        <Space size={16}>
          <div
            title="Table Mode"
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: 8,
              border: `1px solid ${tableMode ? DEEP_BLUE : '#d9d9d9'}`,
              borderRadius: 8,
              padding: '4px 12px',
              transition: 'border-color 0.2s',
            }}
            onClick={() => handleTableModeToggle()}
          >
            <TableOutlined style={{ fontSize: 14, color: tableMode ? DEEP_BLUE : '#aaa' }} />
            <Switch
              size="small"
              checked={tableMode}
              onChange={(checked, e) => {
                e.stopPropagation();
                handleTableModeToggle(checked);
              }}
            />
          </div>
          <Button icon={<FilterOutlined />} onClick={showFilterModal}>Filters</Button>
          <Button icon={<SettingOutlined />} onClick={() => setIsSettingsModalVisible(true)}></Button>
        </Space>
      </div>

      <Modal
        title="Manage Filters"
        open={isFilterModalVisible}
        onOk={handleApplyFilters}
        onCancel={() => setIsFilterModalVisible(false)}
        width={800}
        okText="Apply"
      >
        {Object.entries(PREBID_INSIGHTS_FILTERS).map(([key, config]) => {
          const dimensionsForFilterBuilder = config.dimensions.map(d => ({
            value: d.dimensionValue,
            label: d.dimensionLabel,
          }));
          return (
            <div key={key}>
              <Title level={5}>{config.title}</Title>
              <FilterBuilder
                dimensions={dimensionsForFilterBuilder}
                filterConfig={config.dimensions}
                fetchValueOptions={fetchValueOptions}
                initialFilters={modalFilters[key] || []}
                onFiltersChange={(filters) => handleFiltersChange(key, filters)}
                onApplyFilterToAll={handleApplyFilterToAllCharts}
                enableApplyToAll
              />
              <Divider />
            </div>
          );
        })}
      </Modal>

      <MetricColorSettings
        open={isSettingsModalVisible}
        onClose={() => setIsSettingsModalVisible(false)}
        config={colorConfig}
        onSave={handleSaveColorConfig}
      />

      <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 20, color: 'rgba(0, 0, 0, 0.45)', fontSize: 12.5 }}>
        <InfoCircleOutlined style={{ fontSize: 13 }} />
        <span>Metrics on this page are calculated from a sample of traffic.</span>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
        <PrebidDailyPerformance data={dailyData?.data} tableMode={tableMode} activeDimension={dailyDimension} onDimensionChange={handleDailyDimensionChange} isFetching={isFetchingDaily} dateRange={dateRange} filters={appliedFilters.dailyPerformance} colorConfig={colorConfig} />
        <PrebidBidderPerformance data={bidderData?.data} tableMode={tableMode} isFetching={isFetchingBidder} dateRange={dateRange} filters={appliedFilters.bidderPerformance} colorConfig={colorConfig} />
        {!tableMode && (
          <PrebidBidderPieChart data={bidderData?.data} tableMode={tableMode} isFetching={isFetchingBidder} />
        )}
        <PrebidTimeToRespond data={timeToRespondData?.data} tableMode={tableMode} activeDimension={ttrDimension} onDimensionChange={handleTtrDimensionChange} isFetching={isFetchingTimeToRespond} dateRange={dateRange} filters={appliedFilters.timeToRespond} colorConfig={colorConfig} />
        <UserIdsPerformance data={userIdsData?.data} tableMode={tableMode} activeDimension={userIdDimension} onDimensionChange={handleUserIdDimensionChange} isFetching={isFetchingUserIds} dateRange={dateRange} filters={appliedFilters.userIds} colorConfig={colorConfig} />
      </div>
    </div>
  );
};

export default PrebidInsights;

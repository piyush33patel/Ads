import { useState } from 'react';
import { Card, Typography, Space } from 'antd';
import { BarChartOutlined } from '@ant-design/icons';
import { useSelector } from 'react-redux';
import { DEEP_BLUE } from '../../../theme';

import { METRIC_CONFIG, REPORT_TYPE_COLORS, REPORT_TYPE_ORDER } from './constants';
import { buildChartConfig, buildStackedChartConfig, STACKED_METRIC_KEYS } from './utils';
import { useOverallPerformanceData } from './useOverallPerformanceData';
import MetricPill from './MetricPill';
import PerformanceChart from './PerformanceChart';
import GrossToggleButton from '../GrossToggleButton';

const { Text } = Typography;

const OverallPerformance = () => {
  const [activeMetric, setActiveMetric] = useState('netRevenue');
  const [showGrossMode, setShowGrossMode] = useState(false);
  const selectedDateRange = useSelector((s) => s.dateRange.selectedDateRange);
  const { isAdmin, isPublisherMode } = useSelector((s) => s.auth);

  const {
    overallChartData,
    overallTotals,
    bidderTotals,
    dateBidderGrouped,
    comparisonChartData,
    comparisonTotals,
    comparisonActualDateRange,
    isInitialLoading,
    isFetching,
    isBusy,
    canToggleGross
  } = useOverallPerformanceData();

  const m = METRIC_CONFIG.find((mc) => mc.key === activeMetric);
  const activeYField = showGrossMode && canToggleGross && m?.grossKey ? m.grossKey : activeMetric;

  const totals = {
    ...overallTotals,
    impressions: bidderTotals.impressions,
    netRevenue:  bidderTotals.netRevenue,
    revenue:     bidderTotals.revenue,
    netCpm:      bidderTotals.netCpm,
    cpm:         bidderTotals.cpm,
  };

  const isStackedMetric = STACKED_METRIC_KEYS.has(activeMetric);
  const chartData = isStackedMetric ? dateBidderGrouped : overallChartData;
  const chartConfig = isStackedMetric
    ? buildStackedChartConfig(chartData, activeYField, comparisonChartData)
    : buildChartConfig(overallChartData, activeYField, comparisonChartData);
  const chartInstanceKey = `${selectedDateRange}-${activeMetric}-${activeYField}`;

  const hasComparison = comparisonChartData.length > 0;

  const formatComparisonLabel = () => {
    if (!comparisonActualDateRange) return '';
    const fmt = (d) => {
      const dt = new Date(d + 'T00:00:00');
      return dt.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
    };
    const { from, to } = comparisonActualDateRange;
    if (from === to) return fmt(from);
    return `${fmt(from)} - ${fmt(to)}`;
  };

  return (
    <Card
      style={{
        marginBottom: 24,
        borderRadius: 12,
        background: '#fff',
        boxShadow: '0 1px 4px rgba(0, 0, 0, 0.06)',
        border: '1px solid #eee',
      }}
      styles={{ body: { padding: '20px 24px' } }}
    >
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
        <Space size={8} align="center">
          <BarChartOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>Overall Performance</Text>
        </Space>
        <Space size={4}>
          <GrossToggleButton
            showGrossMode={showGrossMode}
            canToggleGross={canToggleGross}
            disabled={isBusy}
            onToggle={() => setShowGrossMode((prev) => !prev)}
          />
        </Space>
      </div>

      {/* Metric pills */}
      <div style={{ display: 'flex', gap: 8, marginBottom: 24, flexWrap: 'wrap' }}>
        {METRIC_CONFIG.filter((m) => !m.adminOnly || (isAdmin && !isPublisherMode)).map((m) => (
          <MetricPill
            key={m.key}
            metric={m}
            isActive={activeMetric === m.key}
            totals={totals}
            comparisonTotals={comparisonTotals}
            showGrossMode={showGrossMode}
            canToggleGross={canToggleGross}
            disabled={isBusy}
            onClick={() => setActiveMetric(m.key)}
          />
        ))}
      </div>

      <PerformanceChart
        key={chartInstanceKey}
        chartData={chartData}
        chartConfig={chartConfig}
        isInitialLoading={isInitialLoading}
        isFetching={isFetching}
      />

      {/* Legend */}
      <div style={{ display: 'flex', alignItems: 'center', gap: 20, marginTop: 12, flexWrap: 'wrap', fontSize: 13 }}>
        {isStackedMetric && REPORT_TYPE_ORDER.map((name) => (
          <span key={name} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
            <span style={{ display: 'inline-block', width: 10, height: 10, borderRadius: 2, background: REPORT_TYPE_COLORS[name] }} />
            <span style={{ color: '#555' }}>{name}</span>
          </span>
        ))}
        {hasComparison && (
          <span style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
            <svg width="20" height="10" viewBox="0 0 20 10">
              <line x1="0" y1="5" x2="20" y2="5" stroke="#F5A623" strokeWidth="1.5" strokeDasharray="4 3" />
            </svg>
            <span style={{ color: '#888' }}>Compared to: {formatComparisonLabel()}</span>
          </span>
        )}
      </div>
    </Card>
  );
};

export default OverallPerformance;

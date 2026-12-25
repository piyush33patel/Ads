import { useState, useMemo } from 'react';
import { Card, Typography, Space } from 'antd';
import { DEEP_BLUE } from '../../../theme';

import { usePerformanceMetricsData } from './usePerformanceMetricsData';
import { useBreakdownColumns } from './useBreakdownColumns.jsx';
import DimensionTabs from './DimensionTabs';
import SortControls from './SortControls';
import BreakdownTable from './BreakdownTable';
import GrossToggleButton from '../GrossToggleButton';

const { Text } = Typography;

const PerformanceMetricsBreakdown = () => {
  const [dimension,      setDimension]      = useState('sites');
  const [sortBy,         setSortBy]         = useState('revenue');
  const [sortOrder,      setSortOrder]      = useState('descend');
  const [selectedRowKey, setSelectedRowKey] = useState(null);
  const [showGrossMode,  setShowGrossMode]  = useState(false);

  const { rawData, availableMetrics, maxRev, activeDim, activeInitialLoading, activeBusy, canToggleGross } =
    usePerformanceMetricsData({ dimension, showGrossMode });

  // If the currently sorted column has no data, fall back to the first available
  const effectiveSortBy = useMemo(
    () => (availableMetrics.some((m) => m.key === sortBy) ? sortBy : (availableMetrics[0]?.key ?? 'revenue')),
    [availableMetrics, sortBy],
  );

  const sortedData = useMemo(() => {
    const sorted = [...rawData].sort((a, b) => {
      const aVal = a[effectiveSortBy];
      const bVal = b[effectiveSortBy];
      if (typeof aVal === 'number' && typeof bVal === 'number') return aVal - bVal;
      return String(aVal).localeCompare(String(bVal));
    });
    return sortOrder === 'descend' ? sorted.reverse() : sorted;
  }, [rawData, effectiveSortBy, sortOrder]);

  const columns = useBreakdownColumns({
    activeDim,
    dimension,
    maxRev,
    effectiveSortBy,
    sortOrder,
    showGrossMode,
    availableMetrics,
  });

  const handleTableChange = (_, __, sorter) => {
    if (sorter?.columnKey) {
      setSortBy(sorter.columnKey);
      setSortOrder(sorter.order === 'ascend' ? 'ascend' : 'descend');
    }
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
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
        <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>
          Performance Metrics Breakdown
        </Text>
        <Space size={4}>
          <GrossToggleButton
            showGrossMode={showGrossMode}
            canToggleGross={canToggleGross}
            disabled={activeBusy}
            onToggle={() => setShowGrossMode((prev) => !prev)}
          />
        </Space>
      </div>

      <DimensionTabs activeDimension={dimension} onChange={setDimension} disabled={activeBusy} />

      <SortControls
        effectiveSortBy={effectiveSortBy}
        sortOrder={sortOrder}
        availableMetrics={availableMetrics}
        showGrossMode={showGrossMode}
        disabled={activeBusy}
        onSortByChange={setSortBy}
        onSortOrderToggle={() => setSortOrder((o) => (o === 'descend' ? 'ascend' : 'descend'))}
      />

      <BreakdownTable
        columns={columns}
        dataSource={sortedData}
        loading={activeInitialLoading && sortedData.length === 0}
        selectedRowKey={selectedRowKey}
        onRowClick={setSelectedRowKey}
        onChange={handleTableChange}
      />
    </Card>
  );
};

export default PerformanceMetricsBreakdown;

import { useState } from 'react';
import { Card, Typography, Space } from 'antd';
import { TeamOutlined } from '@ant-design/icons';
import { useSelector } from 'react-redux';
import { DEEP_BLUE } from '../../../theme';

import { useHomeDimensionQueries } from '../useHomeDimensionQueries';
import GrossToggleButton from '../GrossToggleButton';
import { DIMENSIONS } from './constants';
import DimensionChartCard from './DimensionChartCard';
import MetricToggle from './MetricToggle';

const { Text } = Typography;

const RevenueImpressionBreakdown = () => {
  const [metric,       setMetric]       = useState('revenue');
  const [showGrossMode, setShowGrossMode] = useState(false);
  const { isAdmin, isPublisherMode } = useSelector((s) => s.auth);

  const { dimensionDataMap, canToggleGross, isBusy } = useHomeDimensionQueries();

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
      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          marginBottom: 20,
          flexWrap: 'wrap',
          gap: 12,
        }}
      >
        <Space size={8} align="center">
          <TeamOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>
            Revenue and Impression Breakdown
          </Text>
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

      <MetricToggle metric={metric} showGrossMode={showGrossMode} onChange={setMetric} disabled={isBusy} showAdminMetrics={isAdmin && !isPublisherMode} />

      {/* Two-column grid of dimension charts */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, minmax(0, 1fr))', gap: 20 }}>
        {DIMENSIONS.map((dim) => (
          <DimensionChartCard
            key={dim.key}
            dimension={dim}
            metric={metric}
            showGrossMode={showGrossMode}
            rawData={dimensionDataMap[dim.key].displayRaw}
            isInitialLoading={dimensionDataMap[dim.key].isInitialLoading}
          />
        ))}
      </div>
    </Card>
  );
};

export default RevenueImpressionBreakdown;

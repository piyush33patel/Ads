import { useMemo } from 'react';
import { Card, Typography, Space } from 'antd';
import { Bar } from '@ant-design/plots';
import { useSelector } from 'react-redux';
import { DEEP_BLUE } from '../../../theme';
import { CHART_COLOR } from './constants';
import { transformBreakdownData } from './utils';

const { Text } = Typography;

const r2 = (n) => Math.round(n * 100) / 100;

/**
 * Single dimension sub-card showing a horizontal Bar chart for either
 * revenue or impressions broken down by a categorical field.
 *
 * @param {{ dimension, metric, showGrossMode, rawData, isInitialLoading }} props
 */
const DimensionChartCard = ({ dimension, metric, showGrossMode, rawData, isInitialLoading }) => {
  const selectedDomain = useSelector((s) => s.domain.selectedDomain);

  const chartData = useMemo(
    () => transformBreakdownData(rawData, dimension.categoryField, metric, showGrossMode, selectedDomain),
    [rawData, dimension.categoryField, metric, showGrossMode, selectedDomain],
  );

  const isShareMetric = metric === 'impressionShare' || metric === 'revenueShare';

  const tooltipName = (() => {
    if (metric === 'revenue')         return showGrossMode ? 'Revenue' : 'Net Revenue';
    if (metric === 'cpm')             return showGrossMode ? 'CPM' : 'Net CPM';
    if (metric === 'revenueShare')    return showGrossMode ? 'Revenue Share' : 'Net Revenue Share';
    if (metric === 'impressionShare') return 'Impression Share';
    return 'Impressions';
  })();

  const config = useMemo(() => ({
    data:    chartData,
    xField:  'category',
    yField:  'value',
    legend:  false,
    height:  280,
    autoFit: true,
    style: { fill: CHART_COLOR, maxWidth: 10 },
    axis:  { y: false },
    tooltip: {
      title: (d) => d.category,
      items: [
        {
          channel: 'y',
          name: tooltipName,
          valueFormatter: (v) => {
            if (isShareMetric) return `${r2(v)}%`;
            if (metric === 'revenue' || metric === 'cpm') return `$${r2(v)?.toLocaleString?.() ?? v}`;
            return String(v?.toLocaleString?.() ?? v);
          },
        },
      ],
    },
  }), [chartData, metric, tooltipName, isShareMetric]);

  const titleLabel = (() => {
    if (metric === 'revenue') {
      const prefix = showGrossMode ? 'Revenue' : 'Net Revenue';
      return dimension.label.replace('Revenue', prefix);
    }
    if (metric === 'cpm') {
      const prefix = showGrossMode ? 'CPM' : 'Net CPM';
      return dimension.label.replace('Revenue', prefix);
    }
    if (metric === 'revenueShare') {
      const prefix = showGrossMode ? 'Revenue Share' : 'Net Revenue Share';
      return dimension.label.replace('Revenue', prefix);
    }
    if (metric === 'impressionShare') {
      return dimension.label.replace('Revenue per', 'Impression Share per').replace('Revenue', 'Impression Share');
    }
    return dimension.label.replace('Revenue per', 'Impressions per').replace('Revenue', 'Impressions');
  })();

  return (
    <Card
      loading={isInitialLoading && chartData.length === 0}
      style={{
        borderRadius: 12,
        background: '#fff',
        boxShadow: '0 1px 4px rgba(0, 0, 0, 0.06)',
        border: '1px solid #eee',
        height: '100%',
      }}
      styles={{ body: { padding: '16px 20px' } }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
        <Space size={8} align="center">
          <dimension.Icon style={{ fontSize: 16, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 14, color: DEEP_BLUE }}>{titleLabel}</Text>
        </Space>
      </div>
      <div style={{ minHeight: 300, width: '100%', overflow: 'hidden' }}>
        {chartData.length > 0 ? (
          <Bar {...config} />
        ) : (
          <div style={{ height: 280, display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#999' }}>
            No data
          </div>
        )}
      </div>
    </Card>
  );
};

export default DimensionChartCard;

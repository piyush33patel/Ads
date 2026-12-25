import { useMemo, useState } from 'react';
import { Bar } from '@ant-design/plots';
import { Card, Empty, Space, Segmented, Typography, Table } from 'antd';
import { ClockCircleOutlined } from '@ant-design/icons';
import { DEEP_BLUE } from '../theme';
import { buildCsvMetadata } from '../utils/downloadCsv';
import ChartExportButton from '../components/ChartExportButton';
import { ChartSkeleton, TableSkeleton } from '../components/DataSkeleton';
import { SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS } from '../constants';
import { getColorForValue } from '../constants/colorConfig';

const { Text } = Typography;

const MIN_CHART_HEIGHT = 400;
const BAR_ROW_HEIGHT = 24;

const DIMENSION_TABS = [
  { value: 'bidderCode', label: 'Bidder' },
  { value: 'country', label: 'Country' },
  { value: 'deviceCategory', label: 'Device' },
  { value: 'browserCategory', label: 'Browser' },
  { value: 'operatingSystem', label: 'OS' },
  { value: 'domain', label: 'Domain' },
  { value: 'date', label: 'Date' },
];

const DIMENSION_LABELS = {
  bidderCode: 'Bidder',
  country: 'Country',
  deviceCategory: 'Device',
  browserCategory: 'Browser',
  operatingSystem: 'OS',
  domain: 'Domain',
  date: 'Date',
};

const PERCENTILE_TABLE_COLUMNS = [
  { title: 'P90 (ms)', dataIndex: 'p90TimeToRespond', key: 'p90', render: (v) => `${v ?? 0} ms`, sorter: (a, b) => (a.p90TimeToRespond || 0) - (b.p90TimeToRespond || 0) },
  { title: 'P95 (ms)', dataIndex: 'p95TimeToRespond', key: 'p95', render: (v) => `${v ?? 0} ms`, sorter: (a, b) => (a.p95TimeToRespond || 0) - (b.p95TimeToRespond || 0) },
  { title: 'P99 (ms)', dataIndex: 'p99TimeToRespond', key: 'p99', render: (v) => `${v ?? 0} ms`, sorter: (a, b) => (a.p99TimeToRespond || 0) - (b.p99TimeToRespond || 0) },
];

const PERCENTILE_METRIC_OPTIONS = [
  { value: 'p90TimeToRespond', label: 'P90' },
  { value: 'p95TimeToRespond', label: 'P95' },
  { value: 'p99TimeToRespond', label: 'P99' },
];

const METRIC_OPTIONS = [
  { value: 'avgTimeToRespond', label: 'Average' },
  ...(SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? PERCENTILE_METRIC_OPTIONS : []),
];

function lerpColor(ratio) {
  const hue = (1 - ratio) * 120;
  return `hsl(${hue}, 72%, 48%)`;
}

const PrebidTimeToRespond = ({ data, tableMode, activeDimension = 'bidderCode', onDimensionChange, isFetching = false, dateRange, filters, colorConfig }) => {
  const [selectedMetric, setSelectedMetric] = useState(METRIC_OPTIONS[0].value);

  const dimensionKey = activeDimension;
  const dimensionLabel = DIMENSION_LABELS[dimensionKey] || dimensionKey;
  const isBaseDimension = dimensionKey === 'bidderCode';

  const { chartData, minVal, maxVal } = useMemo(() => {
    if (!data || data.length === 0) {
      return { chartData: [], minVal: 0, maxVal: 1 };
    }
    const sorted = [...data].sort((a, b) => (a[dimensionKey] || '').localeCompare(b[dimensionKey] || ''));
    const values = sorted.map(d => d[selectedMetric] || 0);
    return {
      chartData: sorted,
      minVal: Math.min(...values),
      maxVal: Math.max(...values) || 1,
    };
  }, [data, selectedMetric, dimensionKey]);

  const chartHeight = Math.max(MIN_CHART_HEIGHT, chartData.length * BAR_ROW_HEIGHT);

  const tableColumns = useMemo(() => {
    const cols = [
      { title: 'Bidder', dataIndex: 'bidderCode', key: 'bidderCode', sorter: (a, b) => (a.bidderCode || '').localeCompare(b.bidderCode || '') },
    ];
    if (!isBaseDimension) {
      cols.push({ title: dimensionLabel, dataIndex: dimensionKey, key: dimensionKey, sorter: (a, b) => (a[dimensionKey] || '').localeCompare(b[dimensionKey] || '') });
    }
    cols.push({
      title: 'Average (ms)', dataIndex: 'avgTimeToRespond', key: 'avg',
      render: (v) => {
        const val = v ?? 0;
        const color = getColorForValue(val, colorConfig?.avgTimeToRespond);
        return <span style={color ? { color, fontWeight: 500 } : undefined}>{val} ms</span>;
      },
      sorter: (a, b) => (a.avgTimeToRespond || 0) - (b.avgTimeToRespond || 0),
    });
    if (SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS) {
      cols.push(...PERCENTILE_TABLE_COLUMNS);
    }
    return cols;
  }, [dimensionKey, dimensionLabel, isBaseDimension, colorConfig]);

  const config = useMemo(() => ({
    data: chartData,
    xField: dimensionKey,
    yField: selectedMetric,
    legend: false,
    height: chartHeight,
    autoFit: true,
    style: {
      maxWidth: 14,
      radiusTopRight: 3,
      radiusBottomRight: 3,
      fill: (datum) => {
        const val = datum[selectedMetric] || 0;
        const ratio = maxVal > minVal ? (val - minVal) / (maxVal - minVal) : 0;
        return lerpColor(ratio);
      },
    },
    axis: {
      y: { title: null },
      x: { title: null },
    },
    label: {
      text: (d) => `${d[selectedMetric] ?? 0} ms`,
      position: 'right',
      style: { fontSize: 11, fill: '#555' },
    },
    tooltip: {
      title: (d) => d[dimensionKey],
      items: [
        (d) => ({ name: 'Avg time to respond', value: `${d.avgTimeToRespond ?? 0} ms` }),
        ...(SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? [
          (d) => ({ name: 'P90', value: `${d.p90TimeToRespond ?? 0} ms` }),
          (d) => ({ name: 'P95', value: `${d.p95TimeToRespond ?? 0} ms` }),
          (d) => ({ name: 'P99', value: `${d.p99TimeToRespond ?? 0} ms` }),
        ] : []),
      ],
    },
  }), [chartData, selectedMetric, chartHeight, minVal, maxVal, dimensionKey]);

  return (
    <Card
      style={{
        borderRadius: 12,
        background: '#fff',
        boxShadow: '0 1px 4px rgba(0, 0, 0, 0.06)',
        border: '1px solid #eee',
      }}
      styles={{ body: { padding: '20px 24px' } }}
    >
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
        <Space size={8} align="center">
          <ClockCircleOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>Time to Respond</Text>
        </Space>
        {tableMode && chartData.length > 0 && !isFetching && (
          <ChartExportButton
            title="Time to Respond"
            buildExport={() => ({
              headers: [
                'Bidder',
                ...(isBaseDimension ? [] : [dimensionLabel]),
                'Average (ms)',
                ...(SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? ['P90 (ms)', 'P95 (ms)', 'P99 (ms)'] : []),
              ],
              rows: chartData.map(r => [
                r.bidderCode,
                ...(isBaseDimension ? [] : [r[dimensionKey] || '']),
                r.avgTimeToRespond || 0,
                ...(SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? [r.p90TimeToRespond || 0, r.p95TimeToRespond || 0, r.p99TimeToRespond || 0] : []),
              ]),
              filename: `time-to-respond-${dimensionKey}.csv`,
              metadata: buildCsvMetadata({
                reportName: 'Time to Respond',
                metrics: ['Avg Time to Respond', ...(SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? ['P90', 'P95', 'P99'] : [])].join(', '),
                dimensions: isBaseDimension ? 'Bidder' : `Bidder, ${dimensionLabel}`,
                dateFrom: dateRange?.dateFrom?.format('YYYY-MM-DD'),
                dateTo: dateRange?.dateTo?.format('YYYY-MM-DD'),
                filters,
              }),
            })}
          />
        )}
      </div>
      <div style={{ marginBottom: 16 }}>
        {tableMode ? (
          <Segmented
            value={activeDimension}
            options={DIMENSION_TABS}
            onChange={onDimensionChange}
            disabled={isFetching}
          />
        ) : SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS ? (
          <Segmented
            value={selectedMetric}
            options={METRIC_OPTIONS}
            onChange={setSelectedMetric}
            disabled={isFetching}
          />
        ) : null}
      </div>
      {isFetching ? (tableMode ? <TableSkeleton /> : <ChartSkeleton />) : tableMode ? (
        chartData.length > 0 ? (
          <Table columns={tableColumns} dataSource={chartData} rowKey={(r) => isBaseDimension ? r.bidderCode : `${r.bidderCode}-${r[dimensionKey] || ''}`} size="small" pagination={{ defaultPageSize: 10, showSizeChanger: true, pageSizeOptions: [10, 20, 50, 100], size: 'small' }} />
        ) : (
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        )
      ) : chartData.length > 0 ? (
        <div style={{ height: chartHeight }}>
          <Bar {...config} />
        </div>
      ) : (
        <div style={{ height: MIN_CHART_HEIGHT, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        </div>
      )}
    </Card>
  );
};

export default PrebidTimeToRespond;

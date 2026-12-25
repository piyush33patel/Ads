import { useMemo } from 'react';
import { Line, Column } from '@ant-design/plots';
import { Card, Empty, Tooltip, Space, Typography, Table, Segmented } from 'antd';
import { QuestionCircleOutlined, LineChartOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { DEEP_BLUE } from '../theme';
import { buildCsvMetadata } from '../utils/downloadCsv';
import ChartExportButton from '../components/ChartExportButton';
import { ChartSkeleton, TableSkeleton } from '../components/DataSkeleton';
import { getColorForValue } from '../constants/colorConfig';

const { Text } = Typography;

const CHART_HEIGHT = 400;

const ALL_DIMENSION_TABS = [
  { value: 'date', label: 'Date' },
  { value: 'domain', label: 'Domain' },
  { value: 'deviceCategory', label: 'Device' },
  { value: 'browserCategory', label: 'Browser' },
  { value: 'operatingSystem', label: 'OS' },
];

const CHART_DIMENSION_TABS = ALL_DIMENSION_TABS.filter(t => t.value !== 'domain');

const DIMENSION_LABELS = {
  date: 'Date',
  domain: 'Domain',
  deviceCategory: 'Device',
  browserCategory: 'Browser',
  operatingSystem: 'OS',
};

const TYPE_ORDER = ['Ad requests', 'Bid requests', 'Bid responses'];
const TYPE_COLORS = {
  'Ad requests': '#1E3A8A',
  'Bid requests': '#2563EB',
  'Bid responses': '#06B6D4',
};

const PrebidDailyPerformance = ({ data, tableMode, activeDimension = 'date', onDimensionChange, isFetching = false, dateRange, filters, colorConfig }) => {
  const isDateDimension = activeDimension === 'date';
  const dimensionLabel = DIMENSION_LABELS[activeDimension] || activeDimension;
  const tabs = tableMode ? ALL_DIMENSION_TABS : CHART_DIMENSION_TABS;

  const { chartData, tableData } = useMemo(() => {
    if (!data || data.length === 0) {
      return { chartData: [], tableData: [] };
    }

    const aggregated = data.reduce((acc, item) => {
      const key = isDateDimension
        ? dayjs(item[activeDimension]).format('YYYY-MM-DD')
        : (item[activeDimension] || 'Unknown');

      if (!acc[key]) {
        acc[key] = { _key: key, adRequests: 0, bidRequests: 0, bidResponses: 0 };
      }
      acc[key].adRequests += item.adRequests || 0;
      acc[key].bidRequests += item.bidRequests || 0;
      acc[key].bidResponses += item.bidResponses || 0;
      return acc;
    }, {});

    const sorted = Object.values(aggregated).sort((a, b) => {
      if (isDateDimension) return dayjs(a._key).isAfter(dayjs(b._key)) ? 1 : -1;
      return b.adRequests - a.adRequests;
    });

    const chartData = sorted.flatMap(item => [
      { xValue: item._key, value: item.adRequests, type: 'Ad requests' },
      { xValue: item._key, value: item.bidRequests, type: 'Bid requests' },
      { xValue: item._key, value: item.bidResponses, type: 'Bid responses' },
    ]);

    return { chartData, tableData: sorted };
  }, [data, activeDimension, isDateDimension]);

  const tableColumns = useMemo(() => {
    const dimensionCol = {
      title: dimensionLabel,
      dataIndex: '_key',
      key: '_key',
      render: isDateDimension ? (v) => dayjs(v).format('MMM DD, YYYY') : undefined,
      sorter: (a, b) => a._key.localeCompare(b._key),
    };
    const prebidDensity = (r) => r.adRequests > 0 ? ((r.bidResponses / r.adRequests)) : 0;
    return [
      dimensionCol,
      { title: 'Ad Requests', dataIndex: 'adRequests', key: 'adRequests', render: (v) => v.toLocaleString(), sorter: (a, b) => a.adRequests - b.adRequests },
      { title: 'Bid Requests', dataIndex: 'bidRequests', key: 'bidRequests', render: (v) => v.toLocaleString(), sorter: (a, b) => a.bidRequests - b.bidRequests },
      { title: 'Bid Responses', dataIndex: 'bidResponses', key: 'bidResponses', render: (v) => v.toLocaleString(), sorter: (a, b) => a.bidResponses - b.bidResponses },
      {
        title: 'Prebid Density', key: 'prebidDensity',
        render: (_, r) => {
          const val = prebidDensity(r);
          const color = getColorForValue(val, colorConfig?.prebidDensity);
          return <span style={color ? { color, fontWeight: 500 } : undefined}>{val.toFixed(2)}</span>;
        },
        sorter: (a, b) => prebidDensity(a) - prebidDensity(b),
      },
    ];
  }, [dimensionLabel, isDateDimension, colorConfig]);

  const lineConfig = {
    data: chartData,
    xField: 'xValue',
    yField: 'value',
    seriesField: 'type',
    colorField: 'type',
    scale: {
      color: {
        domain: TYPE_ORDER,
        range: TYPE_ORDER.map(k => TYPE_COLORS[k]),
      },
    },
    style: { lineWidth: 2.5 },
    point: { shapeField: 'point', sizeField: 3 },
    legend: false,
    yAxis: {
      label: { formatter: (v) => `${(v / 1000).toFixed(0)}k` },
    },
    tooltip: {
      title: (d) => dayjs(d.xValue).format('MMM DD, YYYY'),
      items: [(d) => ({ name: d.type, value: d.value.toLocaleString() })],
    },
    interaction: { elementHighlight: { background: true } },
  };

  const columnConfig = {
    data: chartData,
    xField: 'xValue',
    yField: 'value',
    colorField: 'type',
    group: true,
    scale: {
      color: {
        domain: TYPE_ORDER,
        range: TYPE_ORDER.map(k => TYPE_COLORS[k]),
      },
    },
    style: { radiusTopLeft: 3, radiusTopRight: 3, maxWidth: 22 },
    legend: false,
    yAxis: {
      label: { formatter: (v) => `${(v / 1000).toFixed(0)}k` },
    },
    tooltip: {
      title: (d) => d.xValue,
      items: [(d) => ({ name: d.type, value: d.value.toLocaleString() })],
    },
    interaction: { elementHighlight: { background: true } },
  };

  const legendMarker = isDateDimension ? 'line' : 'square';

  const renderContent = () => {
    if (tableMode) {
      if (tableData.length > 0) {
        return <Table columns={tableColumns} dataSource={tableData} rowKey="_key" size="small" pagination={{ defaultPageSize: 10, showSizeChanger: true, pageSizeOptions: [10, 20, 50, 100], size: 'small' }} />;
      }
      return <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />;
    }
    if (chartData.length > 0) {
      return (
        <>
          <div style={{ height: CHART_HEIGHT }}>
            {isDateDimension ? <Line {...lineConfig} /> : <Column {...columnConfig} />}
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 20, marginTop: 12, flexWrap: 'wrap', fontSize: 13 }}>
            {TYPE_ORDER.map(name => (
              <span key={name} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                {legendMarker === 'square' ? (
                  <span style={{ display: 'inline-block', width: 10, height: 10, borderRadius: 2, background: TYPE_COLORS[name] }} />
                ) : (
                  <span style={{ display: 'inline-block', width: 14, borderTop: `2.5px solid ${TYPE_COLORS[name]}` }} />
                )}
                <span style={{ color: '#555' }}>{name}</span>
              </span>
            ))}
          </div>
        </>
      );
    }
    return (
      <div style={{ height: CHART_HEIGHT, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
        <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
      </div>
    );
  };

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
          <LineChartOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>Request & Response Trend</Text>
          <Tooltip
            overlayInnerStyle={{ width: 350 }}
            title={
              <div style={{ fontSize: '12px' }}>
                <p style={{ marginBottom: '4px' }}>
                  <b>Ad requests:</b> Total ad requests made.
                </p>
                <p style={{ marginBottom: '4px' }}>
                  <b>Bid requests:</b> Total bid requests sent to bidders.
                </p>
                <p style={{ marginBottom: '4px' }}>
                  <b>Bid responses:</b> Total responses received from bidders.
                </p>
                <p style={{ marginBottom: 0 }}>
                  <b>Prebid density:</b> (Bid responses / Ad requests)
                </p>
              </div>
            }
          >
            <QuestionCircleOutlined style={{ color: 'rgba(0, 0, 0, 0.45)', cursor: 'pointer' }} />
          </Tooltip>
        </Space>
        {tableMode && tableData.length > 0 && !isFetching && (
          <ChartExportButton
            title="Request & Response Trend"
            buildExport={() => ({
              headers: [dimensionLabel, 'Ad Requests', 'Bid Requests', 'Bid Responses', 'Prebid Density'],
              rows: tableData.map(r => [r._key, r.adRequests, r.bidRequests, r.bidResponses, r.adRequests > 0 ? (r.bidResponses / r.adRequests).toFixed(2) : '0.00']),
              filename: `request-response-trend-${activeDimension}.csv`,
              metadata: buildCsvMetadata({
                reportName: 'Request & Response Trend',
                metrics: 'Ad Requests, Bid Requests, Bid Responses, Prebid Density',
                dimensions: dimensionLabel,
                dateFrom: dateRange?.dateFrom?.format('YYYY-MM-DD'),
                dateTo: dateRange?.dateTo?.format('YYYY-MM-DD'),
                filters,
              }),
            })}
          />
        )}
      </div>
      <div style={{ marginBottom: 16 }}>
        <Segmented
          value={activeDimension}
          options={tabs}
          onChange={onDimensionChange}
          disabled={isFetching}
        />
      </div>
      {isFetching ? (tableMode ? <TableSkeleton /> : <ChartSkeleton />) : renderContent()}
    </Card>
  );
};

export default PrebidDailyPerformance;

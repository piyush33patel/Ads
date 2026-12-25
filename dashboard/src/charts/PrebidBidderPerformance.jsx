import { useMemo } from 'react';
import { DualAxes } from '@ant-design/plots';
import { Card, Empty, Tooltip, Space, Typography, Table } from 'antd';
import { QuestionCircleOutlined, BarChartOutlined } from '@ant-design/icons';
import { DEEP_BLUE } from '../theme';
import { buildCsvMetadata } from '../utils/downloadCsv';
import ChartExportButton from '../components/ChartExportButton';
import { ChartSkeleton, TableSkeleton } from '../components/DataSkeleton';
import { getColorForValue } from '../constants/colorConfig';

const { Text } = Typography;

const CHART_HEIGHT = 440;

const TYPE_ORDER = ['Bid requests', 'Bid responses', 'Impressions'];
const TYPE_COLORS = {
  'Bid requests': '#1E3A8A',
  'Bid responses': '#2563EB',
  'Impressions': '#06B6D4',
};
const RATE_COLORS = {
  'Bid rate': '#ff7a45',
  'Win rate': '#9254de',
};

const LEGEND_ITEMS = [
  ...TYPE_ORDER.map(name => ({ name, color: TYPE_COLORS[name], marker: 'square' })),
  { name: 'Bid rate', color: RATE_COLORS['Bid rate'], marker: 'line' },
  { name: 'Win rate', color: RATE_COLORS['Win rate'], marker: 'line' },
];

const PrebidBidderPerformance = ({ data, showOthers = false, tableMode, isFetching = false, dateRange, filters, colorConfig }) => {
  const MAX_BIDDERS = 15;

  const { barData, lineData } = useMemo(() => {
    if (!data || data.length === 0) {
      return { barData: [], lineData: [] };
    }

    const sortedBidders = [...data].sort(
      (a, b) => (b.bidRequests || 0) - (a.bidRequests || 0)
    );

    let processedData;
    if (sortedBidders.length > MAX_BIDDERS) {
      if (showOthers) {
        const topBidders = sortedBidders.slice(0, MAX_BIDDERS - 1);
        const otherBidders = sortedBidders.slice(MAX_BIDDERS - 1);
        const others = otherBidders.reduce(
          (acc, curr) => {
            acc.bidRequests += curr.bidRequests || 0;
            acc.bidResponses += curr.bidResponses || 0;
            acc.impressions += curr.impressions || 0;
            return acc;
          },
          { bidderCode: 'others', bidRequests: 0, bidResponses: 0, impressions: 0 }
        );
        others.bidRate = others.bidRequests > 0 ? (others.bidResponses / others.bidRequests) * 100 : 0;
        others.winRate = others.bidResponses > 0 ? (others.impressions / others.bidResponses) * 100 : 0;
        processedData = [...topBidders, others];
      } else {
        processedData = sortedBidders.slice(0, MAX_BIDDERS);
      }
    } else {
      processedData = sortedBidders;
    }

    const barData = processedData.flatMap(item => [
      { bidder: item.bidderCode, value: item.bidRequests || 0, type: 'Bid requests' },
      { bidder: item.bidderCode, value: item.bidResponses || 0, type: 'Bid responses' },
      { bidder: item.bidderCode, value: item.impressions || 0, type: 'Impressions' },
    ]);

    const lineData = processedData.map(item => ({
      bidder: item.bidderCode,
      bidRate: item.bidRate || 0,
      winRate: item.winRate || 0,
    }));

    return { barData, lineData };
  }, [data, showOthers]);

  const totals = useMemo(() => {
    if (!data || data.length === 0) return { bidRequests: 0, bidResponses: 0, impressions: 0 };
    return data.reduce((acc, item) => {
      acc.bidRequests += item.bidRequests || 0;
      acc.bidResponses += item.bidResponses || 0;
      acc.impressions += item.impressions || 0;
      return acc;
    }, { bidRequests: 0, bidResponses: 0, impressions: 0 });
  }, [data]);

  const bidderTableColumns = useMemo(() => {
    const pctVal = (val, total) => total > 0 ? ((val || 0) / total) * 100 : 0;
    const coloredCell = (value, configKey, suffix = '%') => {
      const color = getColorForValue(value, colorConfig?.[configKey]);
      return <span style={color ? { color, fontWeight: 500 } : undefined}>{value.toFixed(2)}{suffix}</span>;
    };
    return [
      { title: 'Bidder', dataIndex: 'bidderCode', key: 'bidderCode', sorter: (a, b) => a.bidderCode.localeCompare(b.bidderCode) },
      { title: 'Bid Requests', dataIndex: 'bidRequests', key: 'bidRequests', render: (v) => (v || 0).toLocaleString(), sorter: (a, b) => (a.bidRequests || 0) - (b.bidRequests || 0) },
      { title: 'Request Share', key: 'requestShare', render: (_, r) => coloredCell(pctVal(r.bidRequests, totals.bidRequests), 'requestShare'), sorter: (a, b) => (a.bidRequests || 0) - (b.bidRequests || 0) },
      { title: 'Bid Responses', dataIndex: 'bidResponses', key: 'bidResponses', render: (v) => (v || 0).toLocaleString(), sorter: (a, b) => (a.bidResponses || 0) - (b.bidResponses || 0) },
      { title: 'Response Share', key: 'responseShare', render: (_, r) => coloredCell(pctVal(r.bidResponses, totals.bidResponses), 'responseShare'), sorter: (a, b) => (a.bidResponses || 0) - (b.bidResponses || 0) },
      { title: 'Impressions', dataIndex: 'impressions', key: 'impressions', render: (v) => (v || 0).toLocaleString(), sorter: (a, b) => (a.impressions || 0) - (b.impressions || 0) },
      { title: 'Impression Share', key: 'impressionShare', render: (_, r) => coloredCell(pctVal(r.impressions, totals.impressions), 'impressionShare'), sorter: (a, b) => (a.impressions || 0) - (b.impressions || 0) },
      { title: 'Bid Rate', dataIndex: 'bidRate', key: 'bidRate', render: (v) => coloredCell(v || 0, 'bidRate'), sorter: (a, b) => (a.bidRate || 0) - (b.bidRate || 0) },
      { title: 'Win Rate', dataIndex: 'winRate', key: 'winRate', render: (v) => coloredCell(v || 0, 'winRate'), sorter: (a, b) => (a.winRate || 0) - (b.winRate || 0) },
    ];
  }, [totals, colorConfig]);

  const chartConfig = useMemo(() => {
    if (barData.length === 0) return {};

    return {
      xField: 'bidder',
      legend: false,
      children: [
        {
          data: barData,
          type: 'interval',
          yField: 'value',
          stack: true,
          colorField: 'type',
          scale: {
            color: {
              domain: TYPE_ORDER,
              range: TYPE_ORDER.map(k => TYPE_COLORS[k]),
            },
          },
          style: { radiusTopLeft: 3, radiusTopRight: 3, maxWidth: 22 },
          axis: { y: false },
          interaction: { elementHighlight: { background: true } },
        },
        {
          data: lineData,
          type: 'line',
          yField: 'bidRate',
          colorField: () => 'Bid rate',
          color: RATE_COLORS['Bid rate'],
          style: { lineWidth: 2 },
          axis: {
            y: {
              position: 'right',
              title: null,
              labelFormatter: (v) => `${v.toFixed(0)}%`,
            },
          },
          interaction: { tooltip: { marker: false } },
        },
        {
          data: lineData,
          type: 'line',
          yField: 'winRate',
          colorField: () => 'Win rate',
          color: RATE_COLORS['Win rate'],
          style: { lineWidth: 2 },
          axis: {
            y: {
              position: 'right',
              title: null,
              label: null,
              grid: null,
            },
          },
          interaction: { tooltip: { marker: false } },
        },
      ],
    };
  }, [barData, lineData]);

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
          <BarChartOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>Bidder Insights</Text>
          <Tooltip
            overlayInnerStyle={{ width: 350 }}
            title={
              <div style={{ fontSize: '12px' }}>
                <p style={{ marginBottom: '4px' }}>
                  <b>Bid requests:</b> Sum of requests sent to a bidder
                </p>
                <p style={{ marginBottom: '4px' }}>
                  <b>Bid responses:</b> All responses received from a bidder, one request for a slot can return mutliple bid responses
                </p>
                <p style={{ marginBottom: '4px' }}>
                  <b>Impressions:</b> Bid responses that won the auction
                </p>
                <p style={{ marginBottom: '4px' }}>
                  <b>Bid rate:</b> (Bid responses / Bid requests) * 100
                </p>
                <p style={{ marginBottom: 0 }}>
                  <b>Win rate:</b> (Impressions / Bid responses) * 100
                </p>
              </div>
            }
          >
            <QuestionCircleOutlined style={{ color: 'rgba(0, 0, 0, 0.45)', cursor: 'pointer' }} />
          </Tooltip>
        </Space>
        {tableMode && data?.length > 0 && !isFetching && (
          <ChartExportButton
            title="Bidder Insights"
            buildExport={() => {
              const pct = (val, total) => total > 0 ? (((val || 0) / total) * 100).toFixed(2) : '0.00';
              const sorted = [...data].sort((a, b) => (b.bidRequests || 0) - (a.bidRequests || 0));
              return {
                headers: ['Bidder', 'Bid Requests', 'Request Share (%)', 'Bid Responses', 'Response Share (%)', 'Impressions', 'Impression Share (%)', 'Bid Rate (%)', 'Win Rate (%)'],
                rows: sorted.map(r => [
                  r.bidderCode,
                  r.bidRequests || 0,
                  pct(r.bidRequests, totals.bidRequests),
                  r.bidResponses || 0,
                  pct(r.bidResponses, totals.bidResponses),
                  r.impressions || 0,
                  pct(r.impressions, totals.impressions),
                  (r.bidRate || 0).toFixed(2),
                  (r.winRate || 0).toFixed(2),
                ]),
                filename: 'bidder-insights.csv',
                metadata: buildCsvMetadata({
                  reportName: 'Bidder Insights',
                  metrics: 'Bid Requests, Bid Responses, Impressions, Bid Rate, Win Rate',
                  dimensions: 'Bidder',
                  dateFrom: dateRange?.dateFrom?.format('YYYY-MM-DD'),
                  dateTo: dateRange?.dateTo?.format('YYYY-MM-DD'),
                  filters,
                }),
              };
            }}
          />
        )}
      </div>
      {isFetching ? (tableMode ? <TableSkeleton /> : <ChartSkeleton />) : tableMode ? (
        data?.length > 0 ? (
          <Table
            columns={bidderTableColumns}
            dataSource={[...data].sort((a, b) => (b.bidRequests || 0) - (a.bidRequests || 0))}
            rowKey="bidderCode"
            size="small"
            pagination={{ defaultPageSize: 10, showSizeChanger: true, pageSizeOptions: [10, 20, 50, 100], size: 'small' }}
          />
        ) : (
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        )
      ) : barData.length > 0 ? (
        <>
          <div style={{ height: CHART_HEIGHT }}>
            <DualAxes {...chartConfig} />
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 20, marginTop: 12, flexWrap: 'wrap', fontSize: 13 }}>
            {LEGEND_ITEMS.map(({ name, color, marker }) => (
              <span key={name} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
                {marker === 'square' ? (
                  <span style={{ display: 'inline-block', width: 10, height: 10, borderRadius: 2, background: color }} />
                ) : (
                  <span style={{ display: 'inline-block', width: 14, borderTop: `2px solid ${color}` }} />
                )}
                <span style={{ color: '#555' }}>{name}</span>
              </span>
            ))}
          </div>
        </>
      ) : (
        <div style={{ height: CHART_HEIGHT, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        </div>
      )}
    </Card>
  );
};

export default PrebidBidderPerformance;

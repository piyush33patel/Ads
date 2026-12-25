import { useMemo } from 'react';
import { Pie } from '@ant-design/plots';
import { Card, Empty, Typography, Space, Table } from 'antd';
import { PieChartOutlined } from '@ant-design/icons';
import { DEEP_BLUE } from '../theme';
import ChartExportButton from '../components/ChartExportButton';
import { ChartSkeleton, TableSkeleton } from '../components/DataSkeleton';

const { Text } = Typography;

const CHART_HEIGHT = 450;

const PIE_PALETTE = [
  '#0B1C3F', '#1E3A8A', '#1D4ED8', '#2563EB', '#3B82F6',
  '#60A5FA', '#005BB5', '#0284C7', '#0EA5E9', '#38BDF8',
  '#00AACC', '#06B6D4', '#22D3EE', '#00D1C2', '#2DD4BF',
  '#5EEAD4', '#93C5FD', '#99F6E4',
];

const PrebidBidderPieChart = ({ data, showOthers = true, tableMode, isFetching = false }) => {
  const MAX_BIDDERS = 19;

  const chartData = useMemo(() => {
    if (!data || data.length === 0) {
      return [];
    }

    const aggregatedByBidder = data.reduce((acc, item) => {
      const bidder = item.bidderCode || 'unknown';
      if (!acc[bidder]) {
        acc[bidder] = {
          bidderCode: bidder,
          bidResponses: 0,
        };
      }
      acc[bidder].bidResponses += item.bidResponses || 0;
      return acc;
    }, {});

    const sortedBidders = Object.values(aggregatedByBidder).sort(
      (a, b) => b.bidResponses - a.bidResponses
    );

    let finalData;
    if (sortedBidders.length > MAX_BIDDERS) {
      if (showOthers) {
        const topBidders = sortedBidders.slice(0, MAX_BIDDERS - 1);
        const otherBidders = sortedBidders.slice(MAX_BIDDERS - 1);
        const others = otherBidders.reduce(
          (acc, curr) => {
            acc.bidResponses += curr.bidResponses;
            return acc;
          },
          { bidderCode: 'others', bidResponses: 0 }
        );
        finalData = [...topBidders, others];
      } else {
        finalData = sortedBidders.slice(0, MAX_BIDDERS);
      }
    } else {
      finalData = sortedBidders;
    }
    
    const reshuffledData = [];
    let i = 0;
    let j = finalData.length - 1;
    while (i <= j) {
      if (i === j) {
        reshuffledData.push(finalData[i]);
      } else {
        reshuffledData.push(finalData[i]);
        reshuffledData.push(finalData[j]);
      }
      i++;
      j--;
    }

    return reshuffledData;

  }, [data, showOthers]);
  
  const totalBidResponses = chartData.reduce((acc, curr) => acc + curr.bidResponses, 0);

  const config = {
    data: chartData,
    angleField: 'bidResponses',
    colorField: 'bidderCode',
    scale: {
      color: {
        range: PIE_PALETTE,
      },
    },
    radius: 0.9,
    label: {
      text: (d) => `${d.bidderCode}\n${((d.bidResponses / totalBidResponses) * 100).toFixed(1)}%`,
      position: 'outside'
    },
    tooltip: {
      title: (d) => d.bidderCode,
      items: [
        (d) => ({ name: 'Bid responses', value: d.bidResponses.toLocaleString() }),
        (d) => ({ name: 'Share', value: `${((d.bidResponses / totalBidResponses) * 100).toFixed(2)}%` }),
      ],
    },
    legend: {
      color: {
        title: false,
        position: 'right',
        rowPadding: 5,
      },
    },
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
          <PieChartOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>Bidder Responses</Text>
        </Space>
        {tableMode && chartData.length > 0 && !isFetching && (
          <ChartExportButton
            title="Bidder Responses"
            buildExport={() => {
              const sorted = [...chartData].sort((a, b) => b.bidResponses - a.bidResponses);
              return {
                headers: ['Bidder', 'Bid Responses', 'Share (%)'],
                rows: sorted.map(r => [r.bidderCode, r.bidResponses, totalBidResponses > 0 ? ((r.bidResponses / totalBidResponses) * 100).toFixed(2) : '0']),
                filename: 'bidder-responses.csv',
              };
            }}
          />
        )}
      </div>
      {isFetching ? (tableMode ? <TableSkeleton /> : <ChartSkeleton height={CHART_HEIGHT} />) : tableMode ? (
        chartData.length > 0 ? (
          <Table
            columns={[
              { title: 'Bidder', dataIndex: 'bidderCode', key: 'bidderCode', sorter: (a, b) => a.bidderCode.localeCompare(b.bidderCode) },
              { title: 'Bid Responses', dataIndex: 'bidResponses', key: 'bidResponses', render: (v) => v.toLocaleString(), sorter: (a, b) => a.bidResponses - b.bidResponses },
              { title: 'Share', key: 'share', render: (_, r) => `${totalBidResponses > 0 ? ((r.bidResponses / totalBidResponses) * 100).toFixed(2) : 0}%`, sorter: (a, b) => a.bidResponses - b.bidResponses },
            ]}
            dataSource={[...chartData].sort((a, b) => b.bidResponses - a.bidResponses)}
            rowKey="bidderCode"
            size="small"
            pagination={{ defaultPageSize: 10, showSizeChanger: true, pageSizeOptions: [10, 20, 50, 100], size: 'small' }}
          />
        ) : (
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        )
      ) : chartData.length > 0 ? (
        <div style={{ height: CHART_HEIGHT }}>
          <Pie {...config} />
        </div>
      ) : (
        <div style={{ height: CHART_HEIGHT, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        </div>
      )}
    </Card>
  );
};

export default PrebidBidderPieChart;

import { useMemo } from 'react';
import { Column } from '@ant-design/plots';
import { Card, Empty, Typography, Space, Table, Segmented } from 'antd';
import { IdcardOutlined } from '@ant-design/icons';
import { DEEP_BLUE } from '../theme';
import { buildCsvMetadata } from '../utils/downloadCsv';
import { getColorForValue } from '../constants/colorConfig';
import ChartExportButton from '../components/ChartExportButton';
import { ChartSkeleton, TableSkeleton } from '../components/DataSkeleton';

const { Text } = Typography;

const CHART_HEIGHT = 400;

const DIMENSION_TABS = [
  { value: 'userId', label: 'User ID' },
  { value: 'domain', label: 'Domain' },
  { value: 'country', label: 'Country' },
  { value: 'deviceCategory', label: 'Device' },
  { value: 'operatingSystem', label: 'OS' },
  { value: 'browserCategory', label: 'Browser' },
];

const DIMENSION_LABELS = {
  userId: 'User ID',
  domain: 'Domain',
  country: 'Country',
  deviceCategory: 'Device',
  operatingSystem: 'OS',
  browserCategory: 'Browser',
};

const UserIdsPerformance = ({ data, tableMode, activeDimension = 'userId', onDimensionChange, isFetching = false, dateRange, filters, colorConfig }) => {
  const isBaseDimension = activeDimension === 'userId';
  const dimensionLabel = DIMENSION_LABELS[activeDimension] || activeDimension;

  const chartData = useMemo(() => {
    if (!data || data.length === 0) return [];
    return [...data].sort((a, b) => (b.userIdSent || 0) - (a.userIdSent || 0));
  }, [data]);

  const pubcidAuctions = useMemo(
    () => chartData
      .filter((r) => (r.userId || '').toLowerCase() === 'pubcid.org')
      .reduce((sum, r) => sum + (r.userIdSent || 0), 0),
    [chartData],
  );

  const tableColumns = useMemo(() => {
    const cols = [
      { title: 'User ID', dataIndex: 'userId', key: 'userId', sorter: (a, b) => (a.userId || '').localeCompare(b.userId || '') },
    ];
    if (!isBaseDimension) {
      cols.push({
        title: dimensionLabel,
        dataIndex: activeDimension,
        key: activeDimension,
        sorter: (a, b) => (a[activeDimension] || '').localeCompare(b[activeDimension] || ''),
      });
    }
    cols.push({
      title: 'Number of Auctions',
      dataIndex: 'userIdSent',
      key: 'userIdSent',
      render: (v) => (v || 0).toLocaleString(),
      sorter: (a, b) => (a.userIdSent || 0) - (b.userIdSent || 0),
    });
    cols.push({
      title: 'Coverage',
      key: 'coverage',
      render: (_, r) => {
        const coverage = pubcidAuctions > 0 ? ((r.userIdSent || 0) / pubcidAuctions) * 100 : 0;
        const color = getColorForValue(coverage, colorConfig?.coverage);
        return <span style={color ? { color, fontWeight: 500 } : undefined}>{coverage.toFixed(2)}%</span>;
      },
      sorter: (a, b) => (a.userIdSent || 0) - (b.userIdSent || 0),
    });
    return cols;
  }, [activeDimension, dimensionLabel, isBaseDimension, pubcidAuctions, colorConfig]);

  const config = {
    data: chartData,
    xField: 'userId',
    yField: 'userIdSent',
    legend: false,
    style: { radiusTopLeft: 3, radiusTopRight: 3, maxWidth: 22, fill: '#1E3A8A' },
    yAxis: {
      title: { text: 'Number of auctions' },
      label: { formatter: (v) => `${(v / 1000).toFixed(0)}k` },
    },
    tooltip: {
      title: (d) => d.userId,
      items: [
        (d) => ({ name: 'Number of auctions', value: d.userIdSent.toLocaleString() }),
      ],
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
          <IdcardOutlined style={{ fontSize: 18, color: DEEP_BLUE }} />
          <Text strong style={{ fontSize: 16, color: DEEP_BLUE }}>User ID Module Performance</Text>
        </Space>
        {tableMode && chartData.length > 0 && !isFetching && (
          <ChartExportButton
            title="User ID Module Performance"
            buildExport={() => ({
              headers: isBaseDimension
                ? ['User ID', 'Number of Auctions', 'Coverage (%)']
                : ['User ID', dimensionLabel, 'Number of Auctions', 'Coverage (%)'],
              rows: chartData.map(r => {
                const coverage = (pubcidAuctions > 0 ? ((r.userIdSent || 0) / pubcidAuctions) * 100 : 0).toFixed(2);
                return isBaseDimension
                  ? [r.userId, r.userIdSent || 0, coverage]
                  : [r.userId, r[activeDimension] || '', r.userIdSent || 0, coverage];
              }),
              filename: `user-id-performance-${activeDimension}.csv`,
              metadata: buildCsvMetadata({
                reportName: 'User ID Module Performance',
                metrics: 'User ID Sent, Coverage',
                dimensions: isBaseDimension ? 'User ID' : `User ID, ${dimensionLabel}`,
                dateFrom: dateRange?.dateFrom?.format('YYYY-MM-DD'),
                dateTo: dateRange?.dateTo?.format('YYYY-MM-DD'),
                filters,
              }),
            })}
          />
        )}
      </div>
      {tableMode && (
        <div style={{ marginBottom: 16 }}>
          <Segmented
            value={activeDimension}
            options={DIMENSION_TABS}
            onChange={onDimensionChange}
            disabled={isFetching}
          />
        </div>
      )}
      {isFetching ? (tableMode ? <TableSkeleton /> : <ChartSkeleton />) : tableMode ? (
        chartData.length > 0 ? (
          <Table
            columns={tableColumns}
            dataSource={chartData}
            rowKey={(r) => isBaseDimension ? r.userId : `${r.userId}-${r[activeDimension] || ''}`}
            size="small"
            pagination={{ defaultPageSize: 10, showSizeChanger: true, pageSizeOptions: [10, 20, 50, 100], size: 'small' }}
          />
        ) : (
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        )
      ) : chartData.length > 0 ? (
        <div style={{ height: CHART_HEIGHT }}>
          <Column {...config} />
        </div>
      ) : (
        <div style={{ height: CHART_HEIGHT, display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
          <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} />
        </div>
      )}
    </Card>
  );
};

export default UserIdsPerformance;

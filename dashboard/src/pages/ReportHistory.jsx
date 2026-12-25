import React, { useMemo, useState } from 'react';
import { Card, Table, Typography, Breadcrumb, Button, Space, Divider, Tooltip, message } from 'antd';
import { Link, useNavigate } from 'react-router-dom';
import {
  LeftOutlined,
  DatabaseOutlined,
  CalendarOutlined,
  AppstoreOutlined,
  BarChartOutlined,
  FilterOutlined
} from '@ant-design/icons';
import { useGetAnalyticsHistoryListQuery, useLazyGetAnalyticsHistoryDetailQuery } from '../store/analyticsApi';
import { useApiEmail } from '../hooks/useApiEmail';
import { useAuth } from '../hooks/useAuth';
import { useReportCsvExport } from '../hooks/useReportCsvExport';
import { DEMO_EMAIL_ID } from '../constants';
import {
  formatReportType,
  formatDimension,
  formatMetric,
  formatFilterValue,
  formatDateString
} from '../utils/reportFormatters';

const { Title, Text } = Typography;

const ReportHistory = () => {
  const navigate = useNavigate();
  const apiEmail = useApiEmail();
  const { userEmail } = useAuth();
  const isDemo = userEmail === DEMO_EMAIL_ID;
  const { data, isLoading } = useGetAnalyticsHistoryListQuery(apiEmail);
  const [triggerGetDetail] = useLazyGetAnalyticsHistoryDetailQuery();
  const { downloadReportCsv } = useReportCsvExport();
  const [loadingRowId, setLoadingRowId] = useState(null);
  const [exportingRowId, setExportingRowId] = useState(null);

  const handleView = async (record) => {
    setLoadingRowId(record.correlationId);
    try {
      const result = await triggerGetDetail({ correlationId: record.correlationId, email: apiEmail }).unwrap();
      const queryParams = JSON.parse(record.queryParamsJson);
      navigate('/reports', {
        state: {
          reportPreload: { queryParams, result, downloadable: record.downloadable },
        },
      });
    } catch {
      message.error('Failed to load report details');
    } finally {
      setLoadingRowId(null);
    }
  };

  const buildColumnOrder = (queryParamsJson) => {
    try {
      const p = JSON.parse(queryParamsJson);
      const dims = Array.isArray(p.dimensions) ? p.dimensions : (p.dimensions ? p.dimensions.split(',') : []);
      const mets = Array.isArray(p.metrics) ? p.metrics : (p.metrics ? p.metrics.split(',') : []);
      return [...dims.map((d) => `dimension:${d}`), ...mets.map((m) => `metric:${m}`)];
    } catch {
      return [];
    }
  };

  // Export a report's full CSV straight from the history list, without opening it first. The shared
  // hook handles the presigned S3 download for real accounts; the demo account exports the masked
  // rows client-side, so for demo we fetch the report detail first to get those rows.
  const handleExportCsv = async (record) => {
    setExportingRowId(record.correlationId);
    try {
      const detail = isDemo
        ? await triggerGetDetail({ correlationId: record.correlationId, email: apiEmail }).unwrap()
        : null;
      await downloadReportCsv({
        correlationId: record.correlationId,
        downloadable: record.downloadable,
        data: detail?.data,
        columnOrder: buildColumnOrder(record.queryParamsJson),
      });
    } catch {
      message.error('Failed to export CSV');
    } finally {
      setExportingRowId(null);
    }
  };

  const columns = useMemo(() => [
    {
      title: 'Completion Time',
      dataIndex: 'createdAt',
      key: 'createdAt',
      render: (text) => {
        const d = new Date(text);
        const date = d.toLocaleDateString('en-US', { month: '2-digit', day: '2-digit', year: 'numeric' });
        const time = d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
        return `${date} ${time}`;
      },
      sorter: (a, b) => new Date(a.createdAt) - new Date(b.createdAt),
      defaultSortOrder: 'descend',
    },
    {
      title: 'Configuration',
      dataIndex: 'queryParamsJson',
      key: 'queryParamsJson',
      render: (jsonStr) => {
        try {
          const params = JSON.parse(jsonStr);
          const reports = params.reports ? params.reports.split(',') : [];
          let dimensions = params.dimensions || [];
          if (typeof dimensions === 'string') dimensions = dimensions.split(',');

          let metrics = params.metrics || [];
          if (typeof metrics === 'string') metrics = metrics.split(',');
          let filtersObj = [];
          if (params.filters) {
            try {
              filtersObj = JSON.parse(params.filters);
            } catch(e) {}
          }

          return (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '4px', padding: '2px 0', minWidth: '400px', fontSize: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Space>
                  <DatabaseOutlined title="Reports" style={{ color: '#000' }} />
                  <Text strong style={{ fontSize: '12px' }}>{reports.map(formatReportType).join(' + ')}</Text>
                </Space>
                <Space>
                  <CalendarOutlined style={{ color: '#595959' }} />
                  <Text type="secondary" style={{ fontSize: '12px' }}>{formatDateString(params.dateFrom)} to {formatDateString(params.dateTo)}</Text>
                </Space>
              </div>
              
              <Divider style={{ margin: '4px 0' }} />
              
              <div style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
                {dimensions.length > 0 && (
                  <div style={{ paddingBottom: (metrics.length > 0 || filtersObj.length > 0) ? '4px' : 0, borderBottom: (metrics.length > 0 || filtersObj.length > 0) ? '1px solid #f0f0f0' : 'none' }}>
                    <Space align="center" size={4}>
                      <AppstoreOutlined title="Dimensions" style={{ color: '#000' }} />
                      {(() => {
                        const dimContent = dimensions.map(formatDimension).join(', ');
                        return (
                          <Tooltip title={dimContent} placement="topLeft">
                            <div style={{ maxWidth: '350px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                              <Text style={{ fontSize: '12px' }}>{dimContent}</Text>
                            </div>
                          </Tooltip>
                        );
                      })()}
                    </Space>
                  </div>
                )}
                
                {metrics.length > 0 && (
                  <div style={{ paddingBottom: filtersObj.length > 0 ? '4px' : 0, borderBottom: filtersObj.length > 0 ? '1px solid #f0f0f0' : 'none' }}>
                    <Space align="center" size={4}>
                      <BarChartOutlined title="Metrics" style={{ color: '#000' }} />
                      {(() => {
                        const metContent = metrics.map(formatMetric).join(', ');
                        return (
                          <Tooltip title={metContent} placement="topLeft">
                            <div style={{ maxWidth: '350px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                              <Text style={{ fontSize: '12px' }}>{metContent}</Text>
                            </div>
                          </Tooltip>
                        );
                      })()}
                    </Space>
                  </div>
                )}

                {filtersObj.length > 0 && (
                  <div>
                    <Space align="center" size={4}>
                      <FilterOutlined title="Filters" style={{ color: '#000' }} />
                      {(() => {
                        const filterContent = filtersObj.map((f, i) => {
                          const formattedVals = Array.isArray(f.values) 
                            ? f.values.map(v => formatFilterValue(f.dimension, v)).join(', ') 
                            : formatFilterValue(f.dimension, f.values);
                          return (
                            <React.Fragment key={i}>
                              <strong>{formatDimension(f.dimension)}</strong>: {formattedVals}
                              {i < filtersObj.length - 1 && ' | '}
                            </React.Fragment>
                          );
                        });
                        return (
                          <Tooltip title={filterContent} placement="topLeft">
                            <div style={{ maxWidth: '350px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                              <Text style={{ fontSize: '12px' }}>{filterContent}</Text>
                            </div>
                          </Tooltip>
                        );
                      })()}
                    </Space>
                  </div>
                )}
              </div>
            </div>
          );
        } catch (e) {
          return <span style={{ fontSize: '12px' }}>Invalid Configuration Data</span>;
        }
      },
    },
    {
      title: 'Result Rows',
      dataIndex: 'rowCount',
      key: 'rowCount',
      align: 'center',
      // maxRowThresholdReached => rowCount is a capped preview size (result had more rows), so show
      // "1,000+" to signal there are more rows than stored, without implying an exact total.
      render: (count, record) => {
        if (count === null || count === undefined) return '-';
        return record.maxRowThresholdReached ? `${count.toLocaleString()}+` : count.toLocaleString();
      },
    },
    {
      title: 'Time Taken',
      dataIndex: 'timeTakenMs',
      key: 'timeTakenMs',
      align: 'center',
      render: (ms) => `${(ms / 1000).toFixed(2)} s`,
    },
    {
      title: 'Action',
      key: 'action',
      align: 'center',
      render: (_, record) => (
        <Space direction="vertical" size={4} align="start">
          <Button
            type="link"
            style={{ textDecoration: 'underline', padding: 0 }}
            loading={loadingRowId === record.correlationId}
            onClick={() => handleView(record)}
          >
            View
          </Button>
          {record.downloadable && (
            <Button
              type="link"
              style={{ textDecoration: 'underline', padding: 0 }}
              loading={exportingRowId === record.correlationId}
              onClick={() => handleExportCsv(record)}
            >
              Export
            </Button>
          )}
        </Space>
      ),
    },
  ], [loadingRowId, exportingRowId]);

  return (
    <div style={{ padding: 32 }}>
      <div style={{ display: 'flex', alignItems: 'center', marginBottom: 16 }}>
        <Button 
          type="text" 
          icon={<LeftOutlined />} 
          onClick={() => navigate('/reports')}
          style={{ marginRight: 16 }}
        />
        <Breadcrumb
          items={[
            { title: <Link to="/reports">Reports</Link> },
            { title: 'History' },
          ]}
        />
      </div>

      <Card styles={{ body: { padding: 0 } }}>
        <Table
          columns={columns}
          dataSource={data || []}
          rowKey="correlationId"
          loading={isLoading}
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </div>
  );
};

export default ReportHistory;

import { useMemo, useState, useRef, useCallback } from 'react';
import { Table, Empty, theme, Alert, Input, Button, Space, Tooltip } from 'antd';
import { SearchOutlined, CopyOutlined } from '@ant-design/icons';
import { getAllDimensions, getAllMetrics } from '../../constants/reports';
import { useSelector } from 'react-redux';

const ROW_LIMIT = 1000;
const SHOW_SEARCH_FILTER = true;

const AnalyticsTable = ({
  data,
  totals,
  dimensions,
  metrics,
  columnOrder = [],
  loading = false,
  correlationId,
  previewTruncated = false
}) => {
  const { token } = theme.useToken();
  const { isAdmin, isPublisherMode } = useSelector((state) => state.auth);
  const allMetrics = useMemo(() => getAllMetrics(isAdmin, isPublisherMode), [isAdmin, isPublisherMode]);
  const allDimensions = useMemo(() => getAllDimensions(isAdmin, isPublisherMode), [isAdmin, isPublisherMode]);

  const [searchedColumn, setSearchedColumn] = useState('');
  const [tooltipText, setTooltipText] = useState('Copy Correlation ID');
  const searchInput = useRef(null);

  const handleCopyCorrelationId = () => {
    if (correlationId) {
      navigator.clipboard.writeText(correlationId);
      setTooltipText('Copied!');
      setTimeout(() => setTooltipText('Copy Correlation ID'), 2000);
    }
  };

  const handleSearch = useCallback((selectedKeys, confirm, dataIndex) => {
    confirm();
    setSearchedColumn(dataIndex);
  }, []);

  const handleReset = useCallback((clearFilters, confirm) => {
    if (clearFilters) {
      clearFilters();
    }
    setSearchedColumn('');
    confirm();
  }, []);

  const getColumnSearchProps = useCallback((dataIndex) => ({
    filterDropdown: ({ setSelectedKeys, selectedKeys, confirm, clearFilters }) => (
      <div style={{ padding: 8 }} onKeyDown={(e) => e.stopPropagation()}>
        <Input
          ref={searchInput}
          placeholder={`Search ${dataIndex}`}
          value={selectedKeys[0]}
          onChange={(e) => setSelectedKeys(e.target.value ? [e.target.value] : [])}
          onPressEnter={() => handleSearch(selectedKeys, confirm, dataIndex)}
          style={{ marginBottom: 8, display: 'block', color: 'initial' }}
        />
        <Space>
          <Button
            type="primary"
            onClick={() => handleSearch(selectedKeys, confirm, dataIndex)}
            icon={<SearchOutlined />}
            size="small"
            style={{ width: 90 }}
          >
            Search
          </Button>
          <Button
            onClick={() => handleReset(clearFilters, confirm)}
            size="small"
            style={{ width: 90 }}
          >
            Reset
          </Button>
        </Space>
      </div>
    ),
    filterIcon: (filtered) => (
      <SearchOutlined style={{ color: filtered ? '#1890ff' : undefined }} />
    ),
    onFilter: (value, record) =>
      record[dataIndex]
        ?.toString()
        .toLowerCase()
        .includes((value || '').toString().toLowerCase()),
    onFilterDropdownOpenChange: (visible) => {
      if (visible) {
        setTimeout(() => searchInput.current?.select(), 100);
      }
    },
    render: (text) =>
      searchedColumn === dataIndex ? (
        <span>{text}</span>
      ) : (
        text
      ),
  }), [searchedColumn, handleSearch, handleReset]);

  const dimensionColumnFactory = useCallback((dimension) => {
    const dimensionConfig = allDimensions.find(d => d.value === dimension);
    const title = dimensionConfig?.label || dimension;
    const minWidth = Math.max(title.length * 12, 120);
    return {
      title,
      dataIndex: dimension,
      key: dimension,
      width: minWidth,
      minWidth,
      ellipsis: true,
      sorter: (a, b) => {
        const aVal = a[dimension] || '';
        const bVal = b[dimension] || '';
        
        // Handle date sorting
        if (dimension === 'date' || dimension === 'month' || dimension === 'hour') {
          const dateA = new Date(aVal);
          const dateB = new Date(bVal);
          if (!isNaN(dateA.getTime()) && !isNaN(dateB.getTime())) {
            return dateA - dateB;
          }
        }
        
        return aVal.toString().localeCompare(bVal.toString());
      },
      render: (text) => text || '-',
      ...(SHOW_SEARCH_FILTER ? getColumnSearchProps(dimension) : {}),
    };
  }, [allDimensions, getColumnSearchProps]);

  const metricColumnFactory = useCallback((metric) => {
    const metricConfig = allMetrics.find(m => m.value === metric);
    const title = metricConfig?.label || metric;

    let minWidth = Math.max(title.length * 12, 120);
    if (metric.includes('cpm') || metric.includes('revenue')) {
      minWidth = Math.max(minWidth, 140);
    } else if (metric.includes('rate') || metric.includes('percentage')) {
      minWidth = Math.max(minWidth, 130);
    } else if (metric.includes('impressions') || metric.includes('clicks')) {
      minWidth = Math.max(minWidth, 150);
    }

    return {
      title,
      dataIndex: metric,
      key: metric,
      width: minWidth,
      minWidth,
      align: 'right',
      sorter: (a, b) => {
        const aVal = a[metric];
        const bVal = b[metric];
        if (aVal === null || aVal === undefined) return -1;
        if (bVal === null || bVal === undefined) return 1;
        if (aVal === null && bVal === null) return 0;
        if (typeof aVal === 'number' && typeof bVal === 'number') {
          return aVal - bVal;
        }
        return aVal.toString().localeCompare(bVal.toString());
      },
      render: (value) => {
        if (value === null || value === undefined) return '-';
        if (typeof value === 'number') {
          if (metric.includes('cpm') || metric.includes('revenue') || metric.includes('pageRpm')
            || metric.includes('netCpm') || metric.includes('netRevenue') || metric.includes('netPageRpm') 
            || metric.includes('netRps') || metric.includes('rps')) {
            return `$${value.toFixed(2)}`;
          } else if (metric.includes('viewability')) {
            return `${(value).toFixed(2)}%`;
          }
          return value.toLocaleString();
        }
        return value;
      }
    };
  }, [allMetrics]);

  const formatMetricValue = useCallback((metric, value) => {
    if (value === null || value === undefined) return '-';
    if (typeof value === 'number') {
      if (metric.includes('cpm') || metric.includes('revenue') || metric.includes('pageRpm')
        || metric.includes('netCpm') || metric.includes('netRevenue') || metric.includes('netPageRpm')
        || metric.includes('netRps') || metric.includes('rps')) {
        return `$${value.toFixed(2)}`;
      } else if (metric.includes('viewability')) {
        return `${value.toFixed(2)}%`;
      }
      return value.toLocaleString();
    }
    return value;
  }, []);

  // Generate table columns based on selected dimensions, metrics, and column order
  const tableColumns = useMemo(() => {
    if (!data || !dimensions.length || !metrics.length) {
      return [];
    }

    const orderedColumns = [];
    const addedDimensions = new Set();
    const addedMetrics = new Set();

    const addDimensionColumn = (dimension) => {
      if (!dimensions.includes(dimension) || addedDimensions.has(dimension)) return;
      orderedColumns.push(dimensionColumnFactory(dimension));
      addedDimensions.add(dimension);
    };

    const addMetricColumn = (metric) => {
      if (!metrics.includes(metric) || addedMetrics.has(metric)) return;
      orderedColumns.push(metricColumnFactory(metric));
      addedMetrics.add(metric);
    };

    if (columnOrder.length) {
      columnOrder.forEach((fieldId) => {
        if (!fieldId) return;
        const [type, value] = fieldId.split(':');
        if (type === 'dimension') {
          addDimensionColumn(value);
        } else if (type === 'metric') {
          addMetricColumn(value);
        }
      });
    } else {
      dimensions.forEach(addDimensionColumn);
      metrics.forEach(addMetricColumn);
    }

    dimensions.forEach(addDimensionColumn);
    metrics.forEach(addMetricColumn);

    return orderedColumns;
  }, [data, dimensions, metrics, columnOrder, dimensionColumnFactory, metricColumnFactory]);

  const orderedColumnKeys = useMemo(() => tableColumns.map(col => col.key), [tableColumns]);

  // Transform API data for table
  const tableData = useMemo(() => {
    if (!data || !Array.isArray(data)) {
      return [];
    }

    const limitedData = data.length > ROW_LIMIT ? data.slice(0, ROW_LIMIT) : data;

    return limitedData.map((row, index) => {
      const newRow = {
        key: index,
        ...row,
      };
      if (dimensions.includes('adUnit') && !row.adUnit) {
        newRow.adUnit = 'others';
      }
      return newRow;
    });
  }, [data, dimensions]);

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '48px 0' }}>
        <div>Loading analytics data...</div>
      </div>
    );
  }

  if (!data) {
    return (
      <Empty 
        description={<span>Nothing to show :(</span>}
        style={{ padding: '48px 0' }}
      />
    );
  }

  if (tableData.length === 0) {
    return (
      <Empty 
        description={<span>No data found for the selected criteria</span>}
        style={{ padding: '48px 0' }}
      />
    );
  }

  return (
    <div>
      <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
        <div>
          {data && data.length > ROW_LIMIT && (
            <Alert
              message={`Displaying only the first ${ROW_LIMIT} rows to prevent performance issues. To view the complete dataset, please export the report.`}
              type="warning"
              showIcon
              style={{ marginBottom: 16 }}
            />
          )}
          <p style={{ color: token.colorTextSecondary, margin: 0 }}>
            Showing {tableData.length} out of{' '}
            {previewTruncated ? `${data ? data.length : 0}+` : (data ? data.length : 0)} rows
          </p>
        </div>
        {isAdmin && correlationId && (
          <Space 
            style={{ 
              color: token.colorTextSecondary, 
              fontSize: '12px', 
              border: `1px solid ${token.colorBorder}`, 
              padding: '2px 8px', 
              borderRadius: '4px',
              backgroundColor: token.colorBgContainer
            }}
          >
            <span>{correlationId}</span>
            <Tooltip title={tooltipText}>
              <Button 
                type="text" 
                icon={<CopyOutlined />} 
                size="small" 
                onClick={handleCopyCorrelationId}
                style={{ color: 'inherit', width: '20px', height: '20px', minWidth: 'unset' }}
              />
            </Tooltip>
          </Space>
        )}
      </div>
      <Table
        columns={tableColumns}
        dataSource={tableData}
        pagination={false}
        scroll={{ x: 'max-content' }}
        size="middle"
        bordered
        showSorterTooltip={true}
        sticky={{ offsetHeader: 0 }}
        summary={() => {
          if (!totals || !Object.keys(totals).length) return null;
          return (
            <Table.Summary fixed>
              <Table.Summary.Row
                style={{ backgroundColor: token.colorBgContainer, fontWeight: 600 }}
              >
                {orderedColumnKeys.map((key, idx) => {
                  if (idx === 0) {
                    return (
                      <Table.Summary.Cell key={key} index={idx}>
                        Total
                      </Table.Summary.Cell>
                    );
                  }
                  const isMetric = metrics.includes(key);
                  const value = isMetric ? totals[key] : null;
                  return (
                    <Table.Summary.Cell key={key} index={idx} align={isMetric ? 'right' : undefined}>
                      {isMetric ? formatMetricValue(key, value) : ''}
                    </Table.Summary.Cell>
                  );
                })}
              </Table.Summary.Row>
            </Table.Summary>
          );
        }}
      />
    </div>
  );
};

export default AnalyticsTable;
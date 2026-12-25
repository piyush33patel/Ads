import { useEffect, useMemo, useState } from 'react';
import { Card, Typography, Table, Spin, Alert, Select, Empty, Tooltip } from 'antd';
import dayjs from 'dayjs';
import { useSelector } from 'react-redux';
import { InfoCircleOutlined } from '@ant-design/icons';
import { useLazyGetPaymentsQuery } from '../store/analyticsApi';
import { useAuth } from '../hooks/useAuth';

const { Title } = Typography;

const domainActionLinkStyle = {
  fontSize: 12,
  color: '#333',
  transition: 'color 0.2s ease, opacity 0.2s ease'
};

const getInitialRange = () => {
  const today = dayjs();
  return {
    dateFrom: today.startOf('month').subtract(2, 'month'),
    dateTo: today.endOf('month'),
  };
};

const Payments = () => {
  const [dateRange] = useState(getInitialRange);
  const [selectedDomains, setSelectedDomains] = useState([]);
  const { isAdmin, isPublisherMode, selectedPublisherEmail } = useSelector((state) => state.auth);
  const { userEmail } = useAuth();
  const [fetchPayments, { data, isFetching, isError, error }] = useLazyGetPaymentsQuery();

  const emailForApi = useMemo(() => {
    if (isPublisherMode) {
      return selectedPublisherEmail || null;
    }
    if (isAdmin) {
      return 'admin';
    }
    return userEmail || null;
  }, [isPublisherMode, selectedPublisherEmail, isAdmin, userEmail]);

  useEffect(() => {
    if (!emailForApi) return;
    fetchPayments({
      email: emailForApi,
      dateFrom: dateRange.dateFrom.format('YYYY-MM-DD'),
      dateTo: dateRange.dateTo.format('YYYY-MM-DD'),
    });
  }, [emailForApi, dateRange, fetchPayments]);

  const domainOptions = useMemo(() => {
    if (!data?.data) return [];
    const unique = Array.from(
      new Set(
        data.data
          .map((row) => row.domain)
          .filter(Boolean)
      )
    );
    return unique.sort();
  }, [data]);

  useEffect(() => {
    if (domainOptions.length === 0) {
      setSelectedDomains([]);
      return;
    }
    setSelectedDomains((prev) => {
      const filtered = prev.filter((domain) => domainOptions.includes(domain));
      if (filtered.length === prev.length && prev.length > 0) {
        return prev;
      }
      if (filtered.length > 0) {
        return filtered;
      }
      return domainOptions;
    });
  }, [domainOptions]);
  const renderDomainTagLabel = () => {
    const selectedCount = selectedDomains.length;
    const totalCount = domainOptions.length;

    if (totalCount === 0) {
      return 'No domains available';
    }
    if (selectedCount === totalCount && totalCount > 0) {
      return 'All domains';
    }
    if (selectedCount > 1) {
      const othersCount = selectedCount - 1;
      return `${selectedDomains[0]} & ${othersCount} ${othersCount === 1 ? 'other' : 'others'}`;
    }
    if (selectedCount === 1) {
      return selectedDomains[0];
    }
    return 'Select domains';
  };

  const paymentRows = useMemo(() => {
    if (!data?.data) return [];
    if (selectedDomains.length === 0) return [];
    const today = dayjs();
    const monthlyTotals = new Map();

    data.data.forEach((row) => {
      if (!selectedDomains.includes(row.domain)) {
        return;
      }
      const parsedMonth = dayjs(row.month, ['YYYY-MM-DD', 'YYYY-MM']);
      if (!parsedMonth.isValid()) return;
      const key = parsedMonth.format('YYYY-MM');
      if (!monthlyTotals.has(key)) {
        monthlyTotals.set(key, {
          key,
          monthDayjs: parsedMonth,
          netRevenue: 0,
          saasFees: 0,
          isCurrentMonth: parsedMonth.isSame(today, 'month'),
        });
      }
      const existing = monthlyTotals.get(key);
      existing.netRevenue += Number(row.netRevenue) || 0;
      existing.saasFees += Number(row.saasFees) || 0;
      existing.isCurrentMonth =
        existing.isCurrentMonth || parsedMonth.isSame(today, 'month');
    });

    return Array.from(monthlyTotals.values()).sort(
      (a, b) => b.monthDayjs.valueOf() - a.monthDayjs.valueOf()
    );
  }, [data, selectedDomains]);

  const formatExpectedPaymentDate = (monthDayjs) => {
    if (!monthDayjs?.isValid?.()) return '—';
    return monthDayjs.add(3, 'month').startOf('month').format('Do MMMM YYYY');
  };

  const columns = [
    {
      title: 'Month',
      key: 'month',
      align: 'center',
      render: (_, record) => {
        if (!record?.monthDayjs?.isValid()) return '—';
        const label = record.monthDayjs.format('MMMM YYYY');
        return record.isCurrentMonth ? `${label}*` : label;
      },
    },
    {
      title: 'Net Revenue',
      key: 'netRevenue',
      align: 'center',
      render: (_, record) => {
        const netRevenue = Number(record.netRevenue) || 0;
        const saasFees = Number(record.saasFees) || 0;
        const finalValue = netRevenue - saasFees;

        const formatted = new Intl.NumberFormat('en-US', {
          minimumFractionDigits: 2,
          maximumFractionDigits: 2,
        }).format(finalValue);

        const formattedSaasFees = new Intl.NumberFormat('en-US', {
          minimumFractionDigits: 2,
          maximumFractionDigits: 2,
        }).format(saasFees);

        return (
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <span>${formatted}</span>
            {saasFees > 0 && (
              <Tooltip title={`$${formattedSaasFees} charged as SaaS fee`}>
                <InfoCircleOutlined style={{ marginLeft: 6, color: '#8c8c8c', cursor: 'help' }} />
              </Tooltip>
            )}
          </div>
        );
      },
    },
    {
      title: 'Expected Payment Date',
      key: 'expectedPaymentDate',
      align: 'center',
      render: (_, record) => formatExpectedPaymentDate(record?.monthDayjs),
    },
  ];

  if (!emailForApi) {
    const description = isPublisherMode
      ? 'Please select a publisher to view payment data.'
      : 'Please sign in again to load payment data.';
    return (
      <div style={{ padding: 24 }}>
        <Alert
          message="Unable to fetch payments"
          description={description}
          type="warning"
          showIcon
        />
      </div>
    );
  }

  return (
    <div style={{ padding: 24 }}>
      <div
        style={{
          marginBottom: 24,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 16,
        }}
      >
        <Title level={4} style={{ margin: 0 }}>
          Payments
        </Title>
        <Select
          mode="multiple"
          maxTagCount={0}
          maxTagPlaceholder={renderDomainTagLabel}
          placeholder="Select domains"
          value={selectedDomains}
          onChange={(value) => setSelectedDomains(value)}
          options={domainOptions.map((domain) => ({ value: domain, label: domain }))}
          style={{ minWidth: 240, width: 280 }}
          notFoundContent={<Empty description="No domains" image={Empty.PRESENTED_IMAGE_SIMPLE} />}
          dropdownRender={(menu) => (
            <>
              <style>{`
                .domain-select-action-link:hover { color: #111 !important; text-decoration: underline; }
                .domain-select-action-link:active { opacity: 0.75; }
              `}</style>
              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  padding: '8px 12px',
                  borderBottom: '1px solid rgba(0,0,0,0.06)'
                }}
              >
                <a
                  className="domain-select-action-link"
                  onClick={(e) => {
                    e.preventDefault();
                    setSelectedDomains([...domainOptions]);
                  }}
                  style={domainActionLinkStyle}
                >
                  Select all
                </a>
                <a
                  className="domain-select-action-link"
                  onClick={(e) => {
                    e.preventDefault();
                    setSelectedDomains([]);
                  }}
                  style={domainActionLinkStyle}
                >
                  Clear selection
                </a>
              </div>
              {menu}
            </>
          )}
        />
      </div>

      <Card>
        {isError ? (
          <Alert
            type="error"
            message="Failed to load payments"
            description={error?.data?.message || 'Please try again later.'}
            showIcon
          />
        ) : (
          <Spin spinning={isFetching}>
            <Table
              columns={columns}
              dataSource={paymentRows}
              pagination={false}
              locale={{
                emptyText: 'No payment data for the selected domains.',
              }}
            />
          </Spin>
        )}
      </Card>
    </div>
  );
};

export default Payments;


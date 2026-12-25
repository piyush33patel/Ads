import { Segmented, Select, Typography, Space } from 'antd';
import { CalendarOutlined, GlobalOutlined } from '@ant-design/icons';
import { useDateRange } from '../hooks/useDateRange';
import { useDomain } from '../hooks/useDomain';
import { useAuth } from '../hooks/useAuth';
import { useSelector } from 'react-redux';
import OverallPerformance from '../charts/Home/OverallPerformance/index';
import RevenueImpressionBreakdown from '../charts/Home/RevenueImpressionBreakdown/index';
import PerformanceMetricsBreakdown from '../charts/Home/PerformanceMetricsBreakdown/index';
import { ELECTRIC_AZURE, DEEP_BLUE } from '../theme';
import { DEMO_DOMAIN, DEMO_EMAIL_ID } from '../constants';
import { useOverallPerformanceData } from '../charts/Home/OverallPerformance/useOverallPerformanceData';
import { useHomeDimensionQueries } from '../charts/Home/useHomeDimensionQueries';

const { Text } = Typography;

const dateRangeOptions = [
  { label: 'Yesterday', value: 'yesterday' },
  { label: '7D', value: 'last_7_days' },
  { label: 'MTD', value: 'month_to_date' },
  { label: '30D', value: 'last_30_days' },
  { label: 'Last Month', value: 'last_month' },
];

const domainActionLinkStyle = {
  fontSize: 12,
  color: '#555',
  transition: 'color 0.2s ease, opacity 0.2s ease',
};

const Home = () => {
  const { selectedDateRange, updateSelectedDateRange } = useDateRange();
  const { userEmail } = useAuth();
  const { selectedDomain, availableDomains, updateSelectedDomain } = useDomain();
  const { isPublisherMode, selectedPublisherEmail, emailDomainMapping } = useSelector((state) => state.auth);
  const { isBusy: isOverallBusy } = useOverallPerformanceData();
  const { isBusy: areDimensionChartsBusy } = useHomeDimensionQueries();

  const homeChartsBusy = isOverallBusy || areDimensionChartsBusy;

  const domainsToShow = isPublisherMode && selectedPublisherEmail && emailDomainMapping[selectedPublisherEmail]
    ? emailDomainMapping[selectedPublisherEmail]
    : availableDomains;

  const domainOptions = [selectedPublisherEmail, userEmail].includes(DEMO_EMAIL_ID)
    ? [{ value: DEMO_DOMAIN, label: DEMO_DOMAIN }]
    : domainsToShow.map(domain => ({ value: domain, label: domain }));

  const allDomainValues = domainOptions.map(opt => opt.value);

  const getCustomLabel = () => {
    const selectedCount = selectedDomain.length;
    const totalCount = domainsToShow.length;
    if (selectedCount === totalCount && totalCount > 0) return 'All domains';
    if (selectedCount > 1) return `${selectedDomain[0]} & ${selectedCount - 1} other${selectedCount - 1 > 1 ? 's' : ''}`;
    if (selectedCount === 1) return selectedDomain[0];
    return 'Select Domains';
  };


  return (
    <div style={{ padding: '24px 40px 40px' }}>
      {/* Filter Bar */}
      <div
        style={{
          position: 'sticky',
          top: 0,
          zIndex: 10,
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          background: '#fff',
          borderRadius: 12,
          padding: '12px 20px',
          marginBottom: 28,
          boxShadow: '0 1px 4px rgba(0, 0, 0, 0.06)',
          border: '1px solid #eee',
          flexWrap: 'wrap',
          gap: 12,
        }}
      >
        {/* Date Range — Segmented Buttons */}
        <Space size={16} align="center" wrap>
          <CalendarOutlined style={{ fontSize: 18, color: ELECTRIC_AZURE }} />
          <Segmented
            value={selectedDateRange}
            onChange={updateSelectedDateRange}
            options={dateRangeOptions}
            disabled={homeChartsBusy}
            style={{
              backgroundColor: '#F2F3F5',
              borderRadius: 8,
              padding: 2,
            }}
          />
        </Space>

        {/* Domain Selector */}
        <Space size={10} align="center">
          <GlobalOutlined style={{ fontSize: 16, color: DEEP_BLUE, opacity: 0.5 }} />
          <Select
            mode="multiple"
            value={selectedDomain}
            onChange={updateSelectedDomain}
            style={{ minWidth: 240 }}
            options={domainOptions}
            placeholder="Select Domain"
            maxTagCount={0}
            maxTagPlaceholder={getCustomLabel}
            disabled={isPublisherMode && !selectedPublisherEmail}
            variant="borderless"
            dropdownRender={(menu) => (
              <>
                <style>{`
                  .domain-action-link:hover { color: #111 !important; text-decoration: underline; }
                  .domain-action-link:active { opacity: 0.75; }
                `}</style>
                <div
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    padding: '8px 12px',
                    borderBottom: '1px solid rgba(0,0,0,0.06)',
                  }}
                >
                  <a className="domain-action-link" onClick={(e) => { e.preventDefault(); updateSelectedDomain(allDomainValues); }} style={domainActionLinkStyle}>
                    Select all
                  </a>
                  <a className="domain-action-link" onClick={(e) => { e.preventDefault(); updateSelectedDomain([]); }} style={domainActionLinkStyle}>
                    Clear
                  </a>
                </div>
                {menu}
              </>
            )}
          />
        </Space>
      </div>

      {/* New Charts */}
      <OverallPerformance />
      <RevenueImpressionBreakdown />
      <PerformanceMetricsBreakdown />
    </div>
  );
};

export default Home;

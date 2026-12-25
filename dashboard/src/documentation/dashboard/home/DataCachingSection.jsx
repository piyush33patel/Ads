import { Alert, Table, Typography } from 'antd';
import { DatabaseOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const storageTypes = [
  { key: '1', type: 'OVERALL_PERFORMANCE', usage: 'Daily aggregates for the main time-series chart (impressions, revenue, page views, sessions, rates).' },
  { key: '2', type: 'DATE_BIDDER_BREAKDOWN', usage: 'Per-day per-bidder-group splits used for the stacked column view of Impressions and Revenue.' },
  { key: '3', type: 'BIDDER_BREAKDOWN', usage: 'Bidder-level breakdown for the bar charts and performance table.' },
  { key: '4', type: 'AD_UNIT_BREAKDOWN', usage: 'Ad-unit-level breakdown including fill-rate data.' },
  { key: '5', type: 'DOMAIN_BREAKDOWN', usage: 'Site/domain-level breakdown.' },
  { key: '6', type: 'COUNTRY_BREAKDOWN', usage: 'Country-level breakdown.' },
  { key: '7', type: 'DEVICE_BREAKDOWN', usage: 'Device category breakdown.' },
  { key: '8', type: 'BROWSER_BREAKDOWN', usage: 'Browser category breakdown.' },
  { key: '9', type: 'OS_BREAKDOWN', usage: 'Operating system breakdown.' },
  { key: '10', type: 'REFRESH_BREAKDOWN', usage: 'Ad-refresh count breakdown.' },
];

const DataCachingSection = () => (
  <SectionCard
    icon={<DatabaseOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Data Fetching and Caching"
    id="data-fetching-and-caching"
  >
    <Title level={5}>API structure</Title>
    <Paragraph>
      The Home page retrieves its data via RTK Query from the <IC>home-storage</IC> endpoint.
      Each combination of user email, date range, and storage type maps to a separate cached query. The URL
      pattern is:
    </Paragraph>
    <Paragraph>
      <IC>GET home-storage/&#123;email&#125;/&#123;dateRange&#125;/&#123;storageType&#125;</IC>
    </Paragraph>
    <Paragraph>
      For the <strong>admin view</strong>, <IC>email</IC> is set to <IC>admin</IC>. For the
      <strong> publisher view (and when the user is a publisher)</strong>, <IC>email</IC> is set to the selected publisher&apos;s actual email
      address.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Storage type', dataIndex: 'type', key: 'type', width: 240, render: (v) => <IC>{v}</IC> },
        { title: 'Used for', dataIndex: 'usage', key: 'usage' },
      ]}
      dataSource={storageTypes}
    />

    <Title level={5}>Server-side caching and cron</Title>
    <Paragraph>
      The data served by <IC>home-storage</IC> is <strong>pre-computed and cached on the server</strong>. It is
      refreshed by a scheduled cron job. This means that when a new publisher is onboarded, their data will
      <strong> not appear on the Home page until the next cron run</strong> processes and caches their metrics.
    </Paragraph>

    <Alert
      style={{ marginTop: 4, marginBottom: 20 }}
      showIcon
      type="warning"
      message="New publisher visibility"
      description="Newly added publishers will not see Home page data until the server-side cron job has run and populated the cache for their account."
    />

    <Title level={5}>Granularity and browser-side aggregation</Title>
    <Paragraph>
      The API returns data at <strong>minute-level granularity</strong>. All the totals, rates, and breakdowns
      visible on the Home page are aggregated in the browser from these granular records. Because floating-point
      arithmetic on many small values can introduce tiny rounding differences, there may
      be <strong>minor discrepancies</strong> between the numbers shown here and values calculated from a
      different aggregation path (e.g., the Reports page or raw database queries).
    </Paragraph>
  </SectionCard>
);

export default DataCachingSection;

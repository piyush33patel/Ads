import { Alert, Table, Typography } from 'antd';
import { BarChartOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';
import AudienceTag from '../../shared/AudienceTag';

const { Paragraph, Title } = Typography;

const overallMetrics = [
  { key: '1', metric: 'Impressions', description: 'Total daily ad impressions. Displayed as a stacked column chart broken down by bidder group (Prebid, AdX, Others).', access: 'all' },
  { key: '2', metric: 'Page Views', description: 'Total daily page views recorded across selected domains.', access: 'all' },
  { key: '3', metric: 'Sessions', description: 'Total daily user sessions.', access: 'all' },
  { key: '4', metric: 'Net Revenue', description: 'Net revenue per day. Stacked by bidder group (Prebid, AdX, Others) similar to impressions.', access: 'all' },
  { key: '5', metric: 'Net CPM', description: 'Net revenue per 1,000 impressions.', access: 'all' },
  { key: '6', metric: 'Net RPM', description: 'Net revenue per 1,000 page views.', access: 'all' },
  { key: '7', metric: 'Net RPS', description: 'Net revenue per 1,000 sessions.', access: 'all' },
  { key: '8', metric: 'Page Density', description: 'Average number of impressions per page view.', access: 'all' },
  { key: '9', metric: 'Fill Rate', description: 'Impressions divided by extrapolated ad requests, shown as a percentage.', access: 'admin' },
];

const   breakdownDimensions = [
  { key: '1', dimension: 'Bidder', field: 'bidderCode' },
  { key: '2', dimension: 'Ad Unit', field: 'adUnit' },
  { key: '3', dimension: 'Sites', field: 'domain' },
  { key: '4', dimension: 'Country', field: 'country' },
  { key: '5', dimension: 'Device', field: 'deviceCategory' },
  { key: '6', dimension: 'Browser', field: 'browserCategory' },
  { key: '7', dimension: 'OS', field: 'operatingSystem' },
  { key: '8', dimension: 'Ad Refresh', field: 'refreshCount' },
];

const ChartsSection = () => (
  <SectionCard
    icon={<BarChartOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Charts and Metrics"
    id="charts-and-metrics"
  >
    {/* ---- Overall Performance ---- */}
    <Title level={5}>1. Overall Performance</Title>
    <Paragraph>
      The top chart is a time-series column chart that plots a single selected metric per day. Users switch
      between metrics using the pill buttons above the chart. For <IC>Impressions</IC> and <IC>Net Revenue</IC>,
      the chart renders <strong>stacked columns</strong> broken out by bidder group (Prebid, AdX, Others).
      All other metrics show a single series.
    </Paragraph>
    <Paragraph>
      A <strong>comparison line</strong> overlays the chart, showing the same metric for an automatically-mapped
      prior period (e.g., selecting "7D" compares against the previous 7 days). The comparison appears as a
      dashed line in the tooltip and chart annotations.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Metric', dataIndex: 'metric', key: 'metric', width: 160, render: (v) => <IC>{v}</IC> },
        { title: 'Description', dataIndex: 'description', key: 'description' },
        {
          title: 'Access',
          dataIndex: 'access',
          key: 'access',
          width: 140,
          render: (v) => <AudienceTag audience={v === 'admin' ? 'admin' : 'shared'} label={v === 'admin' ? 'Admin only' : 'All users'} />,
        },
      ]}
      dataSource={overallMetrics}
    />

    <Alert
      style={{ marginTop: 16, marginBottom: 24 }}
      showIcon
      type="info"
      message="Gross mode"
      description={
        <span>
          Admin users who are not in publisher mode see a <strong>Gross toggle</strong> button. When enabled, revenue
          metrics switch from net to gross values (e.g., "Net Revenue" becomes "Revenue", "Net CPM" becomes "CPM").
          This toggle is hidden from publishers.
        </span>
      }
    />

    {/* ---- Revenue and Impression Breakdown ---- */}
    <Title level={5}>2. Revenue and Impression Breakdown</Title>
    <Paragraph>
      Below the main chart sits a 2×4 grid of horizontal bar charts, each showing the <strong>top 10</strong> values
      for a particular dimension. A metric toggle at the top of the card lets users switch between Net Revenue,
      Revenue, Impressions, Net CPM, CPM, Net Revenue Share, Revenue Share, and Impression Share.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 8 }}
      columns={[
        { title: 'Chart', dataIndex: 'dimension', key: 'dimension', width: 160 },
        { title: 'Grouped by', dataIndex: 'field', key: 'field', render: (v) => <IC>{v}</IC> },
      ]}
      dataSource={breakdownDimensions}
    />

    <Paragraph>
      Values beyond the top 10 are aggregated into an <strong>"Others"</strong> bucket so charts remain readable.
      <br></br><i>The numbers for the Ad Refresh dimension are Prebid only.</i>
    </Paragraph>

    {/* ---- Performance Metrics Breakdown ---- */}
    <Title level={5}>3. Performance Metrics Breakdown</Title>
    <Paragraph>
      The bottom section is a <strong>sortable table</strong> rather than a chart. It uses tabs matching the same
      eight dimensions listed above, and for each tab shows every row alongside computed metrics such as CPM,
      revenue, impressions, share percentages, sessions, page views, RPM, RPS, page density, and fill rate
      (ad-unit tab only).
    </Paragraph>
    <Paragraph>
      Columns appear dynamically — a metric column is shown only when at least one row has a non-zero value for it.
      Users can control the sort column and sort direction using the controls above the table.
    </Paragraph>

    <Alert
      style={{ marginTop: 16 }}
      showIcon
      type="warning"
      message="Admin-only metrics on the Home page"
      description={
        <span>
          The <IC>Fill Rate</IC> pill in the Overall Performance chart is only visible to admin users. Additionally,
          the <strong>Gross toggle</strong> (which surfaces gross revenue, gross CPM, etc.) is only available to
          admins and is completely hidden when the dashboard is in publisher mode.
        </span>
      }
    />
  </SectionCard>
);

export default ChartsSection;

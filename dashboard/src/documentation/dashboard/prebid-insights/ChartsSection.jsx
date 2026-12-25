import { Alert, Table, Typography } from 'antd';
import { BarChartOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const trendMetrics = [
  { key: '1', metric: 'Ad Requests', description: 'Total ad request volume sent to the Prebid pipeline.' },
  { key: '2', metric: 'Bid Requests', description: 'Number of bid requests dispatched to demand partners.' },
  { key: '3', metric: 'Bid Responses', description: 'Number of bid responses received back from demand partners.' },
];

const bidderMetrics = [
  { key: '1', metric: 'Bid Requests', description: 'Bid requests sent to each bidder.' },
  { key: '2', metric: 'Bid Responses', description: 'Bid responses received from each bidder.' },
  { key: '3', metric: 'Bid Rate', description: 'Bid responses ÷ bid requests, as a percentage.' },
  { key: '4', metric: 'Impressions', description: 'Impressions won by each bidder.' },
  { key: '5', metric: 'Win Rate', description: 'Impressions ÷ bid responses, as a percentage.' },
];

const ttrDimensions = [
  { key: '1', dimension: 'Bidder' },
  { key: '2', dimension: 'Country' },
  { key: '3', dimension: 'Device' },
  { key: '4', dimension: 'Browser' },
  { key: '5', dimension: 'OS' },
  { key: '6', dimension: 'Domain' },
];

const ChartsSection = () => (
  <SectionCard
    icon={<BarChartOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Charts and Sections"
    id="charts-and-sections"
  >
    {/* ---- 1. Request & Response Trend ---- */}
    <Title level={5}>1. Request &amp; Response Trend</Title>
    <Paragraph>
      A time-series view plotting ad requests, bid requests, and bid responses. Tabs let users switch
      the breakdown dimension between <IC>Date</IC>, <IC>Device</IC>, <IC>Browser</IC>,
      and <IC>OS</IC>.
    </Paragraph>
    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Metric', dataIndex: 'metric', key: 'metric', width: 160, render: (v) => <IC>{v}</IC> },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={trendMetrics}
    />

    <Paragraph>
      In <strong>table mode</strong>, an additional <IC>Prebid Density</IC> column appears, calculated
      as <IC>bidResponses ÷ adRequests</IC>. Tables are sortable and exportable to CSV.
    </Paragraph>

    {/* ---- 2. Bidder Insights ---- */}
    <Title level={5}>2. Bidder Insights</Title>
    <Paragraph>
      A dual-axis chart showing per-bidder performance. The left axis uses <strong>stacked bars</strong> for
      bid requests, bid responses, and impressions. The right axis plots two <strong>line series</strong> for
      bid rate and win rate (as percentages).
    </Paragraph>
    <Paragraph>
      To avoid cluttering the chart, only the top 15 bidders by bid requests are shown.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Metric', dataIndex: 'metric', key: 'metric', width: 160, render: (v) => <IC>{v}</IC> },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={bidderMetrics}
    />

    <Paragraph>
      In <strong>table mode</strong>, the full bidder list is shown with additional share columns
      (request share, response share, impression share as percentages of totals). Cells are
      conditionally colored based on the color-range settings.
    </Paragraph>

    {/* ---- 3. Bidder Responses (Pie) ---- */}
    <Title level={5}>3. Bidder Responses (Pie Chart)</Title>
    <Paragraph>
      A pie chart showing the share of bid responses per bidder. Up to <strong>19 bidders</strong> are
      displayed individually, the rest are rolled into an "Others" bucket.
    </Paragraph>

    <Alert
      style={{ marginTop: 4, marginBottom: 20 }}
      showIcon
      type="info"
      message="Table mode"
      description="The pie chart is hidden when table mode is enabled. In table mode, the same data appears as a simple table of bidder, bid responses, and share percentage."
    />

    {/* ---- 4. Time to Respond ---- */}
    <Title level={5}>4. Time to Respond</Title>
    <Paragraph>
      A horizontal bar chart showing <strong>average response time</strong> (in milliseconds) for each
      value in the selected breakdown dimension. Bar colors use a green-to-red gradient based on value —
      lower latency appears green, higher latency appears red.
    </Paragraph>

    <Paragraph>
    Available breakdown dimensions are: <IC>Bidder</IC>, <IC>Country</IC>, <IC>Device</IC>, <IC>Browser</IC>, <IC>OS</IC>, and <IC>Domain</IC>
    </Paragraph>
    
    <Paragraph>
      In <strong>table mode</strong>, tabs switch between breakdown dimensions and the table shows average
      time to respond with conditional coloring.
    </Paragraph>

    {/* ---- 5. User ID Module Performance ---- */}
    <Title level={5}>5. User ID Module Performance</Title>
    <Paragraph>
      A column chart showing <strong>auction counts where each User ID module sent a value</strong>
      (metric: <IC>userIdSent</IC>). The primary breakdown is by User ID module name, but users can
      add a secondary breakdown by Domain, Country, Device, OS, or Browser.
    </Paragraph>
    <Paragraph>
      In <strong>table mode</strong>, multi-dimensional breakdowns are displayed more clearly as separate
      columns in a sortable table.
    </Paragraph>
  </SectionCard>
);

export default ChartsSection;

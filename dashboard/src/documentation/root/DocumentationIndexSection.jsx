import { Button, Space, Table, Typography } from 'antd';
import { AppstoreOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { ELECTRIC_AZURE } from '../../theme';
import { SectionCard, IC } from '../shared/components';
import AudienceTag from '../shared/AudienceTag';

const { Paragraph, Title, Text } = Typography;

const columns = [
  {
    title: 'Documentation',
    dataIndex: 'name',
    key: 'name',
    render: (_, record) => (
      <Space direction="vertical" size={0}>
        {record.available ? (
          <Link to={record.path}>{record.name}</Link>
        ) : (
          <Text strong>{record.name}</Text>
        )}
        <Text type="secondary">
          <IC>{record.path}</IC>
        </Text>
      </Space>
    ),
  },
  {
    title: 'Audience',
    dataIndex: 'audience',
    key: 'audience',
    width: 150,
    render: (audience) => <AudienceTag audience={audience} />,
  },
  {
    title: 'Status',
    dataIndex: 'available',
    key: 'available',
    width: 140,
    render: (available) => <AudienceTag audience={available ? 'available' : 'planned'} />,
  },
  {
    title: 'Summary',
    dataIndex: 'summary',
    key: 'summary',
  },
];

const applicationDocs = [
  {
    key: 'application-architecture',
    name: 'Application Architecture',
    path: '/documentation/application/architecture',
    audience: 'admin',
    available: true,
    summary: 'Backend structure, request flow, security model, integrations, and controller families.',
  },
  {
    key: 'application-log-ingestion',
    name: 'Log Ingestion Controller',
    path: '/documentation/application/log-ingestion',
    audience: 'admin',
    available: true,
    summary: 'How browser ad events are received, enriched with server metadata, and delivered to AWS Firehose for storage.',
  },
  {
    key: 'application-api',
    name: 'Application API',
    path: '/documentation/application/api',
    audience: 'admin',
    available: false,
    summary: 'Endpoint-level reference for internal application APIs and operational headers.',
  },
];

const dashboardDocs = [
  {
    key: 'dashboard-home',
    name: 'Home',
    path: '/documentation/dashboard/home',
    audience: 'admin',
    available: true,
    summary: 'Guide to the overview dashboard, domain selector, summary charts, and data caching behavior.',
  },
  {
    key: 'dashboard-reports',
    name: 'Reports',
    path: '/documentation/dashboard/reports',
    audience: 'admin',
    available: true,
    summary: 'Detailed guide to report building, filtering, column ordering, results, and exports.',
  },
  {
    key: 'dashboard-ads-txt',
    name: 'Ads.txt',
    path: '/documentation/dashboard/ads-txt',
    audience: 'admin',
    available: true,
    summary: 'Managing global and per-domain ads.txt files, crawling publisher sites, and comparing content.',
  },
  {
    key: 'dashboard-payments',
    name: 'Payments',
    path: '/documentation/dashboard/payments',
    audience: 'shared',
    available: true,
    summary: 'Monthly payout schedule, SaaS fee calculations, domain filtering, and access control.',
  },
  {
    key: 'dashboard-prebid-insights',
    name: 'Prebid Insights',
    path: '/documentation/dashboard/prebid-insights',
    audience: 'admin',
    available: true,
    summary: 'Prebid pipeline telemetry — request volumes, bidder performance, latency, and User ID module usage.',
  },
  {
    key: 'dashboard-gam-integration',
    name: 'GAM Integration',
    path: '/documentation/dashboard/gam-integration',
    audience: 'admin',
    available: true,
    summary: 'OAuth management for connecting and disconnecting Google Ad Manager networks.',
  },
  {
    key: 'dashboard-admin',
    name: 'Admin',
    path: '/documentation/dashboard/admin',
    audience: 'admin',
    available: true,
    summary: 'User lifecycle, domain mappings, revenue share configuration, and wrapper management.',
  },
];

const DocumentationIndexSection = () => (
  <SectionCard
    icon={<AppstoreOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Documentation Index"
    id="documentation-index"
  >
    <Paragraph>
      Documentation is grouped by the part of the platform it describes. Backend application guides live under
      <IC>/documentation/application</IC>, and frontend operator guides live under
      <IC>/documentation/dashboard</IC>.
    </Paragraph>

    <Title level={5}>Application</Title>
    <Table size="small" bordered pagination={false} columns={columns} dataSource={applicationDocs} />

    <Title level={5} style={{ marginTop: 24 }}>
      Dashboard
    </Title>
    <Table size="small" bordered pagination={false} columns={columns} dataSource={dashboardDocs} />

    <Space style={{ marginTop: 20 }} wrap>
      <Link to="/documentation/application/architecture">
        <Button type="primary">Open Application Architecture</Button>
      </Link>
      <Link to="/documentation/dashboard/reports">
        <Button>Open Dashboard Reports</Button>
      </Link>
    </Space>
  </SectionCard>
);

export default DocumentationIndexSection;

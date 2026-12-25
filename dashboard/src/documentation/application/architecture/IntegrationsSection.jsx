import { Table, Typography } from 'antd';
import { CloudServerOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const integrationRows = [
  {
    key: '1',
    system: 'Amazon Cognito',
    role: 'Identity, user groups, and token handling for dashboard authentication.',
  },
  {
    key: '2',
    system: 'Redis',
    role: 'Caching and fast-access storage for selected backend workflows.',
  },
  {
    key: '3',
    system: 'S3 and Athena',
    role: 'Report retrieval, historical data access, and storage-backed analytics workflows.',
  },
  {
    key: '4',
    system: 'Firehose',
    role: 'Streaming or ingesting operational data into downstream storage and analytics paths.',
  },
  {
    key: '5',
    system: 'SES',
    role: 'Email delivery for system-triggered communication.',
  },
  {
    key: '6',
    system: 'CloudFront',
    role: 'Cache invalidation and CDN-facing support for externally served assets.',
  },
  {
    key: '7',
    system: 'Google Ad Manager',
    role: 'Authentication handshakes and reporting replica workflows.',
  },
];

const IntegrationsSection = () => (
  <SectionCard
    icon={<CloudServerOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="External Systems"
    id="external-systems"
  >
    <Paragraph>
      The backend is not just a REST API. It also brokers data and operational actions across several external systems,
      especially AWS infrastructure and ad-tech integrations.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'System', dataIndex: 'system', key: 'system', width: 180 },
        { title: 'Role in the architecture', dataIndex: 'role', key: 'role' },
      ]}
      dataSource={integrationRows}
    />
  </SectionCard>
);

export default IntegrationsSection;

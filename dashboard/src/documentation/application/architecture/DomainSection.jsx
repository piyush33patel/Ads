import { Table, Typography } from 'antd';
import { ClusterOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const domainRows = [
  {
    key: '1',
    domain: 'Analytics and reporting',
    summary: 'Serves dashboard reports and supporting reporting pipelines.',
  },
  {
    key: '2',
    domain: 'Wrappers and site operations',
    summary: 'Manages wrappers, ad units, bidder configuration, and wrapper metadata.',
  },
  {
    key: '3',
    domain: 'User access and profile',
    summary: 'Builds profile payloads, maps users to domains, and supports operator-facing user administration.',
  },
  {
    key: '4',
    domain: 'Revenue share and payments',
    summary: 'Calculates payout-facing data, revenue-share mappings, and domain or bidder adjustments.',
  },
  {
    key: '5',
    domain: 'GAM and ads.txt',
    summary: 'Handles Google Ad Manager integration state and ads.txt management or publication flows.',
  },
  {
    key: '6',
    domain: 'Logging and ingestion',
    summary: 'Accepts operational logs and ingestion payloads that feed downstream reporting or analysis.',
  },
];

const DomainSection = () => (
  <SectionCard
    icon={<ClusterOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Main Backend Domains"
    id="backend-domains"
  >
    <Paragraph>
      The backend is feature-partitioned by business capability instead of by a single generic API layer. That makes it
      easier to track which controller and service families power a given screen or integration.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Domain', dataIndex: 'domain', key: 'domain', width: 220 },
        { title: 'What it covers', dataIndex: 'summary', key: 'summary' },
      ]}
      dataSource={domainRows}
    />
  </SectionCard>
);

export default DomainSection;

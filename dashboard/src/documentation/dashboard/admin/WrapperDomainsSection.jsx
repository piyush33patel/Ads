import { Alert, Table, Typography } from 'antd';
import { ClusterOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const fieldRows = [
  { key: '1', field: 'URLs', description: 'One or more full URLs (e.g. https://example.com). Each is validated as a proper URL. The hostname is extracted automatically.' },
  { key: '2', field: 'Display Name', description: 'A human-readable label for the wrapper, used throughout the dashboard as the domain/site name.' },
  { key: '3', field: 'Wrapper ID', description: 'A numeric identifier. Must contain only digits if provided.' },
  { key: '4', field: 'Network Code', description: 'The GAM network code associated with this wrapper. Links to the GAM Integration page.' },
  { key: '5', field: 'Client', description: 'An optional client label for grouping or identification.' },
];

const WrapperDomainsSection = () => (
  <SectionCard
    icon={<ClusterOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Wrapper & Domains"
    id="wrapper-and-domains"
  >
    <Paragraph>
      The Wrapper &amp; Domains tab at <IC>/admin/wrapper-domains</IC> manages the core domain
      configurations that underpin the entire platform. Wrappers define URLs, display names, GAM network
      codes, and client labels.
    </Paragraph>

    <Title level={5}>Table</Title>
    <Paragraph>
      The main table lists all wrappers with columns for URLs (showing each URL path), Display Name,
      Wrapper ID, Network Code, and Client. A search box filters by URL, display name, or wrapper ID.
      Each row has <strong>Edit</strong> and <strong>Delete</strong> actions.
    </Paragraph>

    <Title level={5}>Create / Edit modal</Title>
    <Paragraph>
      Both creating a new wrapper and editing an existing one use the same modal form with these fields:
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Field', dataIndex: 'field', key: 'field', width: 160 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={fieldRows}
    />

    <Paragraph>
      URLs are entered as tags in a free-text input. Each URL is validated
      using <IC>new URL()</IC> — invalid URLs are rejected with an error listing the problematic entries.
      On submit, the hostname is automatically extracted from each URL.
    </Paragraph>

    <Alert
      style={{ marginTop: 16 }}
      showIcon
      type="warning"
      message="Deleting a wrapper"
      description="Deleting a wrapper removes the domain configuration permanently. This may affect publisher domain mappings, revenue share settings, and any other feature that references this wrapper's display name or ID."
    />
  </SectionCard>
);

export default WrapperDomainsSection;

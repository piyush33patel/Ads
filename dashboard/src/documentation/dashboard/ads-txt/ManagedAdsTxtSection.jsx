import { Table, Typography } from 'antd';
import { EditOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const apiRows = [
  { key: '1', method: 'GET', path: 'ads-txt/managed/{host}', description: 'Fetch the managed content for a domain. Returns 404 if not yet managed.' },
  { key: '2', method: 'PUT', path: 'ads-txt/managed/{host}', description: 'Save or update the managed content. Triggers CloudFront invalidation for the public URL.' },
];

const ManagedAdsTxtSection = () => (
  <SectionCard
    icon={<EditOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Managed Ads.txt"
    id="managed-ads-txt"
  >
    <Paragraph>
      Clicking <strong>Manage</strong> on a URL row opens a modal for that domain's managed ads.txt file. If the
      domain has not been managed before (API returns 404), the modal indicates this and provides a
      <strong> Manage</strong> button that opens an empty editor to begin creating the file.
    </Paragraph>

    <Title level={5}>Hosted URL</Title>
    <Paragraph>
      Once a managed file exists, the modal displays the public hosted URL in the format:
    </Paragraph>
    <Paragraph>
      <IC>https://ads-txt.example.com/&#123;host&#125;/ads.txt</IC>
    </Paragraph>
    <Paragraph>
      This URL can be copied to clipboard or opened in a new tab directly from the modal. Publishers point
      their DNS or CNAME to this URL so the managed content is served on their domain.
    </Paragraph>

    <Title level={5}>Editing and saving</Title>
    <Paragraph>
      The edit flow mirrors the global modal — a text area for editing, with <strong>Save</strong> and
      <strong> Cancel</strong> buttons. On save, the backend writes the file to S3
      at <IC>files-bucket/configuration-files/managed-ads-txt/&#123;host&#125;.txt</IC> and invalidates the CloudFront
      distribution so the public URL reflects the change immediately.
    </Paragraph>

    <Title level={5}>API endpoints</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Method', dataIndex: 'method', key: 'method', width: 80 },
        { title: 'Path', dataIndex: 'path', key: 'path', width: 260, render: (v) => <IC>{v}</IC> },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={apiRows}
    />
  </SectionCard>
);

export default ManagedAdsTxtSection;

import { Table, Typography } from 'antd';
import { TableOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph, Title } = Typography;

const columnRows = [
  { key: '1', column: 'Network Code', description: 'The GAM network code. Sortable alphabetically.' },
  { key: '2', column: 'Wrappers Count', description: 'Number of wrappers configured with this network code.' },
  { key: '3', column: 'Connection Status', description: 'A clickable Google icon — green if OAuth credentials are stored and valid, gray if not connected. Hovering shows the connection date (if connected) or a prompt to connect.' },
];

const NetworkTableSection = () => (
  <SectionCard
    icon={<TableOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Network Table"
    id="network-table"
  >
    <Title level={5}>Columns</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Column', dataIndex: 'column', key: 'column', width: 180 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={columnRows}
    />

    <Title level={5}>Expandable rows</Title>
    <Paragraph>
      Each row can be expanded to reveal the list of wrappers associated with that network code, showing
      each wrapper's ID and display name.
    </Paragraph>

    <Paragraph>
      Network codes are derived from all wrapper configurations in the database. Only wrappers that have
      a network code set are included — wrappers with no network code are excluded from this page.
    </Paragraph>
  </SectionCard>
);

export default NetworkTableSection;

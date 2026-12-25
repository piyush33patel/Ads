import { Table, Typography } from 'antd';
import { LockOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const accessRows = [
  { key: '1', role: 'Admin (normal mode)', email: "'admin'", scope: 'All domains across all wrappers.' },
  { key: '2', role: 'Admin (publisher mode)', email: 'Selected publisher email', scope: 'Only domains mapped to the selected publisher.' },
  { key: '3', role: 'Publisher (non-admin)', email: 'Logged-in user email', scope: 'Only the publisher\'s own domains.' },
];

const AccessSection = () => (
  <SectionCard
    icon={<LockOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Access and Identity"
    id="access-and-identity"
  >
    <Paragraph>
      The API request sent by the page includes an <strong>email identity</strong> that determines which
      domains are returned. The backend validates this identity against the authenticated user's JWT token
      and restricts data accordingly.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Role', dataIndex: 'role', key: 'role', width: 200 },
        { title: 'Email sent', dataIndex: 'email', key: 'email', width: 220, render: (v) => <IC>{v}</IC> },
        { title: 'Data scope', dataIndex: 'scope', key: 'scope' },
      ]}
      dataSource={accessRows}
    />
  </SectionCard>
);

export default AccessSection;

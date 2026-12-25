import { Alert, Table, Typography } from 'antd';
import { UserOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const actionRows = [
  { key: '1', action: 'Add a new user', description: 'Opens a modal to create a Cognito user. Requires an email address and a temporary password (min 8 characters, must include uppercase, lowercase, digit, and special character).' },
  { key: '2', action: 'Map user to domain', description: 'Opens a modal to associate a publisher email with one or more domains. The email dropdown shows only publisher (non-admin) users; the domain dropdown lists all domains from the admin\'s profile.' },
  { key: '3', action: 'Remove user from domain', description: 'Opens a searchable list of all domain-to-email mappings. Each mapping can be individually removed via a confirmation popover.' },
];

const UserManagementSection = () => (
  <SectionCard
    icon={<UserOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="User Management"
    id="user-management"
  >
    <Paragraph>
      The User Management tab at <IC>/admin/user-management</IC> displays all platform users split
      into two sub-tabs: <strong>Admins</strong> and <strong>Publishers</strong> (default). A search box
      filters users by email, client name, or domain.
    </Paragraph>

    <Title level={5}>User cards</Title>
    <Paragraph>
      Each user is shown as a card displaying their email. Publisher cards additionally show client names
      and domain tags (these details can be toggled on/off via display settings persisted
      in <IC>localStorage</IC>). Publisher cards have two actions:
    </Paragraph>
    <ul>
      <li><strong>Manage</strong> — Navigates to the publisher's revenue share configuration page.</li>
      <li><strong>Delete</strong> — Permanently deletes the Cognito user after confirmation.</li>
    </ul>

    <Title level={5}>Floating action buttons</Title>
    <Paragraph>
      Three actions are available via floating buttons at the bottom-right of the page:
    </Paragraph>
    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Action', dataIndex: 'action', key: 'action', width: 200 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={actionRows}
    />

    <Alert
      style={{ marginTop: 8 }}
      showIcon
      type="warning"
      message="Permanent deletion"
      description="Deleting a user removes them from Cognito permanently. This action cannot be undone. The user's domain mappings may persist and should be cleaned up separately if needed."
    />

    <Title level={5} style={{ marginTop: 24 }}>Promoting a User to Admin</Title>
    <Alert
      style={{ marginBottom: 16 }}
      showIcon
      type="error"
      message="Prerequisite: User Profile Required"
      description={
        <span>
          The user <strong>must already exist</strong> in the system (created via the dashboard UI's <em>Add a new user</em> action) before you can make them admin.
        </span>
      }
    />
    <Paragraph>
      Since user roles are managed via Cognito groups, promoting a user to an administrator must be done securely within the AWS Console:
    </Paragraph>
    <ol style={{ paddingLeft: 20, marginBottom: 16, lineHeight: '1.6' }}>
      <li>Open the <strong>AWS Cognito</strong> console and select the designated platform User Pool (User pool - 1jr04).</li>
      <li>In the left sidebar, under the <strong>User management</strong> menu, click on <strong>Groups</strong>.</li>
      <li>Select the <strong>admin</strong> group from the list, then click the <strong>Add user to group</strong> button.</li>
      <li>In the search box, change the search property filter to <strong>Email address</strong>.</li>
      <li>Search for the user's exact email address, select the target user, and click <strong>Add</strong>.</li>
    </ol>
    <Paragraph style={{ fontStyle: 'italic', fontWeight: 'bold'}}>
      Voila! The user is now an admin and will receive elevated dashboard privileges.
    </Paragraph>
  </SectionCard>
);

export default UserManagementSection;

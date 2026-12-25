import { Typography } from 'antd';
import { SettingOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<SettingOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The Admin section lives under <IC>/admin</IC> and is exclusively available to <strong>admin</strong> users.
      It is hidden when the dashboard is in publisher mode.
    </Paragraph>
    <Paragraph>
      This is the internal operator console for managing the platform's core configuration. It is organized
      into two tabs:
    </Paragraph>
    <ul>
      <li>
        <strong>User Management</strong> — Create, delete, and manage Cognito users. Map publishers to
        domains. Drill into individual publishers to configure revenue share and bidder ownership.
      </li>
      <li>
        <strong>Wrapper &amp; Domains</strong> — Create, edit, and delete wrapper configurations that define
        how domains, URLs, GAM network codes, and client labels are organized.
      </li>
    </ul>
    <Paragraph>
      The default view is <IC>/admin/user-management</IC>. Clicking between tabs updates the URL and the
      visible content without a full page reload.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

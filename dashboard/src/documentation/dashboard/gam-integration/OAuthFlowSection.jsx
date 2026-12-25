import { Alert, Table, Typography } from 'antd';
import { LinkOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const flowSteps = [
  { key: '1', step: 'Initiate', description: 'Clicking the gray Google icon fetches an OAuth authorization URL from the backend and redirects the browser to Google\'s consent screen.' },
  { key: '2', step: 'Authorize', description: 'The user grants access to the Google Ad Manager API scope on Google\'s consent page.' },
  { key: '3', step: 'Callback', description: 'Google redirects back to the GAM Integration page with an authorization code. The page exchanges this code via the backend, which stores the access and refresh tokens.' },
  { key: '4', step: 'Validation', description: 'The backend verifies the token has access to the requested network code by calling the GAM networks API. If the network is not found, the token is revoked and an error is shown.' },
];

const OAuthFlowSection = () => (
  <SectionCard
    icon={<LinkOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="OAuth Flow"
    id="oauth-flow"
  >
    <Title level={5}>Connecting a network</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Step', dataIndex: 'step', key: 'step', width: 120 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={flowSteps}
    />

    <Paragraph>
      The network code is stored in <IC>sessionStorage</IC> before the redirect so it can be recovered
      when Google redirects back. A guard prevents the callback from being processed more than once.
    </Paragraph>

    <Title level={5}>Disconnecting a network</Title>
    <Paragraph>
      Clicking the green Google icon on a connected network triggers a disconnect. The backend attempts
      to revoke the Google OAuth token (best-effort — the credential is deleted from the database
      regardless of whether the revocation succeeds). The table refreshes automatically after disconnect.
    </Paragraph>

    <Alert
      style={{ marginTop: 16, marginBottom: 16 }}
      showIcon
      type="warning"
      message="Downstream impact"
      description="Disconnecting a network removes the stored OAuth credentials. Any backend services that rely on these credentials (AdX replication, Open Bidding jobs, report fetching) will fail until the network is reconnected."
    />

    <Alert
      showIcon
      type="info"
      message="Error handling"
      description="If the user does not have access to the requested GAM network, or the GAM API is not enabled for the Google account, a specific error message is shown. Missing session data (e.g. if the browser cleared sessionStorage during the redirect) triggers a generic error prompting the user to try again."
    />
  </SectionCard>
);

export default OAuthFlowSection;

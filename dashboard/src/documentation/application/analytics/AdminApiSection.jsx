import { Typography, Alert, Divider } from 'antd';
import { UserSwitchOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC, BASE_URL } from '../../shared/components';

const { Title, Paragraph } = Typography;

const AdminApiSection = () => (
  <SectionCard
    icon={<UserSwitchOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="API Usage"
    id="admin-api"
  >
    <Paragraph>
      Admins can call the analytics endpoint directly (outside the dashboard) to pull reporting
      data across all domains. The flow has two steps: authenticate to obtain tokens, then make
      a <IC>GET</IC> request with <IC>pathEmail</IC> set to <IC>admin</IC>.
    </Paragraph>

    <Divider />

    <Title level={5}>Step 1 — Authenticate</Title>
    <Paragraph>
      Obtain access and ID tokens by posting your admin credentials to the auth endpoint.
    </Paragraph>

    <Title level={5} style={{ marginTop: 24 }}>Endpoint</Title>
    <CodeBlock language="https">{`POST ${BASE_URL}/api/v1/auth/token
Content-Type: application/json`}</CodeBlock>

    <Title level={5} style={{ marginTop: 24 }}>Request Body</Title>
    <CodeBlock language="json">{`{
  "email": "admin@example.com",
  "password": "your-password"
}`}</CodeBlock>

    <Title level={5} style={{ marginTop: 24 }}>Successful Response (200 OK)</Title>
    <CodeBlock language="json">{`{
  "accessToken": "eyJraWQiOiJKbW...",
  "idToken": "eyJraWQiOiJwVU...",
  "refreshToken": "eyJjdHkiOiJKV...",
  "tokenType": "Bearer",
  "expiresIn": 14400,
  "success": true,
  "message": "Authentication successful",
  "correlationId": "..."
}`}</CodeBlock>

    <Alert
      type="warning"
      showIcon
      message="Token Expiry"
      description={
        <span>
          Tokens expire after <IC>expiresIn</IC> seconds (typically 14400 = 4 hours).
          Re-authenticate when your token expires.
        </span>
      }
      style={{ marginTop: 16 }}
    />

    <Divider />

    <Title level={5}>Step 2 — Call the Analytics Endpoint</Title>
    <Paragraph>
      With tokens in hand, make a <IC>GET</IC> request to the analytics endpoint.
      Use <IC>admin</IC> as the <IC>pathEmail</IC> to query across all domains.
      Pass the tokens via <IC>Authorization</IC> and <IC>X-ID-Token</IC> headers.
    </Paragraph>

    <Title level={5} style={{ marginTop: 24 }}>Endpoint</Title>
    <CodeBlock language="https">{`GET ${BASE_URL}/api/v1/analytics/admin/
Authorization: Bearer <accessToken>
X-ID-Token: <idToken>`}</CodeBlock>

    <Paragraph style={{ marginTop: 16 }}>
      Refer to the <a href="#endpoint">API Endpoint</a> section above for the full list of
      query parameters (<IC>reports</IC>, <IC>dateFrom</IC>, <IC>dateTo</IC>, <IC>dimensions</IC>, <IC>metrics</IC>, <IC>filters</IC>).
    </Paragraph>

    <Title level={5} style={{ marginTop: 24 }}>Example Request</Title>
    <CodeBlock language="https">{`GET ${BASE_URL}/api/v1/analytics/admin/?reports=prebid,adx&dateFrom=2025-01-01&dateTo=2025-01-31&dimensions=date,domain&metrics=revenue,impressions,cpm,pageViews&filters=[]`}</CodeBlock>

    <Title level={5} style={{ marginTop: 24 }}>Successful Response (200 OK)</Title>
    <CodeBlock language="json">{`{
  "data": [
    {
      "date": "2025-01-01",
      "domain": "example.com",
      "revenue": 142.56,
      "impressions": 58320,
      "cpm": 2.44,
      "pageViews": 12400
    }
  ],
  "status": "SUCCESS",
  "correlationId": "abc-123-def"
}`}</CodeBlock>

    <Divider />

    <Title level={5}>Full cURL Example</Title>
    <Paragraph>
      Authenticate first, then use the returned tokens to call the analytics endpoint:
    </Paragraph>

    <Title level={5} style={{ marginTop: 16 }}>1. Get tokens</Title>
    <CodeBlock language="bash">{`curl -X POST ${BASE_URL}/api/v1/auth/token \\
  -H "Content-Type: application/json" \\
  -d '{
    "email": "admin@example.com",
    "password": "your-password"
  }'`}</CodeBlock>

    <Title level={5} style={{ marginTop: 24 }}>2. Fetch analytics data</Title>
    <CodeBlock language="bash">{`curl -G "${BASE_URL}/api/v1/analytics/admin/" \\
  -H "Authorization: Bearer eyJraWQiOiJKbW..." \\
  -H "X-ID-Token: eyJraWQiOiJwVU..." \\
  --data-urlencode "reports=prebid,adx" \\
  --data-urlencode "dateFrom=2025-01-01" \\
  --data-urlencode "dateTo=2025-01-31" \\
  --data-urlencode "dimensions=date,domain" \\
  --data-urlencode "metrics=revenue,impressions,cpm,pageViews" \\
  --data-urlencode "filters=[]"`}</CodeBlock>
  </SectionCard>
);

export default AdminApiSection;

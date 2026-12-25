import { Table, Typography } from 'antd';
import { ApiOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const paramRows = [
  { key: 'reports', param: 'reports', type: 'String', description: 'Comma-separated report types to fetch (prebid, adx, aps, open_bidding, prebid_insights, total_impressions).' },
  { key: 'dateFrom', param: 'dateFrom', type: 'String', description: 'Start date in yyyy-MM-dd format.' },
  { key: 'dateTo', param: 'dateTo', type: 'String', description: 'End date in yyyy-MM-dd format.' },
  { key: 'dimensions', param: 'dimensions', type: 'List<String>', description: 'Group-by dimensions (e.g. date, domain, country, bidderCode, adUnit).' },
  { key: 'metrics', param: 'metrics', type: 'List<String>', description: 'Metrics to compute (e.g. revenue, impressions, cpm, pageViews, sessions, fillRate).' },
  { key: 'filters', param: 'filters', type: 'String (JSON)', description: 'JSON array of filter objects with dimension, filterType, pattern, and selectFromList fields.' },
];

const EndpointSection = () => (
  <SectionCard
    icon={<ApiOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="API Endpoint"
    id="endpoint"
  >
    <CodeBlock language="http">{`GET /api/v1/analytics/{pathEmail}/`}</CodeBlock>

    <Paragraph>
      The <IC>pathEmail</IC> path variable determines which publisher's data to query.
      Use <IC>admin</IC> as the path email to query across all domains. The request must
      include a valid authentication token (enforced by the <IC>@Authenticate</IC> annotation),
      and the token's email is compared against <IC>pathEmail</IC> for authorization.
    </Paragraph>

    <Title level={5} style={{ marginTop: 16 }}>Query parameters</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Parameter', dataIndex: 'param', key: 'param', render: (v) => <IC>{v}</IC>, width: 130 },
        { title: 'Type', dataIndex: 'type', key: 'type', width: 130 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={paramRows}
    />

    <Title level={5} style={{ marginTop: 24 }}>Example request</Title>
    <CodeBlock language="http">{`GET /api/v1/analytics/admin/?reports=prebid,adx&dateFrom=2025-01-01&dateTo=2025-01-31&dimensions=date,domain&metrics=revenue,impressions,cpm,pageViews&filters=[]`}</CodeBlock>

    <Title level={5} style={{ marginTop: 24 }}>Response structure</Title>
    <Paragraph>
      Returns an <IC>AnalyticsResponseDto</IC> with a <IC>data</IC> array
      of <IC>AnalyticsRowDto</IC> objects, a <IC>status</IC> field
      ("SUCCESS"), and a <IC>correlationId</IC> for tracing.
    </Paragraph>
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
  </SectionCard>
);

export default EndpointSection;

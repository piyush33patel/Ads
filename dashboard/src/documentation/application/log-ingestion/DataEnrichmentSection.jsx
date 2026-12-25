import { Table, Typography } from 'antd';
import { ExperimentOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title, Text } = Typography;

const enrichmentRows = [
  {
    key: '1',
    field: 'country',
    how: 'The service reads the X-Forwarded-For header from the incoming HTTP request to determine the visitor\'s IP address. It then performs a GeoIP lookup to resolve the two-letter country code (e.g. "US", "DE").',
  },
  {
    key: '2',
    field: 'browserCategory',
    how: 'Parses the User-Agent header to classify the browser into categories such as Chrome, Firefox, Safari, or Edge.',
  },
  {
    key: '3',
    field: 'deviceCategory',
    how: 'Parses the same User-Agent header to determine whether the visitor is on a desktop, mobile, or tablet device.',
  },
  {
    key: '4',
    field: 'operatingSystem',
    how: 'Extracts the operating system (Windows, macOS, Android, iOS, Linux, etc.) from the User-Agent header.',
  },
];

const baseFieldRows = [
  { key: '1', field: 'uuid', description: 'Unique identifier for the individual event.' },
  { key: '2', field: 'sessionUuid', description: 'Unique identifier grouping all events from a single visitor session.' },
  { key: '3', field: 'datetime', description: 'Timestamp of the event. The server overwrites this with the current server time for consistency.' },
  { key: '4', field: 'domain', description: 'The publisher domain where the event occurred (e.g. "example-publisher.com").' },
  { key: '5', field: 'url', description: 'The specific page URL on the publisher site.' },
  { key: '6', field: 'wrapId', description: 'Identifier for the wrapper configuration running on the page.' },
  { key: '7', field: 'country', description: 'Two-letter country code — added by the server during enrichment.' },
  { key: '8', field: 'browserCategory', description: 'Browser name — added by the server during enrichment.' },
  { key: '9', field: 'deviceCategory', description: 'Device type (desktop, mobile, tablet) — added by the server during enrichment.' },
  { key: '10', field: 'operatingSystem', description: 'OS name — added by the server during enrichment.' },
];

const DataEnrichmentSection = () => (
  <SectionCard
    icon={<ExperimentOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Data Enrichment"
    id="data-enrichment"
  >
    <Paragraph>
      Before the log data is forwarded to AWS Firehose, the <IC>IngestionService</IC> enriches every record with
      metadata that is only available on the server. The browser-side JavaScript cannot reliably determine the
      visitor's country or provide a normalised device classification, so the backend derives these fields from
      HTTP headers that accompany the request.
    </Paragraph>

    <Title level={5}>Enrichment fields</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Field', dataIndex: 'field', key: 'field', render: (value) => <IC>{value}</IC>, width: 170 },
        { title: 'How it works', dataIndex: 'how', key: 'how' },
      ]}
      dataSource={enrichmentRows}
    />

    <Title level={5} style={{ marginTop: 24 }}>
      IP extraction logic
    </Title>
    <Paragraph>
      The <IC>X-Forwarded-For</IC> header can contain multiple IP addresses separated by commas (this happens due to
      the request passes through load balancers). The service iterates through them from left to right
      and uses the first one that is a valid IP address.
    </Paragraph>

  </SectionCard>
);

export default DataEnrichmentSection;

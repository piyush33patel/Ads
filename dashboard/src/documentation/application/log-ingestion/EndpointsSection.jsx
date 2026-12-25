import { Table, Typography, Tag } from 'antd';
import { ApiOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title, Text } = Typography;

const endpointRows = [
  {
    key: '1',
    endpoint: 'POST /api/v1/logs/bid-won',
    stream: 'log-stream',
    description:
      'Receives a list of bid-won events. Each record represents a single advertiser bid that won a programmatic auction on a publisher page.',
  },
  {
    key: '2',
    endpoint: 'POST /api/v1/logs/page-view',
    stream: 'log-stream',
    description:
      'Receives a list of page-view events. A page-view is recorded every time a visitor loads a page that contains the ad code.',
  },
  {
    key: '3',
    endpoint: 'POST /api/v1/logs/auction-end',
    stream: 'log-stream-auction-end',
    description:
      'Receives a list of auction-end events. An auction-end captures the full outcome of a header-bidding auction, including which bidders participated, what bids were received, and how long the auction lasted.',
  },
];

const EndpointsSection = () => (
  <SectionCard
    icon={<ApiOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="API Endpoints"
    id="endpoints"
  >
    <Paragraph>
      The controller exposes three <Tag color="blue">POST</Tag> endpoints. All three accept a JSON array
      sent as <IC>text/plain</IC> content type. The controller manually parses the raw text into strongly-typed Java
      objects using Jackson's <IC>ObjectMapper</IC>, which gives it flexibility to handle edge cases in the incoming
      payload format.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Endpoint', dataIndex: 'endpoint', key: 'endpoint', render: (value) => <IC>{value}</IC>, width: 270 },
        { title: 'Firehose Stream', dataIndex: 'stream', key: 'stream', render: (value) => <IC>{value}</IC>, width: 260 },
        { title: 'What It Captures', dataIndex: 'description', key: 'description', width: 240 },
      ]}
      dataSource={endpointRows}
    />

    
  </SectionCard>
);

export default EndpointsSection;

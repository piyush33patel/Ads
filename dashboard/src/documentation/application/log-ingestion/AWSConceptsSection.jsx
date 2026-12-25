import { Table, Typography } from 'antd';
import { CloudServerOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph, Title } = Typography;

const conceptRows = [
  {
    key: '1',
    concept: 'Amazon Kinesis Data Firehose',
    explanation:
      'A fully managed AWS service that captures, transforms, and loads streaming data into storage destinations like S3. Think of it as a high-speed conveyor belt: the application drops data records onto the belt, and Firehose handles buffering, batching, compressing, and delivering them without the application needing to manage any infrastructure.',
  },
  {
    key: '2',
    concept: 'Delivery Stream',
    explanation:
      'A named pipeline inside Firehose. Each delivery stream has its own configuration — buffer size, compression format, destination S3 bucket, and optional transformation. The platform uses two delivery streams: "log-stream" for bid-won and page-view events, and "log-stream-auction-end" for auction-end events. Splitting them allows different buffering or partitioning settings per event type.',
  },
  {
    key: '3',
    concept: 'PutRecordBatch API',
    explanation:
      'The AWS SDK method used by the backend to send multiple records to Firehose in a single API call. This is more efficient than sending records one at a time. The backend\'s FirehoseService converts each log record to JSON, wraps it in a Firehose Record object, and sends the batch. The response reports how many records failed (if any).',
  },
  {
    key: '4',
    concept: 'Amazon S3 (Simple Storage Service)',
    explanation:
      'The final destination for the log data. S3 is an object storage service where data is organized into "buckets" and "keys" (similar to folders and files). Firehose writes the data into the "logs-bucket" bucket in a time-based folder layout (e.g. year/month/day/hour), making it easy to query specific date ranges.',
  },
  {
    key: '5',
    concept: 'Amazon Athena',
    explanation:
      'A serverless query engine that lets you run SQL queries directly on data stored in S3. Once Firehose has delivered the log data to S3, Athena is used by the reporting services to aggregate and query it — this is what ultimately powers the analytics dashboard that operators and publishers use.',
  }
];

const streamRows = [
  {
    key: '1',
    stream: 'log-stream',
    constant: 'GenericConstants.FIREHOSE_DELIVERY_STREAM',
    events: 'Winning bids, Page views',
    destination: 'logs-bucket S3 bucket',
  },
  {
    key: '2',
    stream: 'log-stream-auction-end',
    constant: 'GenericConstants.FIREHOSE_DELIVERY_STREAM_AUCTION_END',
    events: 'Auction end',
    destination: 'logs-bucket S3 bucket (separate prefix)',
  },
];

const AWSConceptsSection = () => (
  <SectionCard
    icon={<CloudServerOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="AWS Concepts"
    id="aws-concepts"
  >
    <Paragraph>
      The Log Ingestion Controller relies on several AWS services to move data from the application into
      long-term storage. This section explains each service and concept in plain language for readers who
      may not be familiar with the AWS ecosystem.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Concept', dataIndex: 'concept', key: 'concept', width: 260 },
        { title: 'Plain-language explanation', dataIndex: 'explanation', key: 'explanation' },
      ]}
      dataSource={conceptRows}
    />

  </SectionCard>
);

export default AWSConceptsSection;

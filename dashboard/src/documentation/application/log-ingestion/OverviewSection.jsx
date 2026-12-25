import { Typography, Alert } from 'antd';
import { BookOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const OverviewSection = () => (
  <SectionCard icon={<BookOutlined style={{ color: ELECTRIC_AZURE }} />} title="Overview" id="overview">
    <Paragraph>
      The Log Ingestion Controller is the entry point for all real-time advertising event data that flows into the
      platform. Whenever a user visits a publisher website that runs our ad technology, the browser
      captures events such as page views, winning bids from advertisers, and auction outcomes. These events are
      sent as HTTP requests to this controller, which then forwards them into an AWS data pipeline for storage and
      later analysis.
    </Paragraph>
    <Alert
      type="info"
      showIcon
      style={{ marginTop: 12 }}
      message="No authentication required"
      description={
        <>
          Unlike most other controllers in the backend, this controller does not require any login or token.
          It is a public ingress endpoint because the callers are publisher websites (browser-side JavaScript),
          not dashboard users.
        </>
      }
    />

    <Title level={5} style={{ marginTop: 24 }}>AWS Data Pipeline — Firehose to S3</Title>
    <Paragraph>
      Once the controller receives event data, it forwards the records into <strong>AWS Kinesis Data
      Firehose</strong> via the <IC>PutRecordBatch</IC> API. Firehose batches and delivers the records into the <IC>logs-bucket</IC> S3 bucket
       Two dedicated delivery streams split the traffic by event type:
    </Paragraph>
    <Paragraph>
      <ul>
        <li>
          <strong>log-stream</strong> — carries <em>bid-won</em> and <em>page-view</em> events.
        </li>
        <li>
          <strong>log-stream-auction-end</strong> — carries <em>auction-end</em> events, which are
          separated because they contain significantly larger payloads (bidder requests, bids received, ad
          units, etc.) and warrant different buffering and partitioning tuning.
        </li>
      </ul>
    </Paragraph>

    <Title level={5} style={{ marginTop: 24 }}>Dynamic Partitioning</Title>
    <Paragraph>
      Both delivery streams have <strong>dynamic partitioning</strong> enabled with <strong>inline JSON
      parsing</strong>. Firehose inspects each incoming JSON record, extracts partition keys from the payload,
      and routes the record into a matching S3 prefix.
    </Paragraph>
    <Paragraph style={{ marginTop: 12 }}>
      This produces a Hive-style folder layout in S3 that Athena can leverage for <strong>partition
      pruning</strong>. A concrete example:
    </Paragraph>
    <CodeBlock language="text">{`s3://logs-bucket/logs/event=bid-won/domain=example.com/year=2026/month=04/day=14/`}</CodeBlock>
    <Paragraph style={{ marginTop: 12 }}>
      Because every query to Athena includes date ranges and event types, partition pruning means Athena
      only scans the relevant folders instead of the entire bucket — dramatically reducing query time and
      cost.
    </Paragraph>

    <Title level={5} style={{ marginTop: 24 }}>Buffering &amp; Delivery</Title>
    <Paragraph>
      Firehose holds incoming records in an internal buffer and flushes to S3 when <em>either</em> threshold
      is met:
    </Paragraph>
    <Paragraph>
      <ul>
        <li><strong>Buffer size:</strong> 128 MiB — a flush occurs once the buffered data reaches this size.</li>
        <li><strong>Buffer interval:</strong> 900 seconds (15 minutes) — a flush occurs after this duration even
        if the buffer has not filled.</li>
      </ul>
    </Paragraph>
    <Paragraph>
      This means data lands in S3 within at most 15 minutes of being sent to Firehose, balancing near real-time
      availability with efficient file sizes for downstream Athena queries.
    </Paragraph>

  </SectionCard>
);

export default OverviewSection;

import { Table, Typography } from 'antd';
import { ForkOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph, Title } = Typography;

const stageRows = [
  {
    key: '1',
    stage: '1. Browser event',
    description:
      'Ad code running in a visitor\'s browser collects events (winning bids, page views, auction results) and batches them into a JSON array.',
  },
  {
    key: '2',
    stage: '2. HTTP request',
    description:
      'The browser sends a POST request to one of the three endpoints. The controller receives the raw text body and parses it into a list of typed Java objects.',
  },
  {
    key: '3',
    stage: '3. Data enrichment',
    description:
      'The controller passes the parsed list and the original HTTP request for enrichment. Every record with server-side metadata such as country, browser type, device type, and operating system.',
  },
  {
    key: '4',
    stage: '4. Firehose delivery',
    description:
      'The enriched records are serialized back to JSON and sent to an AWS Kinesis Data Firehose delivery stream using the putRecordBatch API. Firehose accepts batches of records in a single call.',
  },
  {
    key: '5',
    stage: '5. S3 storage',
    description:
      'Firehose automatically delivers the data to an Amazon S3 bucket in a time-partitioned folder structure. From there, it is available for querying via AWS Athena and powers the dashboard reporting.',
  },
];

const DataFlowSection = () => (
  <SectionCard
    icon={<ForkOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Data Flow"
    id="data-flow"
  >
    <Paragraph>
      Understanding how data moves from a visitor's browser to the analytics dashboard requires following the
      request through several layers. Each stage adds value — from raw payload parsing through metadata
      enrichment and finally durable cloud storage.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Stage', dataIndex: 'stage', key: 'stage', width: 170 },
        { title: 'What Happens', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={stageRows}
    />

  </SectionCard>
);

export default DataFlowSection;

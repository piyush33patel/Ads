import { Table, Typography } from 'antd';
import { ForkOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph, Title } = Typography;

const flowRows = [
  {
    key: '1',
    step: '1. Request received',
    description:
      'The frontend sends a report request with date range, dimensions, metrics, and optional filters.',
  },
  {
    key: '2',
    step: '2. Service dispatch',
    description:
      'The controller resolves the correct ReportingService bean based on the report type (Prebid, AdX, APS, or Open Bidding).',
  },
  {
    key: '3',
    step: '3. Filter adjustment',
    description:
      'Domain display names from the frontend are translated to internal identifiers — host names for Prebid, wrapper IDs for AdX/APS/Open Bidding.',
  },
  {
    key: '4',
    step: '4. SQL construction',
    description:
      'Dimensions, metrics, date filters, and custom filters are assembled into a SQL SELECT statement using the builder pattern. For Prebid, a CTE is prepended.',
  },
  {
    key: '5',
    step: '5. Athena execution',
    description:
      'The final SQL string is submitted to AWS Athena. The service polls for completion and retrieves paginated results, with optional result caching.',
  },
  {
    key: '6',
    step: '6. Result mapping',
    description:
      'Raw Athena rows (Map<String, String>) are converted into typed AnalyticsRowDto objects. For AdX/APS/Open Bidding, wrapper IDs are mapped back to domain display names.',
  },
];

const QueryFlowSection = () => (
  <SectionCard
    icon={<ForkOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Query Execution Flow"
    id="query-flow"
  >
    <Paragraph>
      Every report request follows the same high-level pipeline regardless of the report type. The differences
      lie in which table is queried, how domain identifiers are resolved, and whether a CTE is used.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Step', dataIndex: 'step', key: 'step', width: 170 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={flowRows}
    />
  </SectionCard>
);

export default QueryFlowSection;

import { Table, Typography } from 'antd';
import { FormOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const fieldRows = [
  {
    key: '1',
    field: 'reports',
    type: 'string[]',
    description: 'One or more report sources such as prebid, adx, aps, or open_bidding.',
  },
  {
    key: '2',
    field: 'dateFrom / dateTo',
    type: 'YYYY-MM-DD',
    description: 'Date range taken from the preset date picker.',
  },
  {
    key: '3',
    field: 'dimensions',
    type: 'string[]',
    description: 'Selected grouping keys used to shape the rows in the result set.',
  },
  {
    key: '4',
    field: 'metrics',
    type: 'string[]',
    description: 'Selected measures returned for each row, subject to compatibility rules.',
  },
  {
    key: '5',
    field: 'filters',
    type: 'object[]',
    description: 'Optional filter objects transformed from the filter builder UI.',
  }
];

const BuildReportSection = () => (
  <SectionCard
    icon={<FormOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Build a Report"
    id="build-a-report"
  >
    <Paragraph>
      A report run starts in the builder card at the top of the page. Users select the date range, choose one or more
      report sources, and then define the dimensions and metrics that should come back from the analytics endpoint.
    </Paragraph>

    <Title level={5}>Request shape sent by the page</Title>
    <CodeBlock language="json">{`{
  "reports": ["prebid", "adx"],
  "dateFrom": "2026-04-01",
  "dateTo": "2026-04-07",
  "dimensions": ["date", "domain"],
  "metrics": ["impressions", "netRevenue"],
  "filters": []
}`}</CodeBlock>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Field', dataIndex: 'field', key: 'field', render: (value) => <IC>{value}</IC>, width: 180 },
        { title: 'Type', dataIndex: 'type', key: 'type', width: 150 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={fieldRows}
    />
  </SectionCard>
);

export default BuildReportSection;

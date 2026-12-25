import { Table, Typography } from 'antd';
import { TableOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const resultRows = [
  {
    key: '1',
    behavior: 'Result loading state',
    detail: 'The table shows a loading placeholder while the analytics request is in flight.',
  },
  {
    key: '2',
    behavior: 'Searchable dimension columns',
    detail: 'Dimension columns expose an inline search dropdown so users can narrow visible rows without rerunning the query.',
  },
  {
    key: '3',
    behavior: 'Client-side sorting',
    detail: 'Both dimensions and metrics are sortable in the rendered table after the response is returned.',
  },
  {
    key: '4',
    behavior: 'Display formatting',
    detail: 'Revenue and CPM-like metrics render as currency, viewability renders as a percent, and null values render as dashes.',
  },
  {
    key: '5',
    behavior: 'Row limit',
    detail: 'The in-browser table only renders the first 1000 rows to avoid performance issues.',
  },
  {
    key: '6',
    behavior: 'Correlation ID',
    detail: 'Admins can view and copy the correlation ID from the result metadata for debugging and support flows.',
  },
];

const ResultsSection = () => (
  <SectionCard
    icon={<TableOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Results Table"
    id="results-table"
  >
    <Paragraph>
      After a successful run, the page stores the analytics response and renders it through a dynamic table. The columns
      are derived from the selected dimensions and metrics, then reordered according to the active column-order queue.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Behavior', dataIndex: 'behavior', key: 'behavior', width: 200 },
        { title: 'Detail', dataIndex: 'detail', key: 'detail' },
      ]}
      dataSource={resultRows}
    />

    <Paragraph style={{ marginTop: 16 }}>
      If the result set is larger than <IC>500</IC> rows, the table shows a warning and only renders the first segment.
      The full response still remains available for export, which keeps the UI responsive without discarding the dataset.
    </Paragraph>
  </SectionCard>
);

export default ResultsSection;

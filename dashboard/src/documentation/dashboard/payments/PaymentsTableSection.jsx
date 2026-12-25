import { Alert, Table, Typography } from 'antd';
import { TableOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const columnRows = [
  { key: '1', column: 'Month', description: 'The revenue month formatted as "January 2026". The current calendar month is marked with an asterisk (*).' },
  { key: '2', column: 'Net Revenue', description: 'The net revenue for the month minus SaaS fees. If SaaS fees apply, an info icon shows a tooltip with the dollar amount deducted.' },
  { key: '3', column: 'Expected Payment Date', description: 'Calculated as the 1st of the month, three calendar months after the revenue month (e.g. January revenue → 1st April).' },
];

const PaymentsTableSection = () => (
  <SectionCard
    icon={<TableOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Payments Table"
    id="payments-table"
  >
    <Paragraph>
      The table lists one row per month, sorted in <strong>descending order</strong> (most recent month first).
    </Paragraph>

    <Title level={5}>Columns</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Column', dataIndex: 'column', key: 'column', width: 200 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={columnRows}
    />

    <Title level={5}>Domain filter</Title>
    <Paragraph>
      The multi-select dropdown at the top of the page controls which domains contribute to the monthly
      totals. By default all domains from the API response are selected. The dropdown provides <strong>Select
      all</strong> and <strong>Clear selection</strong> buttons. When no domains are selected, the table shows
      an empty state: "No payment data for the selected domains."
    </Paragraph>

    <Title level={5}>Monthly aggregation</Title>
    <Paragraph>
      The API returns data broken down by domain and month. The frontend filters rows by the selected
      domains, then <strong>groups by month</strong> and sums <IC>netRevenue</IC> and <IC>saasFees</IC>
      across all matching domains. The displayed "Net Revenue" value is the result
      of <IC>netRevenue − saasFees</IC>.
    </Paragraph>

    <Alert
      style={{ marginTop: 16 }}
      showIcon
      type="info"
      message="Current month indicator"
      description="The current calendar month's row is annotated with an asterisk (*) next to the month name to signal that the data is still accumulating and the final total may change."
    />
  </SectionCard>
);

export default PaymentsTableSection;

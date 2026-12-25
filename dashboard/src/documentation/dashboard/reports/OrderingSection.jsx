import { Table, Typography } from 'antd';
import { OrderedListOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const orderingRows = [
  {
    key: '1',
    feature: 'Sorting Order',
    purpose: 'Defines how rows are sorted after data is returned.',
    notes: 'Supports multi-field priority and per-field ascending or descending direction.',
  },
  {
    key: '2',
    feature: 'Column Order',
    purpose: 'Defines how columns are rendered from left to right.',
    notes: 'Accepts dimensions and metrics together, then appends any selected fields not already placed.',
  }
];

const OrderingSection = () => (
  <SectionCard
    icon={<OrderedListOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Sorting and Column Order"
    id="sorting-and-column-order"
  >
    <Paragraph>
      The Reports page separates data order from visual order. That distinction is important when a user wants to sort
      rows by one set of fields but present columns in a more readable sequence for review or export.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Feature', dataIndex: 'feature', key: 'feature', width: 180 },
        { title: 'Purpose', dataIndex: 'purpose', key: 'purpose', width: 240 },
        { title: 'Notes', dataIndex: 'notes', key: 'notes' },
      ]}
      dataSource={orderingRows}
    />

  </SectionCard>
);

export default OrderingSection;

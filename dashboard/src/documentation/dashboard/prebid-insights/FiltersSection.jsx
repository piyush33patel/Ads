import { Table, Typography } from 'antd';
import { FilterOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const filterGroups = [
  { key: '1', group: 'Request & Response Trend', dimensions: 'Domain, Ad Unit, Country' },
  { key: '2', group: 'Bidder Insights & Bidder Responses', dimensions: 'Domain, Bidder, Media Type, Ad Unit, Country' },
  { key: '3', group: 'Time to Respond', dimensions: 'Domain, Bidder, Media Type, Ad Unit, Country' },
  { key: '4', group: 'User ID Module Performance', dimensions: 'Domain, Country' },
];

const FiltersSection = () => (
  <SectionCard
    icon={<FilterOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Filters"
    id="filters"
  >
    <Paragraph>
      Clicking the <strong>Filters</strong> button opens a modal with four independent filter groups — one
      per chart section. Each group supports different dimensions depending on what the underlying query
      can accept.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Chart group', dataIndex: 'group', key: 'group', width: 280 },
        { title: 'Filterable dimensions', dataIndex: 'dimensions', key: 'dimensions' },
      ]}
      dataSource={filterGroups}
    />

    <Paragraph>
      The <strong>Apply to all</strong> option clones a filter into every chart group whose dimension list
      includes that dimension. On <strong>Apply</strong>, only charts whose filters actually changed are
      refetched — unchanged charts keep their current data.
    </Paragraph>
  </SectionCard>
);

export default FiltersSection;

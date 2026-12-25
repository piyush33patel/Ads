import { Alert, Table, Typography } from 'antd';
import { FilterOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const rows = [
  {
    key: '1',
    capability: 'Dimension-aware filters',
    behavior: 'The filter builder only offers dimensions that are currently compatible with the active report selection.',
  },
  {
    key: '2',
    capability: 'Dynamic value fetching',
    behavior: 'Ad unit filters fetch options on demand, while most other filters reuse profile-supplied reportFilterOptions.',
  },
  {
    key: '3',
    capability: 'Operator-specific payload',
    behavior: 'Multi-value operators become values arrays, while contains-style operators become pattern fields.',
  },
  {
    key: '4',
    capability: 'Metric compatibility guardrails',
    behavior: 'Selecting certain page-view metrics can disable incompatible filter dimensions and trigger a confirm-and-clear flow.',
  },
];

const FiltersSection = () => (
  <SectionCard
    icon={<FilterOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Filters"
    id="filters"
  >
    <Paragraph>
      Filters are optional, but they are central to turning a broad analytics query into an actionable report. The page
      uses the selected reports, dimensions, metrics, and user context to decide which filter choices are valid.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Capability', dataIndex: 'capability', key: 'capability', width: 220 },
        { title: 'Behavior', dataIndex: 'behavior', key: 'behavior' },
      ]}
      dataSource={rows}
    />

    <Alert
      style={{ marginTop: 20 }}
      showIcon
      type="warning"
      message="Important compatibility rule"
      description={
        <span>
          If the selected metric set includes page-view-oriented metrics such as <IC>pageViews</IC>, <IC>sessions</IC>,
          or <IC>netPageRpm</IC>, the form may clear conflicting filters before allowing the new metric selection.
        </span>
      }
    />
  </SectionCard>
);

export default FiltersSection;

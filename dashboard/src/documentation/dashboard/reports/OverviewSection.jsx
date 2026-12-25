import { Typography } from 'antd';
import { FileTextOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<FileTextOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The Reports page is the dashboard's ad-hoc query workspace. It lets operators choose one or more report sources,
      define dimensions and metrics, apply filters, and then inspect or export the result set.
    </Paragraph>
    <Paragraph>
      In the application, this experience lives at <IC>/reports</IC>. The page combines a report builder form, a
      server-backed analytics request, and a results table that supports searching, sorting, and export-oriented column
      ordering.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

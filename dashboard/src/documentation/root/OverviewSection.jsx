import { Typography } from 'antd';
import { BookOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../theme';
import { SectionCard, IC } from '../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard icon={<BookOutlined style={{ color: ELECTRIC_AZURE }} />} title="Overview" id="overview">
    <Paragraph>
      The documentation area collects product, application, and API references in one place so operators and
      publishers can navigate the platform with a consistent set of guides.
    </Paragraph>
    <Paragraph>
      This landing page is the entry point for everything under <IC>/documentation</IC>. It links to available
      documentation pages today and also shows the next planned pages so the structure is visible before every guide is
      fully written.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

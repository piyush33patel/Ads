import { Typography } from 'antd';
import { HomeOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<HomeOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The Home page is the default landing screen of the dashboard, accessible at <IC>/home</IC>. It provides
      a high-level snapshot of ad performance across all domains and date ranges. The page is divided into three
      main sections: <strong>Overall Performance</strong>, <strong>Revenue and Impression Breakdown</strong>,
      and <strong>Performance Metrics Breakdown</strong>.
    </Paragraph>
    <Paragraph>
      At the top of the page a sticky filter bar lets users pick a <strong>date range</strong> (Yesterday, 7D,
      MTD, 30D, Last Month) and select one or more <strong>domains</strong>. All charts and tables below
      react to these selections.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

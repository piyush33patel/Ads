import { Typography } from 'antd';
import { DollarOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<DollarOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The Payments page lives at <IC>/payments</IC> and provides a <strong>read-only</strong> monthly payout
      schedule for publishers. It is accessible to both admins and publishers — admins see data across all
      domains, while publishers see only their own.
    </Paragraph>
    <Paragraph>
      The page shows estimated <strong>net revenue after SaaS fees</strong> broken down by month, along with
      the <strong>expected payment date</strong> for each month. The page is purely an informational view derived from analytics data.
    </Paragraph>
    <Paragraph>
      A <strong>domain multi-select</strong> at the top allows filtering the view to specific domains.
      The date range is fixed automatically to cover from two months ago through the current month and
      cannot be changed by the user.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

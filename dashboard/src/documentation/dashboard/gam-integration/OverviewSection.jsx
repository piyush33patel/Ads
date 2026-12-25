import { Typography } from 'antd';
import { GoogleOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<GoogleOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The GAM Integration page lives at <IC>/gam-integration</IC> and is exclusively available
      to <strong>admin</strong> users. It is hidden when the dashboard is in publisher mode.
    </Paragraph>
    <Paragraph>
      This page provides an <strong>OAuth management interface</strong> for connecting Google Ad Manager
      (GAM) networks. It is <strong>not</strong> a GAM inventory or trafficking UI — it does not expose
      ad units, orders, line items, or key-values. Its sole purpose is to manage OAuth credentials per
      GAM network code so that downstream backend services (report replication, AdX/Open Bidding jobs)
      can authenticate with the GAM API.
    </Paragraph>
    <Paragraph>
      The page displays a table of all distinct GAM network codes found across configured wrappers,
      along with each network's connection status and the wrappers associated with it.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

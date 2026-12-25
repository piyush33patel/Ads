import { Typography } from 'antd';
import { CalculatorOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const SaasFeesSection = () => (
  <SectionCard
    icon={<CalculatorOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="SaaS Fees and Revenue Calculation"
    id="saas-fees"
  >
    <Title level={5}>What gets included</Title>
    <Paragraph>
      Not all revenue appears on the Payments page. The backend applies a <strong>bidder ownership
      filter</strong> that only includes revenue from bidders marked as Platform-owned. Revenue from
      publisher-owned bidders is excluded.
    </Paragraph>
    <Paragraph>
      After the ownership filter, rows are merged by <IC>domain + month</IC>, summing net revenue across
      all qualifying bidders.
    </Paragraph>

    <Title level={5}>SaaS fee formula</Title>
    <Paragraph>
      The SaaS fee for each domain-month combination is computed on the backend as:
    </Paragraph>
    <Paragraph>
      <IC>saasFees = (impressions × saasFeeRate) / 1000</IC>
    </Paragraph>
    <Paragraph>
      Where <IC>saasFeeRate</IC> is a per-domain value from the wrapper's revenue share configuration, and
      <IC> impressions</IC> is the total impression count (as recorded in GAM, as per{' '}
      <Link to="/documentation/application/replication#services">Total Impressions Replication</Link>) for that domain and month. The fee is proportional
      to impression volume.
    </Paragraph>

    <Title level={5}>Display in the table</Title>
    <Paragraph>
      The "Net Revenue" column shows <IC>netRevenue − saasFees</IC>. When <IC>saasFees</IC> is greater
      than zero, an info icon appears next to the amount. Hovering over it reveals a tooltip showing the
      dollar value charged as a SaaS fee for that month.
    </Paragraph>
  </SectionCard>
);

export default SaasFeesSection;

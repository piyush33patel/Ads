import { Alert, Typography } from 'antd';
import { CloudServerOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const DataFetchingSection = () => (
  <SectionCard
    icon={<CloudServerOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Data Fetching"
    id="data-fetching"
  >
    <Title level={5}>API endpoint</Title>
    <Paragraph>
      The page calls <IC>GET api/payments/&#123;email&#125;/?dateFrom=...&dateTo=...</IC> using RTK Query.
      The query is fired lazily when the page mounts and re-fires if the email identity changes. The RTK
      Query cache is set to <IC>keepUnusedDataFor: 0</IC>, so results are not retained after the component
      unmounts.
    </Paragraph>

    <Title level={5}>Fixed query parameters</Title>
    <Paragraph>
      Unlike the Reports page, the Payments query is not user-configurable. The backend always fetches data
      for reports <IC>prebid, adx, aps, open_bidding</IC>, dimensions <IC>month, domain, bidderCode</IC>,
      and metric <IC>netRevenue</IC>. Filters are empty.
    </Paragraph>

    <Alert
      style={{ marginTop: 4, marginBottom: 16 }}
      showIcon
      type="warning"
      message="Server-side caching"
      description="Payment data is cached in Redis with a 1-day TTL after the first fetch from the page. This means that revenue changes from the current day may not appear until the cache expires or is invalidated."
    />

    <Title level={5}>Date range</Title>
    <Paragraph>
      The frontend automatically sets the date range from the <strong>start of the month two months
      ago</strong> through the <strong>end of the current month</strong>. There is no date picker on
      the page — the range is fixed and cannot be changed by the user.
    </Paragraph>
  </SectionCard>
);

export default DataFetchingSection;

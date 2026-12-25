import { Typography } from 'antd';
import { BookOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<BookOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The <IC>AnalyticsController</IC> is the single entry point for all dashboard reporting data. It
      exposes one GET endpoint that accepts query parameters describing the desired report types,
      date range, dimensions, metrics, and filters, and returns a unified JSON response.
    </Paragraph>
    <Paragraph>
      Rather than executing a single query, the controller delegates to
      an <IC>AnalyticsService</IC> that runs a <strong>pipeline of handlers</strong>. Each handler
      performs one step — access control, metric bootstrapping, report fetching, enrichment with
      page-view / session / ad-request data, country naming, and final formatting — before the
      result is returned to the frontend.
    </Paragraph>
    <Paragraph>
      This pipeline design means that a single API call can fuse data from multiple Athena report
      types (Prebid, AdX, APS, Open Bidding, Prebid Insights) and enrich it with other
      metrics like Page RPM, Session RPS, and Fill Rate
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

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
      All reporting data in the platform is queried through <b>AWS Athena</b>, a serverless SQL engine that
      runs queries directly against data stored in Amazon S3. Each report type — Prebid, AdX, Open Bidding,
      and APS has its own dedicated Athena table populated through different ingestion pipelines.
    </Paragraph>
    <Paragraph>
      <strong>Prebid</strong> data originates from browser-side events collected via the Log Ingestion
      pipeline and lands in the <IC>query_bid_won</IC> and <IC>query_page_view</IC> tables. Revenue share
      adjustments are applied at query time by joining with <IC>query_bidder_wrapper_revenue_share</IC>.
    </Paragraph>
    <Paragraph>
      <strong>Prebid Insights</strong> queries operate on the <IC>query_auction_end</IC> table, which
      stores the full <IC>auction_end</IC> event from prebid.js with nested arrays for ad units,
      bidder requests, bids received, and user IDs. Multiple sub-services unnest these arrays into
      separate CTEs that are joined together to compute metrics like bid rate, win rate, and bid density.
    </Paragraph>
    <Paragraph>
      <strong>Page Views</strong> and <strong>Sessions</strong> are also derived from
      the <IC>query_page_view</IC> table. Page views are a simple row count, while sessions use a
      multi-level CTE that segments events into 30-minute inactivity windows. These traffic metrics
      feed into derived calculations like Page RPM and Session RPS.
    </Paragraph>
    <Paragraph>
      <strong>AdX</strong>, <strong>Open Bidding</strong>, and <strong>APS</strong> data comes from
      replication pipelines that sync pre-aggregated data from the GAM into
      the <IC>adx_replication</IC>, <IC>open_bidding_replication</IC>, and <IC>aps_replication</IC> tables.
    </Paragraph>
    <Paragraph>
      On the backend, each report type has a dedicated <IC>ReportingService</IC> that constructs the SQL
      statement using the shared <IC>QueryBuilderService</IC>, submits it to Athena
      via <IC>AthenaQueryService</IC>, and transforms the raw result rows into <IC>AnalyticsRowDto</IC> objects
      for the frontend.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

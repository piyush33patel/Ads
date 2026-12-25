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
      The replication layer pulls reporting data from <strong>Google Ad Manager (GAM)</strong> via its
      Reporting API and persists it as Parquet files in S3. This gives the analytics pipeline a local,
      queryable copy of GAM metrics — so dashboards can query Athena instead of making live API calls
      to Google on every request.
    </Paragraph>
    <Paragraph>
      Four GAM replication services run on a cron schedule, each targeting a different revenue channel:
      <strong> AdX</strong>, <strong>APS (Amazon Publisher Services)</strong>,
      <strong> Open Bidding</strong>, and <strong>Total Impressions</strong>. All four implement follow the same high-level pattern:
    </Paragraph>
    <Paragraph>
      <ol style={{ paddingLeft: 20, margin: 0 }}>
        <li>Authenticate with GAM using stored OAuth credentials.</li>
        <li>Fetch a report for the given date range with channel-specific dimensions and columns.</li>
        <li>Remap raw GAM column names to internal field names via a static mapping.</li>
        <li>Clean and transform values (strip wrapId prefixes, normalise ad-unit names).</li>
        <li>Group the results by date and upload each partition as a Parquet file to S3.</li>
      </ol>
    </Paragraph>
    <Paragraph>
      A fifth service, <strong>Session Replication</strong>, follows the same Parquet-to-S3 output
      pattern but sources its data from <strong>Athena</strong> instead of GAM — it queries the
      session metric (via <IC>SessionReportingService</IC>) broken down by browser, country, date,
      device, domain, month, and OS, then writes date-partitioned Parquet files.
    </Paragraph>
    <Paragraph>
      The S3 output is partitioned by date, making Athena queries efficient.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

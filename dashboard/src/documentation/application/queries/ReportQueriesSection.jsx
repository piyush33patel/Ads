import { Typography, Divider } from 'antd';
import { ThunderboltOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const ReportQueriesSection = () => (
  <SectionCard
    icon={<ThunderboltOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Report-Specific Queries"
    id="report-queries"
  >
    <Paragraph>
      Each report type builds its SQL differently depending on the underlying table structure and
      how domain identifiers are stored. Below is a breakdown of each.
    </Paragraph>

    <Title level={5} id="prebid-queries">Prebid</Title>
    <Paragraph>
      Prebid queries are the most complex because they involve a <strong>CTE (Common Table Expression)</strong> that
      joins <IC>query_bid_won</IC> with <IC>query_bidder_wrapper_revenue_share</IC> to compute a revenue
      multiplier. The CTE filters by domain (host name), date range, partition date
      range, and the <IC>bid_won</IC> event type. Domains are identified by <strong>host names</strong> (e.g. <IC>example.com</IC>).
    </Paragraph>
    <CodeBlock language="sql">{`-- Prebid CTE structure
WITH cte_query_bid_won AS (
  SELECT
    datetime,
    won.domain AS "domain",
    won.bidderCode AS "bidderCode",
    COALESCE((100 - revenueShare) / 100, 1.0) AS "multiplier"
    -- additional dimensions/metrics as needed
  FROM query_bid_won AS won
    LEFT JOIN query_bidder_wrapper_revenue_share AS rev
      ON won.domain = rev.domain
      AND won.bidderCode = rev.bidderCode
  WHERE won.domain IN ('host1.com', 'host2.com')
    AND date(datetime) BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
    AND partition_date BETWEEN DATE '2024-12-31' AND DATE '2025-02-01'
    AND won.event = 'bid_won'
)
-- Outer query built by QueryBuilderService
SELECT date, domain, SUM(cpm * multiplier) AS revenue
FROM cte_query_bid_won
WHERE domain IN ('host1.com', 'host2.com')
  AND date BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
GROUP BY date, domain
ORDER BY date ASC`}</CodeBlock>

    <Divider />

    <Title level={5} id="adx-queries">AdX (Google Ad Exchange)</Title>
    <Paragraph>
      AdX queries operate on the <IC>adx_replication</IC> table which contains pre-aggregated daily
      data. Domains are identified by <strong>wrapper IDs</strong> rather than host names
    </Paragraph>
    <Paragraph>
      After query execution, the result set is mapped back to human-readable domain display names.
    </Paragraph>
    <CodeBlock language="sql">{`-- AdX query structure (no CTE needed)
SELECT date, wrapid AS domain, country,
       SUM(impressions) AS impressions,
       SUM(revenue) AS revenue
FROM adx_replication
WHERE wrapid IN ('123', '456')
  AND date BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
GROUP BY date, wrapid, country
ORDER BY date ASC`}</CodeBlock>

    <Divider />

    <Title level={5} id="open-bidding-queries">Open Bidding</Title>
    <Paragraph>
      Open Bidding queries follow the same pattern as AdX — pre-aggregated data
      in <IC>open_bidding_replication</IC>, domain filtering by wrapper ID, and post-query
      mapping. The table has fewer breakdown dimensions than AdX (no OS, browser category, or device category columns).
    </Paragraph>
    <CodeBlock language="sql">{`-- Open Bidding query structure
SELECT date, wrapid AS domain,
       SUM(impressions) AS impressions,
       SUM(revenue) AS revenue
FROM open_bidding_replication
WHERE wrapid IN ('123', '456')
  AND date BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
GROUP BY date, wrapid
ORDER BY date ASC`}</CodeBlock>

    <Divider />

    <Title level={5} id="aps-queries">APS (Amazon Publisher Services)</Title>
    <Paragraph>
      APS queries are structurally identical to Open Bidding — they
      query <IC>aps_replication</IC> with the same column set (date, adunit, country, wrapid,
      impressions, revenue). Domain filtering and result mapping work the same way.
    </Paragraph>
    <CodeBlock language="sql">{`-- APS query structure
SELECT date, wrapid AS domain,
       SUM(impressions) AS impressions,
       SUM(revenue) AS revenue
FROM aps_replication
WHERE wrapid IN ('123', '456')
  AND date BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
GROUP BY date, wrapid
ORDER BY date ASC`}</CodeBlock>
  </SectionCard>
);

export default ReportQueriesSection;

import { Typography, Divider, Table } from 'antd';
import { ExperimentOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const subServiceRows = [
  {
    key: '1',
    service: 'AdRequestService',
    table: 'query_auction_end',
    unnests: 'adUnits, refreshCounts',
    metrics: 'adRequests, extrapolatedAdRequests, zerothAdRequests',
    description: 'Unnests the adUnits array to count how many ad slots participated in each auction. Joins with a refresh-count unnest to associate each ad unit with its refresh count.',
  },
  {
    key: '2',
    service: 'BidderRequestsService',
    table: 'query_auction_end',
    unnests: 'bidderRequests → banner, refreshCounts',
    metrics: 'bidRequests',
    description: 'Unnests the bidderRequests struct array, then further unnests the banner array within each request to produce one row per bidder + ad unit. Joined with refresh counts.',
  },
  {
    key: '3',
    service: 'BidsReceivedService',
    table: 'query_auction_end',
    unnests: 'bidsReceived, refreshCounts',
    metrics: 'bidResponses, avgTimeToRespond, p90/p95/p99TimeToRespond',
    description: 'Unnests the bidsReceived struct array to extract individual bid response details (bidder code, CPM, time-to-respond, media type, size). Joined with refresh counts.',
  },
  {
    key: '4',
    service: 'ImpressionService',
    table: 'bid_responses_final_table + query_bid_won',
    unnests: '—',
    metrics: 'impressions (won bids)',
    description: 'Filters the bid_responses_final_table (from BidsReceivedService) to only rows where a matching requestId exists in query_bid_won with event = bid_won. Counts actual won impressions.',
  },
  {
    key: '5',
    service: 'UserIdService',
    table: 'query_auction_end',
    unnests: 'eIds',
    metrics: 'userIdSent',
    description: 'Unnests the eIds array (distinct user identity provider IDs). Cannot be broken down by bidder code or ad unit.',
  },
];

const derivedMetricRows = [
  { key: '1', metric: 'Bid Rate', formula: 'bidResponses / bidRequests', needs: 'BidsReceived + BidderRequests' },
  { key: '2', metric: 'Win Rate', formula: 'impressions / bidResponses', needs: 'Impressions + BidsReceived' },
  { key: '3', metric: 'Bid Density', formula: 'bidResponses / adRequests', needs: 'BidsReceived + AdRequest' },
];

const PrebidInsightsSection = () => (
  <SectionCard
    icon={<ExperimentOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Prebid Insights"
    id="prebid-insights"
  >
    <Paragraph>
      Prebid Insights queries are the most complex in the system. They operate on
      the <IC>query_auction_end</IC> table, which stores the <IC>auction_end</IC> event from
      prebid.js. Unlike other tables, this one contains <strong>nested arrays</strong> (ad units,
      bidder requests, bids received, user IDs, refresh counts) that need to be unnested
      via <IC>CROSS JOIN UNNEST</IC> to produce flat, queryable rows.
    </Paragraph>

    <Title level={5}>Architecture</Title>
    <Paragraph>
      <IC>PrebidInsightsReportingService</IC> orchestrates the query by checking which metrics
      the frontend requested and conditionally including only the sub-queries needed. Each
      sub-service builds its own CTE chain that unnests specific arrays
      from <IC>query_auction_end</IC>. The CTEs are combined into a
      single <IC>WITH</IC> clause, and a final <IC>SELECT</IC> joins them all
      using <IC>LEFT JOIN</IC> on the shared dimensions.
    </Paragraph>

    <Title level={5}>Sub-services</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      scroll={{ x: 900 }}
      columns={[
        { title: 'Service', dataIndex: 'service', key: 'service', render: (v) => <IC>{v}</IC>, width: 180 },
        { title: 'Unnests', dataIndex: 'unnests', key: 'unnests', render: (v) => <IC>{v}</IC>, width: 200 },
        { title: 'Metrics', dataIndex: 'metrics', key: 'metrics', width: 240 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={subServiceRows}
    />

    <Title level={5} style={{ marginTop: 24 }}>Derived metrics</Title>
    <Paragraph>
      Some metrics are not computed directly from a single sub-query but are derived by combining
      results from multiple CTE tables in the final SELECT:
    </Paragraph>
    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Metric', dataIndex: 'metric', key: 'metric', width: 140 },
        { title: 'Formula', dataIndex: 'formula', key: 'formula', render: (v) => <IC>{v}</IC>, width: 280 },
        { title: 'Requires', dataIndex: 'needs', key: 'needs' },
      ]}
      dataSource={derivedMetricRows}
    />

    <Divider />

    <Title level={5}>Ad Requests CTE</Title>
    <Paragraph>
      The <IC>AdRequestService</IC> builds a 3-step CTE. It first unnests
      the <IC>adUnits</IC> array (deduplicated) to get one row per ad unit per auction. A separate
      unnest of <IC>adUnits</IC> + <IC>refreshCounts</IC> in parallel produces the refresh-count
      mapping. The two are joined on ad unit + auction ID.
    </Paragraph>
    <CodeBlock language="sql">{`-- AdRequest CTE structure
ad_requests AS (
  SELECT sample, auctionId, adUnit, domain
  FROM query_auction_end
    CROSS JOIN UNNEST(array_distinct(adUnits)) AS t(adUnit)
  WHERE domain IN (...) AND date(datetime) BETWEEN ... AND ...
    AND partition_date BETWEEN ... AND ... AND event = 'auction_end'
),
ad_request_refresh_table AS (
  SELECT DISTINCT adUnit, sample, auctionId, refreshCount
  FROM query_auction_end
    CROSS JOIN UNNEST(adUnits, refreshCounts) AS t(adUnit, refreshCount)
  WHERE domain IN (...) AND ... AND event = 'auction_end'
),
ad_request_final_table AS (
  SELECT domain, T.auctionId, T.sample, T.adUnit, S.refreshCount
  FROM ad_requests AS T
    JOIN ad_request_refresh_table AS S
      ON T.adUnit = S.adUnit AND T.auctionId = S.auctionId
)`}</CodeBlock>

    <Divider />

    <Title level={5}>Bidder Requests CTE</Title>
    <Paragraph>
      The <IC>BidderRequestsService</IC> builds a 4-step CTE. It unnests
      the <IC>bidderRequests</IC> struct array, then further unnests
      the <IC>banner</IC> array within each request to get one row per bidder + ad unit. A
      separate refresh-count unnest is joined in the final step.
    </Paragraph>
    <CodeBlock language="sql">{`-- BidderRequests CTE structure
bid_requests AS (
  SELECT item, auctionId, domain
  FROM (
    SELECT bidderRequests, auctionId, domain
    FROM query_auction_end
    WHERE domain IN (...) AND ... AND event = 'auction_end'
  )
  CROSS JOIN UNNEST(bidderRequests) AS t(item)
),
bid_request_table AS (
  SELECT item.adUnit, auctionId, 'banner' AS mediaType,
         bidder AS "bidderCode", domain
  FROM bid_requests
    CROSS JOIN UNNEST(item.banner) AS b(bidder)
),
bid_request_refresh_table AS (
  SELECT DISTINCT adUnit, auctionId, refreshCount
  FROM query_auction_end
    CROSS JOIN UNNEST(adUnits, refreshCounts) AS t(adUnit, refreshCount)
  WHERE domain IN (...) AND ... AND event = 'auction_end'
),
bid_requests_final_table AS (
  SELECT bidderCode, T.auctionId, T.adUnit, mediaType,
         refreshCount, domain
  FROM bid_request_table AS T
    JOIN bid_request_refresh_table AS S
      ON T.adUnit = S.adUnit AND T.auctionId = S.auctionId
)`}</CodeBlock>

    <Divider />

    <Title level={5}>Bids Received CTE</Title>
    <Paragraph>
      The <IC>BidsReceivedService</IC> builds a 3-step CTE that unnests
      the <IC>bidsReceived</IC> struct array to extract individual bid response
      fields (bidder code, CPM, time-to-respond, media type, size). Joined with refresh counts.
    </Paragraph>
    <CodeBlock language="sql">{`-- BidsReceived CTE structure
bid_responses AS (
  SELECT auctionId, domain,
         response.bidderCode, response.adUnit, response.requestId,
         response.mediaType, response.cpm, response.currency,
         response.timeToRespond, response.size
  FROM query_auction_end
    CROSS JOIN UNNEST(COALESCE(bidsReceived)) AS t(response)
  WHERE domain IN (...) AND ... AND event = 'auction_end'
),
bid_response_refresh_table AS (
  SELECT DISTINCT adUnit, auctionId, refreshCount
  FROM query_auction_end
    CROSS JOIN UNNEST(adUnits, refreshCounts) AS t(adUnit, refreshCount)
  WHERE domain IN (...) AND ... AND event = 'auction_end'
),
bid_responses_final_table AS (
  SELECT domain, T.auctionId, bidderCode, T.adUnit, requestId,
         mediaType, cpm, currency, T.timeToRespond, refreshCount, size
  FROM bid_responses AS T
    JOIN bid_response_refresh_table AS S
      ON T.adUnit = S.adUnit AND T.auctionId = S.auctionId
)`}</CodeBlock>

    <Divider />

    <Title level={5}>Impressions CTE</Title>
    <Paragraph>
      The <IC>ImpressionService</IC> depends on the <IC>bid_responses_final_table</IC> CTE
      (from BidsReceivedService). It filters that result set to only include rows where
      a matching <IC>requestId</IC> exists in <IC>query_bid_won</IC> with <IC>event = 'bid_won'</IC>,
      identifying which bid responses actually won.
    </Paragraph>
    <CodeBlock language="sql">{`-- Impressions CTE structure (depends on BidsReceived)
impressions_table AS (
  SELECT r.*
  FROM bid_responses_final_table r
  WHERE EXISTS (
    SELECT 1 FROM query_bid_won
    WHERE domain IN (...) AND date(datetime) BETWEEN ... AND ...
      AND partition_date BETWEEN ... AND ...
      AND event = 'bid_won'
      AND requestId = r.requestId
  )
)`}</CodeBlock>

    <Divider />

    <Title level={5}>Final multi-table join</Title>
    <Paragraph>
      After all necessary CTEs are built, <IC>MultiTableJoinService</IC> generates
      a <IC>SELECT</IC> that <IC>LEFT JOIN</IC>s the CTE result tables on the shared
      dimensions. The first table is the base, and all others are left-joined to it. Derived
      metrics (bid rate, win rate, bid density) are computed in this final SELECT using the
      raw counts from each CTE.
    </Paragraph>
    <CodeBlock language="sql">{`-- Final join structure
SELECT table_A.date, table_A.domain, table_A.bidderCode,
       bidRequests, bidResponses, adRequests, impressions,
       bidResponses / NULLIF(bidRequests, 0) AS bidRate,
       impressions / NULLIF(bidResponses, 0) AS winRate,
       bidResponses / NULLIF(adRequests, 0) AS bidDensity
FROM query_auction_end_bidder_requests AS table_A
LEFT JOIN query_auction_end_bid_received AS table_B
  ON table_A.date = table_B.date AND table_A.domain = table_B.domain
     AND table_A.bidderCode = table_B.bidderCode
LEFT JOIN query_auction_end_ad_request AS table_C
  ON table_A.date = table_C.date AND table_A.domain = table_C.domain
LEFT JOIN impressions_auction_end AS table_D
  ON table_A.date = table_D.date AND table_A.domain = table_D.domain
     AND table_A.bidderCode = table_D.bidderCode`}</CodeBlock>
  </SectionCard>
);

export default PrebidInsightsSection;

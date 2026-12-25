import { Typography, Divider, Table } from 'antd';
import { EyeOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const sessionCteSteps = [
  {
    key: '1',
    step: '1. ordered_events',
    description:
      'Selects all page_view events for the target domains and date range from query_page_view. Assigns a row number (rn) per sessionUuid ordered by datetime, and converts datetime to Unix time for gap calculation.',
  },
  {
    key: '2',
    step: '2. with_session_start',
    description:
      'For each event, looks backwards within the same sessionUuid to find the earliest row that is still within 1800 seconds (30 minutes). The resulting session_start_rn marks the beginning of the session window the event belongs to.',
  },
  {
    key: '3',
    step: '3. cte_query_page_view',
    description:
      'Creates a unique session identifier (uq_session_rn) by concatenating sessionUuid with session_start_rn. Two events share the same uq_session_rn only if they belong to the same browser session and have no 30-minute gap between them.',
  },
];

const PageViewsSessionsSection = () => (
  <SectionCard
    icon={<EyeOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Page Views & Sessions"
    id="pageviews-sessions"
  >
    <Paragraph>
      Page views and sessions are both derived from the <IC>query_page_view</IC> table, but they are
      counted by separate reporting services with very different query strategies.
    </Paragraph>

    <Title level={5} id="pageview-query">Page Views</Title>
    <Paragraph>
      Page view counting is straightforward. <IC>PageViewReportingService</IC> queries
      the <IC>query_page_view</IC> table directly (no CTE) with an event
      filter of <IC>event = 'page_view'</IC>. The metric is a simple <IC>COUNT(*)</IC> — every
      matching row equals one page view.
    </Paragraph>
    <Paragraph>
      Domains are identified by <strong>host names</strong> (same as Prebid). The service applies both
      a <IC>date</IC> range filter on the datetime column and a <IC>partition_date</IC> range
      filter for efficient partition pruning in Athena.
    </Paragraph>
    <CodeBlock language="sql">{`-- Page View query structure
SELECT date, domain,
       COUNT(*) AS pageViews
FROM query_page_view
WHERE domain IN ('host1.com', 'host2.com')
  AND date(datetime) BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
  AND partition_date BETWEEN DATE '2024-12-31' AND DATE '2025-02-01'
  AND event = 'page_view'
GROUP BY date, domain
ORDER BY date ASC`}</CodeBlock>

    <Divider />

    <Title level={5} id="session-query">Sessions</Title>
    <Paragraph>
      Session counting is significantly more complex. A <strong>session</strong> is defined as a sequence
      of page-view events from the same <IC>sessionUuid</IC> where no gap between consecutive
      events exceeds <strong>30 minutes</strong> (1800 seconds). If a user is inactive for more than
      30 minutes and then returns, a new session begins even though the <IC>sessionUuid</IC> is
      the same.
    </Paragraph>

    <Title level={5} style={{ marginTop: 16 }}>CTE breakdown</Title>
    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'CTE Step', dataIndex: 'step', key: 'step', width: 200 },
        { title: 'What it does', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={sessionCteSteps}
    />

    <Title level={5} style={{ marginTop: 24 }}>Session metric</Title>
    <Paragraph>
      The session count metric is <IC>COUNT(DISTINCT uq_session_rn)</IC>. Because <IC>uq_session_rn</IC> encodes
      both the browser session identity and the session-start boundary, counting distinct values gives the
      exact number of sessions — even when a single <IC>sessionUuid</IC> spans multiple 30-minute windows.
    </Paragraph>

    <CodeBlock language="sql">{`-- Session query structure (full CTE)
WITH ordered_events AS (
  SELECT
    sessionUuid,
    datetime,
    domain,
    to_unixTime(datetime) AS event_unix,
    ROW_NUMBER() OVER (PARTITION BY sessionUuid ORDER BY datetime) AS rn
    -- additional dimensions as needed
  FROM query_page_view
  WHERE domain IN ('host1.com', 'host2.com')
    AND date(datetime) BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
    AND partition_date BETWEEN DATE '2024-12-31' AND DATE '2025-02-01'
    AND event = 'page_view'
),
with_session_start AS (
  SELECT *,
    (
      SELECT MIN(e2.rn)
      FROM ordered_events e2
      WHERE e2.sessionUuid = e1.sessionUuid
        AND e2.rn <= e1.rn
        AND e2.event_unix >= e1.event_unix - 1800
    ) AS session_start_rn
  FROM ordered_events e1
),
cte_query_page_view AS (
  SELECT *,
    CONCAT(sessionUuid, '=', CAST(session_start_rn AS VARCHAR)) AS uq_session_rn
  FROM with_session_start
)
-- Outer query built by QueryBuilderService
SELECT date, domain,
       COUNT(DISTINCT uq_session_rn) AS sessions
FROM cte_query_page_view
WHERE domain IN ('host1.com', 'host2.com')
  AND date BETWEEN DATE '2025-01-01' AND DATE '2025-01-31'
GROUP BY date, domain
ORDER BY date ASC`}</CodeBlock>
  </SectionCard>
);

export default PageViewsSessionsSection;

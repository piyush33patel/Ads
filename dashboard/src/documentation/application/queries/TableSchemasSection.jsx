import { Table, Typography, Collapse } from 'antd';
import { DatabaseOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Text } = Typography;

const schemaColumns = [
  { title: 'Column', dataIndex: 'name', key: 'name', render: (v) => <IC>{v}</IC>, width: 200 },
  { title: 'Type', dataIndex: 'type', key: 'type', width: 120 },
];

const queryBidWonSchema = [
  { key: 'adid', name: 'adid', type: 'string' },
  { key: 'requestid', name: 'requestid', type: 'string' },
  { key: 'biddercode', name: 'biddercode', type: 'string' },
  { key: 'adunitcode', name: 'adunitcode', type: 'string' },
  { key: 'adunit', name: 'adunit', type: 'string' },
  { key: 'mediatype', name: 'mediatype', type: 'string' },
  { key: 'cpm', name: 'cpm', type: 'float' },
  { key: 'currency', name: 'currency', type: 'string' },
  { key: 'netrevenue', name: 'netrevenue', type: 'boolean' },
  { key: 'timetorespond', name: 'timetorespond', type: 'int' },
  { key: 'refreshcount', name: 'refreshcount', type: 'int' },
  { key: 'country', name: 'country', type: 'string' },
  { key: 'countryregion', name: 'countryregion', type: 'string' },
  { key: 'datetime', name: 'datetime', type: 'timestamp' },
  { key: 'url', name: 'url', type: 'string' },
  { key: 'width', name: 'width', type: 'int' },
  { key: 'height', name: 'height', type: 'int' },
  { key: 'auctionid', name: 'auctionid', type: 'string' },
  { key: 'uuid', name: 'uuid', type: 'string' },
  { key: 'browser', name: 'browser', type: 'string' },
  { key: 'device', name: 'device', type: 'string' },
  { key: 'operatingsystem', name: 'operatingsystem', type: 'string' },
  { key: 'wrapid', name: 'wrapid', type: 'int' },
  { key: 'browsercategory', name: 'browsercategory', type: 'string' },
  { key: 'devicecategory', name: 'devicecategory', type: 'string' },
  { key: 'sessionuuid', name: 'sessionuuid', type: 'string' },
  { key: 'event', name: 'event', type: 'string' },
  { key: 'domain', name: 'domain', type: 'string' },
  { key: 'partition_date', name: 'partition_date', type: 'date' },
];

const revenueShareSchema = [
  { key: 'biddercode', name: 'biddercode', type: 'string' },
  { key: 'domain', name: 'domain', type: 'string' },
  { key: 'revenueshare', name: 'revenueshare', type: 'double' },
  { key: 'wrapid', name: 'wrapid', type: 'string' },
];

const pageViewSchema = [
  { key: 'country', name: 'country', type: 'string' },
  { key: 'countryregion', name: 'countryregion', type: 'string' },
  { key: 'datetime', name: 'datetime', type: 'timestamp' },
  { key: 'url', name: 'url', type: 'string' },
  { key: 'uuid', name: 'uuid', type: 'string' },
  { key: 'sessionuuid', name: 'sessionuuid', type: 'string' },
  { key: 'browser', name: 'browser', type: 'string' },
  { key: 'device', name: 'device', type: 'string' },
  { key: 'operatingsystem', name: 'operatingsystem', type: 'string' },
  { key: 'wrapid', name: 'wrapid', type: 'int' },
  { key: 'browsercategory', name: 'browsercategory', type: 'string' },
  { key: 'devicecategory', name: 'devicecategory', type: 'string' },
  { key: 'event', name: 'event', type: 'string' },
  { key: 'domain', name: 'domain', type: 'string' },
  { key: 'partition_date', name: 'partition_date', type: 'date' },
];

const adxReplicationSchema = [
  { key: 'date', name: 'date', type: 'string' },
  { key: 'adunit', name: 'adunit', type: 'string' },
  { key: 'country', name: 'country', type: 'string' },
  { key: 'wrapid', name: 'wrapid', type: 'string' },
  { key: 'operatingsystem', name: 'operatingsystem', type: 'string' },
  { key: 'browsercategory', name: 'browsercategory', type: 'string' },
  { key: 'devicecategory', name: 'devicecategory', type: 'string' },
  { key: 'impressions', name: 'impressions', type: 'bigint' },
  { key: 'revenue', name: 'revenue', type: 'double' },
  { key: 'measuredimpressions', name: 'measuredimpressions', type: 'bigint' },
  { key: 'viewedimpressions', name: 'viewedimpressions', type: 'bigint' },
];

const openBiddingSchema = [
  { key: 'date', name: 'date', type: 'string' },
  { key: 'adunit', name: 'adunit', type: 'string' },
  { key: 'country', name: 'country', type: 'string' },
  { key: 'wrapid', name: 'wrapid', type: 'string' },
  { key: 'impressions', name: 'impressions', type: 'bigint' },
  { key: 'revenue', name: 'revenue', type: 'double' },
];

const apsReplicationSchema = [
  { key: 'date', name: 'date', type: 'string' },
  { key: 'adunit', name: 'adunit', type: 'string' },
  { key: 'country', name: 'country', type: 'string' },
  { key: 'wrapid', name: 'wrapid', type: 'string' },
  { key: 'impressions', name: 'impressions', type: 'bigint' },
  { key: 'revenue', name: 'revenue', type: 'double' },
];

const queryAuctionEndSchema = [
  { key: 'event', name: 'event', type: 'string' },
  { key: 'country', name: 'country', type: 'string' },
  { key: 'countryregion', name: 'countryregion', type: 'string' },
  { key: 'datetime', name: 'datetime', type: 'timestamp' },
  { key: 'domain', name: 'domain', type: 'string' },
  { key: 'url', name: 'url', type: 'string' },
  { key: 'auctionid', name: 'auctionid', type: 'string' },
  { key: 'uuid', name: 'uuid', type: 'string' },
  { key: 'sessionuuid', name: 'sessionuuid', type: 'string' },
  { key: 'browser', name: 'browser', type: 'string' },
  { key: 'device', name: 'device', type: 'string' },
  { key: 'operatingsystem', name: 'operatingsystem', type: 'string' },
  { key: 'wrapid', name: 'wrapid', type: 'int' },
  { key: 'auctionend', name: 'auctionend', type: 'bigint' },
  { key: 'refreshcounts', name: 'refreshcounts', type: 'array<int>' },
  { key: 'adunits', name: 'adunits', type: 'array<string>' },
  { key: 'bidderrequests', name: 'bidderrequests', type: 'array<struct<...>>' },
  { key: 'bidsreceived', name: 'bidsreceived', type: 'array<struct<...>>' },
  { key: 'eids', name: 'eids', type: 'array<string>' },
  { key: 'devicecategory', name: 'devicecategory', type: 'string' },
  { key: 'browsercategory', name: 'browsercategory', type: 'string' },
  { key: 'sample', name: 'sample', type: 'int' },
];

const SchemaTable = ({ data }) => (
  <Table
    size="small"
    bordered
    pagination={false}
    columns={schemaColumns}
    dataSource={data}
    style={{ marginBottom: 8 }}
  />
);

const tables = [
  {
    key: 'query_bid_won',
    label: <><IC>query_bid_won</IC> — Prebid bid-won events</>,
    children: (
      <>
        <Paragraph>
          Stores every individual bid-won event sent from the browser. Each row represents a single winning bid
          with full auction context. Partitioned by <IC>event</IC>, <IC>domain</IC>,
          and <IC>partition_date</IC> for efficient querying.
        </Paragraph>
        <SchemaTable data={queryBidWonSchema} />
      </>
    ),
  },
  {
    key: 'query_bidder_wrapper_revenue_share',
    label: <><IC>query_bidder_wrapper_revenue_share</IC> — Revenue share mapping</>,
    children: (
      <>
        <Paragraph>
          A lookup table that maps each bidder + domain combination to its configured revenue share
          percentage. Joined with <IC>query_bid_won</IC> at query time to compute net revenue.
        </Paragraph>
        <SchemaTable data={revenueShareSchema} />
      </>
    ),
  },
  {
    key: 'query_page_view',
    label: <><IC>query_page_view</IC> — Page-view events</>,
    children: (
      <>
        <Paragraph>
          Contains one row per page-view event, used for impression and session analytics. Same
          partitioning scheme as <IC>query_bid_won</IC>.
        </Paragraph>
        <SchemaTable data={pageViewSchema} />
      </>
    ),
  },
  {
    key: 'query_auction_end',
    label: <><IC>query_auction_end</IC> — Prebid auction-end events (Prebid Insights)</>,
    children: (
      <>
        <Paragraph>
          Stores each <IC>auction_end</IC> event fired by prebid.js. Unlike the flat row-per-bid
          structure of <IC>query_bid_won</IC>, this table contains nested arrays — <IC>adunits</IC>, <IC>bidderrequests</IC>, <IC>bidsreceived</IC>, <IC>refreshcounts</IC>,
          and <IC>eids</IC> — that are unnested at query time via <IC>CROSS JOIN UNNEST</IC> to
          produce the Prebid Insights metrics.
        </Paragraph>
        <SchemaTable data={queryAuctionEndSchema} />
      </>
    ),
  },
  {
    key: 'adx_replication',
    label: <><IC>adx_replication</IC> — Google AdX pre-aggregated data</>,
    children: (
      <>
        <Paragraph>
          Pre-aggregated daily data replicated from Google Ad Exchange. Includes viewability
          metrics (<IC>measuredimpressions</IC>, <IC>viewedimpressions</IC>) plus
          breakdowns by OS, browser category, and device category.
        </Paragraph>
        <SchemaTable data={adxReplicationSchema} />
      </>
    ),
  },
  {
    key: 'open_bidding_replication',
    label: <><IC>open_bidding_replication</IC> — Open Bidding pre-aggregated data</>,
    children: (
      <>
        <Paragraph>
          Pre-aggregated daily data replicated from Google Open Bidding. Contains impression counts
          and revenue grouped by ad unit, country, and wrapper ID.
        </Paragraph>
        <SchemaTable data={openBiddingSchema} />
      </>
    ),
  },
  {
    key: 'aps_replication',
    label: <><IC>aps_replication</IC> — Amazon APS pre-aggregated data</>,
    children: (
      <>
        <Paragraph>
          Pre-aggregated daily data replicated from Amazon Publisher Services. Same structure
          as <IC>open_bidding_replication</IC> — impressions and revenue by ad unit, country,
          and wrapper ID.
        </Paragraph>
        <SchemaTable data={apsReplicationSchema} />
      </>
    ),
  },
];

const TableSchemasSection = () => (
  <SectionCard
    icon={<DatabaseOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Table Schemas"
    id="table-schemas"
  >
    <Paragraph>
      Below are the seven Athena tables used across all reporting queries. Expand each table to see its
      full column schema.
    </Paragraph>
    <Collapse items={tables} />
  </SectionCard>
);

export default TableSchemasSection;

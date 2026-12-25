import { Table, Typography } from 'antd';
import { CloudServerOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const adxDimensions = [
  { key: '1', field: 'date', gamField: 'DATE' },
  { key: '2', field: 'adUnit', gamField: 'AD_UNIT_NAME' },
  { key: '3', field: 'country', gamField: 'COUNTRY_CODE' },
  { key: '4', field: 'wrapId', gamField: 'CUSTOM_CRITERIA' },
  { key: '5', field: 'operatingSystem', gamField: 'OPERATING_SYSTEM_VERSION_NAME' },
  { key: '6', field: 'browserCategory', gamField: 'BROWSER_NAME' },
  { key: '7', field: 'deviceCategory', gamField: 'DEVICE_CATEGORY_NAME' },
];

const adxMetrics = [
  { key: '1', field: 'impressions', gamField: 'AD_EXCHANGE_LINE_ITEM_LEVEL_IMPRESSIONS' },
  { key: '2', field: 'revenue', gamField: 'AD_EXCHANGE_LINE_ITEM_LEVEL_REVENUE' },
  { key: '3', field: 'measuredImpressions', gamField: 'AD_EXCHANGE_ACTIVE_VIEW_MEASURABLE_IMPRESSIONS' },
  { key: '4', field: 'viewedImpressions', gamField: 'AD_EXCHANGE_ACTIVE_VIEW_VIEWABLE_IMPRESSIONS' },
];

const apsDimensions = [
  { key: '1', field: 'date', gamField: 'DATE' },
  { key: '2', field: 'adUnit', gamField: 'AD_UNIT_NAME' },
  { key: '3', field: 'country', gamField: 'COUNTRY_CODE' },
  { key: '4', field: 'wrapId', gamField: 'CUSTOM_CRITERIA' },
];

const apsMetrics = [
  { key: '1', field: 'impressions', gamField: 'TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS' },
  { key: '2', field: 'revenue', gamField: 'TOTAL_LINE_ITEM_LEVEL_CPM_AND_CPC_REVENUE' },
];

const obDimensions = [
  { key: '1', field: 'date', gamField: 'DATE' },
  { key: '2', field: 'adUnit', gamField: 'AD_UNIT_NAME' },
  { key: '3', field: 'country', gamField: 'COUNTRY_CODE' },
  { key: '4', field: 'wrapId', gamField: 'CUSTOM_CRITERIA' },
];

const obMetrics = [
  { key: '1', field: 'impressions', gamField: 'TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS' },
  { key: '2', field: 'revenue', gamField: 'TOTAL_LINE_ITEM_LEVEL_CPM_AND_CPC_REVENUE' },
  { key: '3', field: 'measuredImpressions', gamField: 'TOTAL_ACTIVE_VIEW_MEASURABLE_IMPRESSIONS' },
  { key: '4', field: 'viewedImpressions', gamField: 'TOTAL_ACTIVE_VIEW_VIEWABLE_IMPRESSIONS' },
];

const tiDimensions = [
  { key: '1', field: 'date', gamField: 'DATE' },
  { key: '2', field: 'wrapId', gamField: 'CUSTOM_CRITERIA' },
];

const tiMetrics = [
  { key: '1', field: 'impressions', gamField: 'TOTAL_LINE_ITEM_LEVEL_IMPRESSIONS' },
];

const sessionDimensions = [
  { key: '1', field: 'date', source: 'date(datetime)' },
  { key: '2', field: 'month', source: "DATE_FORMAT(datetime, '%Y-%m')" },
  { key: '3', field: 'domain', source: 'domain' },
  { key: '4', field: 'country', source: 'country' },
  { key: '5', field: 'browserCategory', source: 'browsercategory (normalised)' },
  { key: '6', field: 'deviceCategory', source: 'deviceCategory (normalised)' },
  { key: '7', field: 'operatingSystem', source: 'operatingSystem (normalised)' },
];

const sessionMetrics = [
  { key: '1', field: 'sessions', source: 'COUNT(DISTINCT uq_session_rn)' },
];

const sessionColumns = [
  { title: 'Internal Field', dataIndex: 'field', key: 'field', render: (v) => <IC>{v}</IC>, width: 180 },
  { title: 'Athena Source', dataIndex: 'source', key: 'source', render: (v) => <IC>{v}</IC> },
];

const mappingColumns = [
  { title: 'Internal Field', dataIndex: 'field', key: 'field', render: (v) => <IC>{v}</IC>, width: 180 },
  { title: 'GAM Dimension / Column', dataIndex: 'gamField', key: 'gamField', render: (v) => <IC>{v}</IC> },
];

const ServiceBlock = ({ title, s3Prefix, fileName, networkScope, filterClause, dimensions, metrics, extra }) => (
  <>
    <Title level={5} style={{ marginTop: 24 }}>
      {title}
    </Title>
    <Paragraph>
      <strong>S3 path:</strong> <IC>{`s3://logs-bucket/${s3Prefix}/<date>/${fileName}`}</IC>
    </Paragraph>
    <Paragraph>
      <strong>Network scope:</strong> {networkScope}
    </Paragraph>
    <Paragraph>
      <strong>GAM filter:</strong> <IC>{filterClause}</IC>
    </Paragraph>
    {extra}
    <Paragraph style={{ marginTop: 8 }}><strong>Dimensions</strong></Paragraph>
    <Table size="small" bordered pagination={false} columns={mappingColumns} dataSource={dimensions} />
    <Paragraph style={{ marginTop: 12 }}><strong>Metrics</strong></Paragraph>
    <Table size="small" bordered pagination={false} columns={mappingColumns} dataSource={metrics} />
  </>
);

const ServicesSection = () => (
  <SectionCard
    icon={<CloudServerOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Replication Services"
    id="services"
  >
    <Paragraph>
      The four GAM services fetch data from GAM, remap column names to internal fields, apply
      post-processing (wrapId cleanup, ad-unit name normalisation), and upload the result as
      date-partitioned Parquet files via <IC>ReplicationHelper</IC>. A fifth service,{' '}
      <IC>SessionReplication</IC>, follows the same Parquet-to-S3 output but sources its data from
      Athena rather than GAM (see below).
    </Paragraph>

    <ServiceBlock
      title="AdX Replication"
      s3Prefix="adx-replication"
      fileName="adx-data.parquet"
      networkScope="All GAM networks (iterates over every stored GamCredential)."
      filterClause="CUSTOM_TARGETING_VALUE_ID IN (...wrapId values)"
      dimensions={adxDimensions}
      metrics={adxMetrics}
      extra={
        <Paragraph>
          Richest dimension set — includes device category, browser, and OS breakdowns alongside
          ad-unit, country, and wrapId. Uses <IC>AD_EXCHANGE_*</IC> columns for impressions and revenue.
        </Paragraph>
      }
    />

    <ServiceBlock
      title="APS Replication"
      s3Prefix="aps-replication"
      fileName="aps-data.parquet"
      networkScope={<>Single network only — hard-coded to the platform network (<IC>22106938864</IC>).</>}
      filterClause="CUSTOM_TARGETING_VALUE_ID IN (...) AND ORDER_NAME IN ('APS_UAM_ORDER_ALL_SIZES_V2')"
      dimensions={apsDimensions}
      metrics={apsMetrics}
      extra={
        <Paragraph>
          Filters specifically to the <IC>APS_UAM_ORDER_ALL_SIZES_V2</IC> order so that only
          Amazon Publisher Services line items are captured. Uses <IC>TOTAL_LINE_ITEM_LEVEL_*</IC> columns.
        </Paragraph>
      }
    />

    <ServiceBlock
      title="Open Bidding Replication"
      s3Prefix="open-bidding-replication"
      fileName="open-bidding-data.parquet"
      networkScope="All GAM networks (iterates over every stored GamCredential)."
      filterClause="CUSTOM_TARGETING_VALUE_ID IN (...) AND DEMAND_CHANNEL_NAME IN ('Open Bidding')"
      dimensions={obDimensions}
      metrics={obMetrics}
      extra={
        <Paragraph>
          Filters by the <IC>Open Bidding</IC> demand channel. Includes viewability metrics
          (measuredImpressions, viewedImpressions) via <IC>TOTAL_ACTIVE_VIEW_*</IC> columns.
        </Paragraph>
      }
    />

    <ServiceBlock
      title="Total Impressions Replication"
      s3Prefix="impressions-replication"
      fileName="impressions-data.parquet"
      networkScope="All GAM networks (iterates over every stored GamCredential)."
      filterClause="CUSTOM_TARGETING_VALUE_ID IN (...wrapId values)"
      dimensions={tiDimensions}
      metrics={tiMetrics}
      extra={
        <Paragraph>
          The simplest replication — captures only total impressions per date and wrapId across all
          line items. No ad-unit or country breakdown. Used to provide a high-level fill-rate
          denominator in analytics.
        </Paragraph>
      }
    />

    <Title level={5} style={{ marginTop: 24 }}>
      Session Replication
    </Title>
    <Paragraph>
      <strong>S3 path:</strong> <IC>{'s3://logs-bucket/session-replication/<date>/session-data.parquet'}</IC>
    </Paragraph>
    <Paragraph>
      <strong>Data source:</strong> Athena (not GAM) — queries the session metric through{' '}
      <IC>SessionReportingService</IC> for all wrappers, then converts the rows to date-partitioned
      Parquet via <IC>ReplicationHelper</IC>. Unlike the GAM services there is no OAuth, network
      iteration, or wrapId/ad-unit post-processing.
    </Paragraph>
    <Paragraph>
      Replicates a <IC>today - 3</IC> → <IC>today</IC> rolling window, one day per run.
    </Paragraph>
    <Paragraph style={{ marginTop: 8 }}><strong>Dimensions</strong></Paragraph>
    <Table size="small" bordered pagination={false} columns={sessionColumns} dataSource={sessionDimensions} />
    <Paragraph style={{ marginTop: 12 }}><strong>Metrics</strong></Paragraph>
    <Table size="small" bordered pagination={false} columns={sessionColumns} dataSource={sessionMetrics} />
  </SectionCard>
);

export default ServicesSection;

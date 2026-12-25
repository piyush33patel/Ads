import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/application/queries/OverviewSection';
import TableSchemasSection from '../documentation/application/queries/TableSchemasSection';
import QueryFlowSection from '../documentation/application/queries/QueryFlowSection';
import ReportQueriesSection from '../documentation/application/queries/ReportQueriesSection';
import PageViewsSessionsSection from '../documentation/application/queries/PageViewsSessionsSection';
import PrebidInsightsSection from '../documentation/application/queries/PrebidInsightsSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'table-schemas', href: '#table-schemas', title: 'Table Schemas' },
  { key: 'query-flow', href: '#query-flow', title: 'Query Execution Flow' },
  { key: 'report-queries', href: '#report-queries', title: 'Report-Specific Queries' },
  { key: 'pageviews-sessions', href: '#pageviews-sessions', title: 'Page Views & Sessions' },
  { key: 'prebid-insights', href: '#prebid-insights', title: 'Prebid Insights' },
];

const ApplicationQueriesDocs = () => (
  <DocumentationPageLayout
    title="Queries"
    subtitle="How reporting queries are constructed, executed via AWS Athena, and how each report type — Prebid, AdX, Open Bidding, and APS — maps to its underlying tables."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <TableSchemasSection />
    <QueryFlowSection />
    <ReportQueriesSection />
    <PageViewsSessionsSection />
    <PrebidInsightsSection />
  </DocumentationPageLayout>
);

export default ApplicationQueriesDocs;

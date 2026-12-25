import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/application/analytics/OverviewSection';
import EndpointSection from '../documentation/application/analytics/EndpointSection';
import PipelineSection from '../documentation/application/analytics/PipelineSection';
import HandlersSection from '../documentation/application/analytics/HandlersSection';
import AdminApiSection from '../documentation/application/analytics/AdminApiSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'endpoint', href: '#endpoint', title: 'API Endpoint' },
  { key: 'admin-api', href: '#admin-api', title: 'API Usage' },
  { key: 'pipeline', href: '#pipeline', title: 'Pipeline Architecture' },
  { key: 'handlers', href: '#handlers', title: 'Handler Breakdown' },
];

const AnalyticsControllerDocs = () => (
  <DocumentationPageLayout
    title="Analytics Controller"
    subtitle="The reporting pipeline that processes requests through handlers to build analytics data."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <EndpointSection />
    <AdminApiSection />
    <PipelineSection />
    <HandlersSection />
  </DocumentationPageLayout>
);

export default AnalyticsControllerDocs;

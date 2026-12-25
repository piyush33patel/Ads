import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/application/architecture/OverviewSection';
import RequestFlowSection from '../documentation/application/architecture/RequestFlowSection';
import DomainSection from '../documentation/application/architecture/DomainSection';
import IntegrationsSection from '../documentation/application/architecture/IntegrationsSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'request-flow', href: '#request-flow', title: 'Request Flow' },
  { key: 'backend-domains', href: '#backend-domains', title: 'Main Backend Domains' },
  { key: 'external-systems', href: '#external-systems', title: 'External Systems' },
];

const ApplicationArchitectureDocs = () => (
  <DocumentationPageLayout
    title="Application Architecture"
    subtitle="How the backend is structured, how requests move through it, and which services and integrations support the dashboard."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <RequestFlowSection />
    <DomainSection />
    <IntegrationsSection />
  </DocumentationPageLayout>
);

export default ApplicationArchitectureDocs;

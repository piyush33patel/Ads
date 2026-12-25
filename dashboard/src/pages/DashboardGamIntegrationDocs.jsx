import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/gam-integration/OverviewSection';
import NetworkTableSection from '../documentation/dashboard/gam-integration/NetworkTableSection';
import OAuthFlowSection from '../documentation/dashboard/gam-integration/OAuthFlowSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'network-table', href: '#network-table', title: 'Network Table' },
  { key: 'oauth-flow', href: '#oauth-flow', title: 'OAuth Flow' },
];

const DashboardGamIntegrationDocs = () => (
  <DocumentationPageLayout
    title="GAM Integration"
    subtitle="OAuth management for connecting and disconnecting Google Ad Manager networks."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <NetworkTableSection />
    <OAuthFlowSection />
  </DocumentationPageLayout>
);

export default DashboardGamIntegrationDocs;

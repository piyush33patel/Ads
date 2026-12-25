import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/home/OverviewSection';
import DomainSelectorSection from '../documentation/dashboard/home/DomainSelectorSection';
import ChartsSection from '../documentation/dashboard/home/ChartsSection';
import DataCachingSection from '../documentation/dashboard/home/DataCachingSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'domain-selector', href: '#domain-selector', title: 'Domain Selector' },
  { key: 'charts-and-metrics', href: '#charts-and-metrics', title: 'Charts and Metrics' },
  { key: 'data-fetching-and-caching', href: '#data-fetching-and-caching', title: 'Data Fetching and Caching' },
];

const DashboardHomeDocs = () => (
  <DocumentationPageLayout
    title="Home"
    subtitle="Overview dashboard, domain selector, summary charts for publisher performance."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <DomainSelectorSection />
    <ChartsSection />
    <DataCachingSection />
  </DocumentationPageLayout>
);

export default DashboardHomeDocs;

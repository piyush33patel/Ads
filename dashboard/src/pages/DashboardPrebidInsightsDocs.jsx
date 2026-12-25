import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/prebid-insights/OverviewSection';
import ChartsSection from '../documentation/dashboard/prebid-insights/ChartsSection';
import FiltersSection from '../documentation/dashboard/prebid-insights/FiltersSection';
import DataFetchingSection from '../documentation/dashboard/prebid-insights/DataFetchingSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'charts-and-sections', href: '#charts-and-sections', title: 'Charts and Sections' },
  { key: 'filters', href: '#filters', title: 'Filters' },
  { key: 'data-fetching', href: '#data-fetching', title: 'Data Fetching' },
];

const DashboardPrebidInsightsDocs = () => (
  <DocumentationPageLayout
    title="Prebid Insights"
    subtitle="Prebid pipeline telemetry — request volumes, bidder performance, latency, and User ID module usage."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <ChartsSection />
    <FiltersSection />
    <DataFetchingSection />
  </DocumentationPageLayout>
);

export default DashboardPrebidInsightsDocs;

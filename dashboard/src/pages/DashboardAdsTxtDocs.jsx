import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/ads-txt/OverviewSection';
import GlobalAdsTxtSection from '../documentation/dashboard/ads-txt/GlobalAdsTxtSection';
import SiteListSection from '../documentation/dashboard/ads-txt/SiteListSection';
import ManagedAdsTxtSection from '../documentation/dashboard/ads-txt/ManagedAdsTxtSection';
import CheckAndCompareSection from '../documentation/dashboard/ads-txt/CheckAndCompareSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'global-ads-txt', href: '#global-ads-txt', title: 'Global Ads.txt' },
  { key: 'site-list', href: '#site-list', title: 'Site List' },
  { key: 'managed-ads-txt', href: '#managed-ads-txt', title: 'Managed Ads.txt' },
  { key: 'check-and-compare', href: '#check-and-compare', title: 'Check and Compare' },
];

const DashboardAdsTxtDocs = () => (
  <DocumentationPageLayout
    title="Ads.txt"
    subtitle="Managing global and per-domain ads.txt files and url for hosted ads.txt files."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <GlobalAdsTxtSection />
    <SiteListSection />
    <ManagedAdsTxtSection />
    <CheckAndCompareSection />
  </DocumentationPageLayout>
);

export default DashboardAdsTxtDocs;

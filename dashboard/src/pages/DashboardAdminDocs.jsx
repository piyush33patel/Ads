import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/admin/OverviewSection';
import UserManagementSection from '../documentation/dashboard/admin/UserManagementSection';
import RevenueShareSection from '../documentation/dashboard/admin/RevenueShareSection';
import WrapperDomainsSection from '../documentation/dashboard/admin/WrapperDomainsSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'user-management', href: '#user-management', title: 'User Management' },
  { key: 'revenue-share', href: '#revenue-share', title: 'Revenue Share' },
  { key: 'wrapper-and-domains', href: '#wrapper-and-domains', title: 'Wrapper & Domains' },
];

const DashboardAdminDocs = () => (
  <DocumentationPageLayout
    title="Admin"
    subtitle="User lifecycle, domain mappings, revenue share configuration, and wrapper management."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <UserManagementSection />
    <RevenueShareSection />
    <WrapperDomainsSection />
  </DocumentationPageLayout>
);

export default DashboardAdminDocs;

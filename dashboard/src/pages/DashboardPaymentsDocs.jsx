import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/payments/OverviewSection';
import AccessSection from '../documentation/dashboard/payments/AccessSection';
import PaymentsTableSection from '../documentation/dashboard/payments/PaymentsTableSection';
import SaasFeesSection from '../documentation/dashboard/payments/SaasFeesSection';
import DataFetchingSection from '../documentation/dashboard/payments/DataFetchingSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'access-and-identity', href: '#access-and-identity', title: 'Access and Identity' },
  { key: 'payments-table', href: '#payments-table', title: 'Payments Table' },
  { key: 'saas-fees', href: '#saas-fees', title: 'SaaS Fees and Revenue' },
  { key: 'data-fetching', href: '#data-fetching', title: 'Data Fetching' },
];

const DashboardPaymentsDocs = () => (
  <DocumentationPageLayout
    title="Payments"
    subtitle="Monthly publisher payout schedule, SaaS fee calculations."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <AccessSection />
    <PaymentsTableSection />
    <SaasFeesSection />
    <DataFetchingSection />
  </DocumentationPageLayout>
);

export default DashboardPaymentsDocs;

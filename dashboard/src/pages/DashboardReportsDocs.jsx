import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/dashboard/reports/OverviewSection';
import BuildReportSection from '../documentation/dashboard/reports/BuildReportSection';
import FiltersSection from '../documentation/dashboard/reports/FiltersSection';
import OrderingSection from '../documentation/dashboard/reports/OrderingSection';
import ResultsSection from '../documentation/dashboard/reports/ResultsSection';
import ExportSection from '../documentation/dashboard/reports/ExportSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'build-a-report', href: '#build-a-report', title: 'Build a Report' },
  { key: 'filters', href: '#filters', title: 'Filters' },
  { key: 'sorting-and-column-order', href: '#sorting-and-column-order', title: 'Sorting and Column Order' },
  { key: 'results-table', href: '#results-table', title: 'Results Table' },
  { key: 'export-behavior', href: '#export-behavior', title: 'Export Behavior' },
];

const DashboardReportsDocs = () => (
  <DocumentationPageLayout
    title="Reports"
    subtitle="Report building, filtering, column ordering, results display, and CSV exports."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <BuildReportSection />
    <FiltersSection />
    <OrderingSection />
    <ResultsSection />
    <ExportSection />
  </DocumentationPageLayout>
);

export default DashboardReportsDocs;

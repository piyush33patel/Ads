import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/application/replication/OverviewSection';
import ServicesSection from '../documentation/application/replication/ServicesSection';
import CronScheduleSection from '../documentation/application/replication/CronScheduleSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'services', href: '#services', title: 'Replication Services' },
  { key: 'cron-schedule', href: '#cron-schedule', title: 'Cron Schedule' },
];

const ApplicationReplicationDocs = () => (
  <DocumentationPageLayout
    title="Replication"
    subtitle="How GAM reporting data is replicated to S3 on a cron schedule, powering the analytics pipeline with locally stored data."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <ServicesSection />
    <CronScheduleSection />
  </DocumentationPageLayout>
);

export default ApplicationReplicationDocs;

import DocumentationPageLayout from '../documentation/shared/DocumentationPageLayout';
import OverviewSection from '../documentation/application/log-ingestion/OverviewSection';
import EndpointsSection from '../documentation/application/log-ingestion/EndpointsSection';
import DataFlowSection from '../documentation/application/log-ingestion/DataFlowSection';
import DataEnrichmentSection from '../documentation/application/log-ingestion/DataEnrichmentSection';
import AWSConceptsSection from '../documentation/application/log-ingestion/AWSConceptsSection';

const anchorItems = [
  { key: 'overview', href: '#overview', title: 'Overview' },
  { key: 'endpoints', href: '#endpoints', title: 'API Endpoints' },
  { key: 'data-flow', href: '#data-flow', title: 'Data Flow' },
  { key: 'data-enrichment', href: '#data-enrichment', title: 'Data Enrichment' },
  { key: 'aws-concepts', href: '#aws-concepts', title: 'AWS Concepts' },
];

const LogIngestionDocs = () => (
  <DocumentationPageLayout
    title="Log Ingestion Controller"
    subtitle="How browser ad events are received, enriched, and delivered to AWS Firehose."
    anchorItems={anchorItems}

  >
    <OverviewSection />
    <EndpointsSection />
    <DataFlowSection />
    <DataEnrichmentSection />
    <AWSConceptsSection />
  </DocumentationPageLayout>
);

export default LogIngestionDocs;

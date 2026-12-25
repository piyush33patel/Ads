import { Typography } from 'antd';
import { ApartmentOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, CodeBlock, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const PipelineSection = () => (
  <SectionCard
    icon={<ApartmentOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Pipeline Architecture"
    id="pipeline"
  >
    <Paragraph>
      The analytics service uses a <strong>pipeline pattern</strong> — a sequential chain of
      handlers that each receive and mutate
      a shared <IC>DataProcessingContext</IC>. The pipeline is built
      in <IC>AnalyticsService.getResults()</IC> and executed by calling each handler's <IC>handle()</IC>
      method in order.
    </Paragraph>

    
    <Title level={5} style={{ marginTop: 16 }}>Pipeline order</Title>
    <CodeBlock language="text">{`1. AccessValidatorHandler       — authorize user, resolve permitted domains
2. BootstrapValuesHandler       — detect special metrics, swap labels, set flags
3. FetchReportsHandler          — execute Athena queries for requested report types
4. AppendPageMetricsHandler     — fetch & merge page-view data (if flagged)
5. AppendSessionMetricsHandler  — fetch & merge session data (if flagged)
6. AdRequestMetricsHandler      — fetch & merge ad-request data (if flagged)
7. CountryNamingHandler         — map ISO codes to names, consolidate "Others"
8. FormatResultsHandler         — compute derived metrics (CPM, RPM, RPS, etc.)`}</CodeBlock>
  </SectionCard>
);

export default PipelineSection;

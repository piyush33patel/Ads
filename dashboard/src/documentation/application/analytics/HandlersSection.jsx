import { Typography, Divider } from 'antd';
import { ToolOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const HandlersSection = () => (
  <SectionCard
    icon={<ToolOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Handler Breakdown"
    id="handlers"
  >
    <Title level={5}>1. AccessValidatorHandler</Title>
    <Paragraph>
      Enforces authorization. If the caller is not an admin, their token email must
      match <IC>pathEmail</IC> — otherwise a 401 is thrown. Non-admin users are also blocked from
      requesting admin only metrics.
    </Paragraph>
    <Paragraph>
      After validation, it resolves the permitted domains: if <IC>pathEmail</IC> is <IC>"admin"</IC>,
      all wrappers are loaded via <IC>WrapperService.getAllWrappers()</IC>, otherwise only the
      wrappers mapped to that email via <IC>EmailDomainService.getWrapperByEmail()</IC>.
    </Paragraph>

    <Divider />

    <Title level={5}>2. BootstrapValuesHandler</Title>
    <Paragraph>
      Inspects the requested metrics and prepares the pipeline for downstream handlers
    </Paragraph>
    <ul>
      <li>
        Removing the frontend metric labels for proper processing by the Athena query
      </li>
      <li>
        Replacing the value of the metric with the internal metric label the report query actually needs
        (e.g. <IC>pageRpm</IC> is removed and <IC>revenue_forPageRpm</IC> is added).
      </li>
    </ul>
    <Paragraph>
      Metrics handled this way
      include: <IC>pageViews</IC>, <IC>pageRpm</IC>, <IC>netPageRpm</IC>, <IC>pageDensity</IC>, <IC>sessions</IC>, <IC>rps</IC>, <IC>netRps</IC>, <IC>extrapolatedAdRequests</IC>, <IC>fillRate</IC>,
      and <IC>refreshRate</IC>.
    </Paragraph>

    <Divider />

    <Title level={5}>3. FetchReportsHandler</Title>
    <Paragraph>
      The core data-fetching step. Delegates to <IC>ReportComposite</IC>, which inspects
      the <IC>reports</IC> field and conditionally calls <IC>fetchReport()</IC> on each
      matching <IC>IReportingService</IC> (Prebid, AdX, APS, Open Bidding, Prebid Insights,
      Total Impressions).
    </Paragraph>
    <Paragraph>
      Each service runs its own Athena query and returns a <IC>List&lt;AnalyticsRowDto&gt;</IC>.
      Results from multiple report types are <strong>fused together </strong>
      via <IC> AnalyticsUtil.fuseReports()</IC> — rows with matching dimension values are merged by
      summing their metrics, so the frontend receives a single unified dataset.
    </Paragraph>

    <Divider />

    <Title level={5}>4. AppendPageMetricsHandler</Title>
    <Paragraph>
      Runs only if Bootstrap flagged any page-view-related metric. Builds a
      separate <IC>QueryParams</IC> targeting the <IC>PageViewReportingService</IC> with the same
      dimensions and date range, requesting the appropriate page-view metrics
      (<IC>pageViews</IC>, <IC>pageViewPageRpm</IC>, <IC>pageViewNetPageRpm</IC>, <IC>pageViewPageDensity</IC>).
    </Paragraph>
    <Paragraph>
      The page-view results are matched against the existing rows by dimension values
      setting the page-view fields on the corresponding revenue rows.
    </Paragraph>

    <Divider />

    <Title level={5}>5. AppendSessionMetricsHandler</Title>
    <Paragraph>
      Same pattern as AppendPageMetricsHandler but for session metrics. If Bootstrap flagged
      sessions, RPS, or net RPS, this handler queries the <IC>SessionReportingService</IC> and
      merges session counts and session-level revenue fields onto the existing rows.
    </Paragraph>

    <Divider />

    <Title level={5}>6. AdRequestMetricsHandler</Title>
    <Paragraph>
      Fetches ad-request data from <IC>PrebidInsightsReportingService</IC> when the user
      requested <IC>extrapolatedAdRequests</IC>, <IC>fillRate</IC>,
      or <IC>refreshRate</IC> outside of a Prebid Insights report. This enables those metrics to
      appear on standard Prebid/AdX reports. The results are merged onto the existing rows the same
      way.
    </Paragraph>

    <Divider />

    <Title level={5}>7. CountryNamingHandler</Title>
    <Paragraph>
      Runs only if <IC>country</IC> is in the requested dimensions. Converts ISO country codes to
      human-readable. Countries outside the known list are
      grouped into an "Others" bucket — all such rows are summed into a single aggregate row.
    </Paragraph>

    <Divider />

    <Title level={5}>8. FormatResultsHandler</Title>
    <Paragraph>
      The final handler. Iterates over every row and computes <strong>derived metrics</strong> from
      the raw components that were collected by earlier handlers:
    </Paragraph>
    <ul>
      <li><IC>CPM</IC> = (revenue x 1000) / impressions</li>
      <li><IC>Net CPM</IC> = (net revenue x 1000) / impressions</li>
      <li><IC>Page RPM</IC> = (revenue x 1000) / page views</li>
      <li><IC>Net Page RPM</IC> = (net revenue x 1000) / page views</li>
      <li><IC>RPS</IC> = (revenue x 1000) / sessions</li>
      <li><IC>Net RPS</IC> = (net revenue x 1000) / sessions</li>
      <li><IC>Page Density</IC> = impressions / page views</li>
      <li><IC>Viewability</IC> = (viewed impressions x 100) / measured impressions</li>
      <li><IC>Fill Rate</IC> = (impressions x 100) / extrapolated ad requests</li>
      <li><IC>Refresh Rate</IC> = (extrapolated ad requests x 100) / zeroth ad requests</li>
    </ul>
    <Paragraph>
      After computing each derived metric, the intermediate "raw" fields (e.g. <IC>revenue_forCpm</IC>, <IC>impressions_forCpm</IC>)
      are nulled out so they don't appear in the JSON response.
    </Paragraph>
  </SectionCard>
);

export default HandlersSection;

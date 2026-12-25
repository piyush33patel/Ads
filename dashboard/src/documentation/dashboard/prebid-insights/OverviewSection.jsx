import { Alert, Typography } from 'antd';
import { ThunderboltOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<ThunderboltOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The Prebid Insights page lives at <IC>/prebid-insights</IC> and is exclusively available
      to <strong>admin</strong> users. It is hidden when the dashboard is in publisher mode.
    </Paragraph>
    <Paragraph>
      This page provides telemetry for the header-bidding (Prebid pipeline) — ad and bid
      request/response volumes, bidder-level performance, latency (time to respond), and User ID module
      usage. It focuses on operational health and bidding
      efficiency.
    </Paragraph>
    <Alert
      style={{ marginTop: 16 }}
      showIcon
      type="warning"
      message="Prebid Insights runs on a subset of the publisher's traffic"
      description="As of March 2026, Prebid Insights runs on only 10% of the publisher's traffic. It does not represent the entire publisher's traffic."
    />

    <Title level={5}>Global controls</Title>
    <Paragraph>
      A sticky header at the top of the page provides:
    </Paragraph>
    <ul>
      <li>
        <strong>Date range picker</strong> — Presets include Today, Yesterday, Last 7/14/30 days, MTD, Last
        Month, and YTD, plus a custom range. The default is <IC>Last 7 days</IC>. Changing the range refetches
        all charts.
      </li>
      <li>
        <strong>Table mode toggle</strong> — Switches every chart section between its chart view and a sortable
        table view. The preference is persisted in the browser's local storage.
      </li>
      <li>
        <strong>Filters</strong> — Opens a modal with four independent filter groups, one per chart section.
        Filters support operators like "is any of", "is none of", "contains", and "does not contain". An
        "Apply to all" option clones a filter into every chart group that supports that dimension.
      </li>
      <li>
        <strong>Settings (gear icon)</strong> — Opens color-range settings that control the conditional
        coloring used in table mode. These too are stored in the browser's local storage.
      </li>
    </ul>
  </SectionCard>
);

export default OverviewSection;

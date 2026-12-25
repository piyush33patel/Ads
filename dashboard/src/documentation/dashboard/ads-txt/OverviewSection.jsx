import { Typography } from 'antd';
import { FileProtectOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<FileProtectOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The Ads.txt page lives at <IC>/ads-txt</IC> and is exclusively available to <strong>admin</strong> users.
      It is hidden when the dashboard is in publisher mode. The page provides a centralized interface for
      managing ads.txt content across all publisher domains.
    </Paragraph>
    <Paragraph>
      There are two distinct types of ads.txt content managed here:
    </Paragraph>
    <ul>
      <li>
        <strong>Global ads.txt</strong> — A single canonical reference file stored in S3. It serves as the
        baseline when comparing what publishers actually host on their sites.
      </li>
      <li>
        <strong>Managed ads.txt</strong> — Per-domain files also stored in S3. After saving, the backend
        invalidates CloudFront so the public URL updates immediately. Publishers can point their DNS or CNAME
        to the hosted URL to serve the managed content.
      </li>
    </ul>
    <Paragraph>
      The page also supports <strong>crawling</strong> a publisher's live ads.txt to inspect what is currently
      hosted on their domain and compare it against the global reference.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

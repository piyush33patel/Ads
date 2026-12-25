import { Typography } from 'antd';
import { UnorderedListOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const SiteListSection = () => (
  <SectionCard
    icon={<UnorderedListOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Site List"
    id="site-list"
  >
    <Paragraph>
      The main body of the page displays a list of sites (wrappers) loaded from the wrappers API. Each
      site card shows the site's display name and lists every URL associated with it.
    </Paragraph>
    <Paragraph>
      Each URL row within a site card offers two action buttons:
    </Paragraph>
    <ul>
      <li>
        <strong>Manage</strong> — Opens the managed ads.txt modal for that specific domain host.
      </li>
      <li>
        <strong>Check Hosted Ads.txt</strong> — Crawls the live ads.txt from the publisher's domain and opens
        a modal to inspect the result.
      </li>
    </ul>
  </SectionCard>
);

export default SiteListSection;

import { Typography } from 'antd';
import { GlobalOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const DomainSelectorSection = () => (
  <SectionCard
    icon={<GlobalOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Domain Selector"
    id="domain-selector"
  >
    <Paragraph>
      A multi-select dropdown at the top of the page lets users choose which domains to include in every chart
      and table. By default all available domains are selected. The dropdown includes convenience
      buttons to <strong>Select all</strong> or <strong>Clear</strong> the selection in one click.
    </Paragraph>
    <Paragraph>
      In <strong>publisher mode</strong>, the domain list is scoped to the domains mapped to the selected
      publisher email. Switching publishers automatically updates the available options and re-selects all of
      them. When publisher mode is closed, the list reverts to the admin's full set of domains.
    </Paragraph>
    <Paragraph>
      All aggregation happens client-side: the API returns data across every domain, and the selected domains
      are used to filter rows before computing totals. This means changing the domain selection is instantaneous
      and does not trigger a new network request.
    </Paragraph>
  </SectionCard>
);

export default DomainSelectorSection;

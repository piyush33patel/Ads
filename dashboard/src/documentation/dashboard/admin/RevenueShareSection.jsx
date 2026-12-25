import { Alert, Table, Typography } from 'antd';
import { DollarOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const bidderColumns = [
  { key: '1', column: 'Bidder', description: 'The bidder code (e.g. appnexus, rubicon).' },
  { key: '2', column: 'Revenue Share (%)', description: 'The percentage of revenue shared with the publisher for this bidder on this domain.' },
  { key: '3', column: 'Owner', description: 'Tag showing "Platform Owned" or "Publisher Owned". Determines whether revenue from this bidder is included in publisher payouts.' },
  { key: '4', column: 'Resolution (%)', description: 'Read-only effective resolution percentage for the bidder. Calculated by the backend and cannot be edited here.' },
];

const RevenueShareSection = () => (
  <SectionCard
    icon={<DollarOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Revenue Share (Manage Publisher)"
    id="revenue-share"
  >
    <Paragraph>
      Clicking <strong>Manage</strong> on a publisher card navigates
      to <IC>/admin/user-management/manage/&#123;email&#125;</IC>, which displays a two-column layout
      for configuring that publisher's commercial settings.
    </Paragraph>

    <Title level={5}>Left column — Domain revenue share</Title>
    <Paragraph>
      Lists all domains mapped to the publisher, each showing the current <strong>Revenue Share %</strong> and
      <strong> SaaS Fee ($)</strong>. Clicking <strong>Edit</strong> enables inline editing of both values:
    </Paragraph>
    <ul>
      <li><strong>Revenue Share</strong> — a number between 0 and 100 (percentage).</li>
      <li><strong>SaaS Fee</strong> — a dollar amount with up to 5 decimal places of precision.</li>
    </ul>
    <Paragraph>
      On save, all domains are submitted together as a batch — not individually. Missing values default to 0.
    </Paragraph>

    <Title level={5}>Right column — Bidder configuration</Title>
    <Paragraph>
      Selecting a domain on the left populates the right column with a table of bidders for that domain.
      Three data sources are merged into a single table:
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Column', dataIndex: 'column', key: 'column', width: 180 },
        { title: 'Description', dataIndex: 'description', key: 'description' },
      ]}
      dataSource={bidderColumns}
    />

    <Paragraph>
      A search box above the table filters bidders by name.
    </Paragraph>

    <Title level={5}>Edit Bidders (modal)</Title>
    <Paragraph>
      Opens a modal listing all bidders with editable revenue share percentages (0–100). Bidders can be
      removed via a confirmation popover, and new bidders can be added from a multi-select dropdown
      populated from the platform's known bidder codes.
    </Paragraph>

    <Title level={5}>Edit Ownership (modal)</Title>
    <Paragraph>
      Opens a modal with a multi-select of bidders currently marked as <strong>publisher-owned</strong>.
      Adding or removing bidders from this selection changes their ownership flag. Bidders not selected are
      treated as <strong>Platform-owned</strong>.
    </Paragraph>

    <Alert
      style={{ marginTop: 16 }}
      showIcon
      type="info"
      message="Ownership impact"
      description="Bidder ownership directly affects the Payments page. Revenue from publisher-owned bidders is excluded from payout calculations, while revenue from Platform-owned bidders is included."
    />
  </SectionCard>
);

export default RevenueShareSection;

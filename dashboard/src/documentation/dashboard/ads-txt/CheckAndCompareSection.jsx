import { Table, Typography } from 'antd';
import { DiffOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const diffRows = [
  { key: '1', color: 'Green (added)', meaning: 'Lines present in the global file but missing from the site\'s hosted file.' },
  { key: '2', color: 'Red (removed)', meaning: 'Lines present on the site but not in the global file.' },
  { key: '3', color: 'Grey (unchanged)', meaning: 'Lines that match between the site and the global file.' },
];

const CheckAndCompareSection = () => (
  <SectionCard
    icon={<DiffOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Check and Compare"
    id="check-and-compare"
  >
    <Paragraph>
      Clicking <strong>Check Hosted Ads.txt</strong> on a URL row triggers a backend crawl of the
      publisher's live <IC>ads.txt</IC> at <IC>https://&#123;host&#125;/ads.txt</IC>. The result is displayed
      in a modal.
    </Paragraph>

    <Title level={5}>Raw view</Title>
    <Paragraph>
      By default, the modal shows the raw crawled content. Note that the backend strips comment lines
      (starting with <IC>#</IC>), trims whitespace, and removes empty lines during the crawl — so the
      displayed content may not be a byte-for-byte copy of the original file.
    </Paragraph>

    <Title level={5}>Compare with Global</Title>
    <Paragraph>
      A <strong>Compare with Global</strong> button switches to a diff view that runs a line-by-line comparison
      between the crawled site content and the global ads.txt. If the global file hasn't been loaded yet,
      clicking compare will fetch it first.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      style={{ marginBottom: 16 }}
      columns={[
        { title: 'Highlight', dataIndex: 'color', key: 'color', width: 180 },
        { title: 'Meaning', dataIndex: 'meaning', key: 'meaning' },
      ]}
      dataSource={diffRows}
    />

    <Title level={5}>Download buttons</Title>
    <Paragraph>
      In compare mode, two download buttons become available:
    </Paragraph>
    <ul>
      <li>
        <strong>Download Added Lines</strong> — Exports lines that exist in the global file but are missing
        from the site (green lines in the diff). Useful for identifying entries the publisher still needs to add.
      </li>
      <li>
        <strong>Download Removed Lines</strong> — Exports lines that exist on the site but not in the global
        file (red lines in the diff). Useful for spotting unauthorized or outdated entries.
      </li>
    </ul>
  </SectionCard>
);

export default CheckAndCompareSection;

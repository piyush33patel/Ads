import { Typography } from 'antd';
import { FileTextOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title } = Typography;

const GlobalAdsTxtSection = () => (
  <SectionCard
    icon={<FileTextOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Global Ads.txt"
    id="global-ads-txt"
  >
    <Paragraph>
      The <strong>"Global ads.txt"</strong> button at the top-right of the page opens a modal displaying the
      canonical reference file. This file is stored in S3 at 
      <IC>files-bucket/configuration-files/ads.txt</IC> and is fetched lazily when the modal is opened.
    </Paragraph>

    <Title level={5}>Viewing and editing</Title>
    <Paragraph>
      The modal shows the current content of the file. Clicking <strong>Edit</strong> switches to a
      text area where the full content can be modified. <strong>Save</strong> sends the updated content
      to <IC>PUT ads-txt/storage</IC>.
    </Paragraph>
    <Paragraph>
      While a save is in progress, the modal cannot be closed to prevent accidental data loss. If the global
      file does not exist yet (the API returns a 404), the UI shows an informational message: "No stored
      ads.txt found yet."
    </Paragraph>
  </SectionCard>
);

export default GlobalAdsTxtSection;

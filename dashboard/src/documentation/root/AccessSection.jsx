import { Alert, Typography } from 'antd';
import { SafetyCertificateOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../theme';
import { SectionCard, IC } from '../shared/components';
import AudienceTag from '../shared/AudienceTag';

const { Paragraph } = Typography;

const AccessSection = () => (
  <SectionCard
    icon={<SafetyCertificateOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Access Model"
    id="access-model"
  >
    <Paragraph>
      Every page in this documentation area is behind the authenticated dashboard. The audience badge on each guide
      tells you whether a page is intended only for internal operators or whether publishers can use it too.
    </Paragraph>
    <Paragraph>
      <AudienceTag audience="admin" /> pages describe internal dashboard and backend behavior.{' '}
      <AudienceTag audience="shared" /> pages can be shared with publishers without exposing internal-only workflows.
    </Paragraph>
    <Alert
      showIcon
      type="info"
      message="Navigation note"
      description={
        <span>
          The main app sidebar is hidden on <IC>/documentation/*</IC> routes, so this landing page acts as the primary
          navigation hub for the documentation area.
        </span>
      }
    />
  </SectionCard>
);

export default AccessSection;

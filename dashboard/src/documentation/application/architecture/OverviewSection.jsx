import { Typography } from 'antd';
import { ApartmentOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph } = Typography;

const OverviewSection = () => (
  <SectionCard
    icon={<ApartmentOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Overview"
    id="overview"
  >
    <Paragraph>
      The application backend is a Spring Boot service that exposes reporting, operations, account management, and
      integration APIs for the dashboard. It acts as the orchestration layer between the frontend, internal
      business logic and storage services for analytics data.
    </Paragraph>
  </SectionCard>
);

export default OverviewSection;

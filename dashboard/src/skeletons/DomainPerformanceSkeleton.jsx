import { Card, Typography } from 'antd';
import CustomSkeleton from '../components/CustomSkeleton';


const { Title } = Typography;

const DomainPerformanceSkeleton = () => {
  return (
    <Card style={{ marginBottom: 24 }}>
      <Title level={3} style={{ marginBottom: 16 }}>
        Domain Performance
      </Title>

      <Card
        size="small"
        title="Revenue Share"
        style={{ textAlign: 'left', marginBottom: 20 }}
      >
        <CustomSkeleton rows={4} />
      </Card>

      <Card
        size="small"
        title="Impressions Share"
        style={{ textAlign: 'left', marginTop: 20 }}
      >
        <CustomSkeleton rows={4} />
      </Card>
    </Card>
  );
};

export default DomainPerformanceSkeleton;

import { Card, Typography } from 'antd';
import CustomSkeleton from '../components/CustomSkeleton';

const { Title } = Typography;

const DailyPerformanceSkeleton = () => {

  return (
    <Card style={{ marginBottom: 24 }}>
      <Title level={3} style={{ marginBottom: 16 }}>
        Analytics Overview
      </Title>
      <CustomSkeleton rows={5} />
    </Card>
  )
};

export default DailyPerformanceSkeleton;
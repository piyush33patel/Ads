import { Card, Skeleton } from 'antd';

const PrebidTimeToRespondSkeleton = () => (
  <Card
    size="small"
    title={<Skeleton.Input style={{ width: 180 }} active size="small" />}
    styles={{ body: { padding: '12px' } }}
  >
    <div style={{ height: 400 }}>
      <Skeleton active />
      <Skeleton active />
    </div>
  </Card>
);

export default PrebidTimeToRespondSkeleton;

import { Card, Skeleton } from 'antd';

const UserIdsPerformanceSkeleton = () => (
  <Card
    size="small"
    title={<Skeleton.Input style={{ width: 220 }} active size="small" />}
    styles={{ body: { padding: '12px' } }}
  >
    <div style={{ height: 400 }}>
      <Skeleton active />
      <Skeleton active />
    </div>
  </Card>
);

export default UserIdsPerformanceSkeleton;

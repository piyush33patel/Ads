import { Card, Skeleton } from 'antd';

const PrebidBidderPieChartSkeleton = () => (
  <Card
    size="small"
    title={<Skeleton.Input style={{ width: 120 }} active size="small" />}
    styles={{ body: { padding: '12px' } }}
  >
    <div style={{ height: 450 }}>
      <Skeleton active />
      <Skeleton active />
    </div>
  </Card>
);

export default PrebidBidderPieChartSkeleton;

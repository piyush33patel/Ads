import { Skeleton } from 'antd';

const CustomSkeleton = ({ rows = 4, style = {}, ...props }) => (
  <div style={{ ...style }}>
    <Skeleton
      active
      title={false}
      paragraph={{ rows: rows, width: '100%' }}
      style={{ height: '100%' }}
      {...props}
    />
  </div>
);

export default CustomSkeleton;
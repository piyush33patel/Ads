import { Skeleton } from 'antd';

const PULSE_STYLE = `@keyframes pulse { 0%,100% { opacity: 1; } 50% { opacity: 0.4; } }`;

export const ChartSkeleton = ({ height = 400 }) => (
  <div style={{ height, padding: '24px 0' }}>
    <div style={{ display: 'flex', alignItems: 'flex-end', gap: 6, height: '100%' }}>
      {Array.from({ length: 18 }).map((_, i) => (
        <div
          key={i}
          style={{
            flex: 1,
            borderRadius: '3px 3px 0 0',
            background: '#f0f0f0',
            height: `${20 + Math.random() * 70}%`,
            animation: 'pulse 1.5s ease-in-out infinite',
          }}
        />
      ))}
    </div>
    <style>{PULSE_STYLE}</style>
  </div>
);

export const TableSkeleton = ({ rows = 6 }) => (
  <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
    {Array.from({ length: rows }).map((_, i) => (
      <Skeleton.Input key={i} active block style={{ height: i === 0 ? 40 : 32, borderRadius: 4 }} />
    ))}
  </div>
);

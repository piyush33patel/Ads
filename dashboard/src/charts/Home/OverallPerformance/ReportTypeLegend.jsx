import { Space, Typography } from 'antd';
import { REPORT_TYPE_ORDER, REPORT_TYPE_COLORS } from './constants';

const { Text } = Typography;

/**
 * Colour-coded legend strip shown above the chart when a stacked (bidder-
 * breakdown) metric is active.
 */
const ReportTypeLegend = () => (
  <div style={{ display: 'flex', gap: 16, marginBottom: 12, flexWrap: 'wrap' }}>
    {REPORT_TYPE_ORDER.map((rt) => (
      <Space key={rt} size={6} align="center">
        <div
          style={{
            width: 10,
            height: 10,
            borderRadius: 2,
            background: REPORT_TYPE_COLORS[rt],
            flexShrink: 0,
          }}
        />
        <Text style={{ fontSize: 12, color: '#555' }}>{rt}</Text>
      </Space>
    ))}
  </div>
);

export default ReportTypeLegend;

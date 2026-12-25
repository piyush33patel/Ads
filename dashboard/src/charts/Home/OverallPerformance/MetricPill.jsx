import { Typography } from 'antd';
import { CaretUpFilled, CaretDownFilled } from '@ant-design/icons';
import { ELECTRIC_AZURE, DEEP_BLUE } from '../../../theme';
import { formatMetricValue } from './utils';

const { Text } = Typography;

const computePercentChange = (current, previous) => {
  if (previous == null || current == null) return null;
  if (previous === 0 && current === 0) return 0;
  if (previous === 0) return 100;
  return ((current - previous) / Math.abs(previous)) * 100;
};

const formatPercent = (pct) => {
  const abs = Math.abs(pct);
  if (abs >= 1000) return `${(abs / 1000).toFixed(1)}k`;
  if (abs >= 100) return Math.round(abs).toString();
  if (abs >= 10) return abs.toFixed(1);
  return abs.toFixed(2);
};

/**
 * A single selectable metric tab pill that displays the metric label and its
 * aggregate total value.
 *
 * @param {{ metric, isActive, totals, comparisonTotals, showGrossMode, canToggleGross, onClick, disabled: boolean }} props
 */
const MetricPill = ({ metric, isActive, totals, comparisonTotals, showGrossMode, canToggleGross, onClick, disabled }) => {
  const useGross     = showGrossMode && canToggleGross && metric.grossKey;
  const displayLabel = useGross ? metric.grossLabel : metric.label;
  const metricKey    = useGross ? metric.grossKey : metric.key;
  const rawValue     = totals[metricKey];
  const displayValue = formatMetricValue(metric.key, rawValue);

  const prevValue = comparisonTotals ? comparisonTotals[metricKey] : null;
  const pctChange = computePercentChange(rawValue, prevValue);
  const hasComparison = pctChange !== null;
  const isPositive = pctChange >= 0;

  return (
    <button
      type="button"
      onClick={onClick}
      disabled={disabled}
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        padding: '8px 16px',
        borderRadius: 20,
        border: isActive ? `1.5px solid ${ELECTRIC_AZURE}` : '1.5px solid #eee',
        background: isActive ? 'rgba(0, 170, 204, 0.06)' : '#fff',
        cursor: disabled ? 'not-allowed' : 'pointer',
        opacity: disabled ? 0.7 : 1,
        transition: 'all 0.2s ease',
        minWidth: 90,
      }}
    >
      <Text style={{ fontSize: 12, color: isActive ? ELECTRIC_AZURE : '#888', fontWeight: 500 }}>
        {displayLabel}
      </Text>
      <Text
        strong
        style={{ fontSize: 18, color: isActive ? ELECTRIC_AZURE : DEEP_BLUE, lineHeight: '26px' }}
      >
        {metric.prefix}{displayValue} {metric.suffix}
      </Text>
      {hasComparison && (
        <span
          style={{
            display: 'inline-flex',
            alignItems: 'center',
            gap: 1,
            fontSize: 11,
            fontWeight: 600,
            color: isPositive ? '#52c41a' : '#f5222d',
            lineHeight: '16px',
            marginTop: 2,
          }}
        >
          {isPositive
            ? <CaretUpFilled style={{ fontSize: 10 }} />
            : <CaretDownFilled style={{ fontSize: 10 }} />}
          {formatPercent(pctChange)}%
        </span>
      )}
    </button>
  );
};

export default MetricPill;

import { useMemo } from 'react';
import { Typography } from 'antd';
import { DEEP_BLUE, ELECTRIC_AZURE } from '../../../theme';
import { formatRevenue, formatNumber, formatCpm, formatShare } from './utils';

const { Text } = Typography;

// ─── Name cell (bar + label) ──────────────────────────────────────────────────

const NameCell = ({ name, pct }) => (
  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
    <div
      style={{
        flex: '0 0 80px',
        height: 8,
        borderRadius: 4,
        background: '#e8e8e8',
        overflow: 'hidden',
        display: 'flex',
      }}
    >
      <div style={{ width: `${pct}%`, background: ELECTRIC_AZURE, borderRadius: 4 }} />
    </div>
    <Text style={{ fontSize: 13, color: DEEP_BLUE }}>{name}</Text>
  </div>
);

// ─── Hook ─────────────────────────────────────────────────────────────────────

/**
 * Builds the Ant Design Table `columns` array for the breakdown table.
 *
 * @param {{ activeDim, dimension, maxRev, effectiveSortBy, sortOrder, showGrossMode, availableMetrics }} params
 */
export function useBreakdownColumns({ activeDim, dimension, maxRev, effectiveSortBy, sortOrder, showGrossMode, availableMetrics }) {
  return useMemo(
    () => [
      {
        title: activeDim?.label ?? dimension,
        dataIndex: 'name',
        key: 'name',
        width: 220,
        render: (name, record) => {
          const pct = maxRev > 0 ? (record.revenue / maxRev) * 100 : 0;
          return <NameCell name={name} pct={pct} />;
        },
      },
      ...availableMetrics.map((m) => ({
        title: <span style={{ fontSize: 12 }}>{showGrossMode ? m.grossLabel : m.netLabel}</span>,
        dataIndex: m.key,
        key: m.key,
        align: 'right',
        width: m.width ?? 110,
        sorter: true,
        sortOrder: effectiveSortBy === m.key ? sortOrder : null,
        render: (val) => {
          if (m.key === 'cpm' || m.key === 'pageRpm' || m.key === 'rps') return formatCpm(val);
          if (m.key === 'revenue')  return formatRevenue(val);
          if (m.key === 'fillRate' || m.key === 'impressionShare' || m.key === 'revenueShare') return formatShare(val);
          if (m.key === 'pageDensity') return typeof val === 'number' ? val.toFixed(2) : '0.00';
          return formatNumber(val);
        },
      })),
    ],
    [activeDim, dimension, maxRev, effectiveSortBy, sortOrder, showGrossMode, availableMetrics],
  );
}

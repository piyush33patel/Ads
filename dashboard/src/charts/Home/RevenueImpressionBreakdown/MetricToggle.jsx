import { ELECTRIC_AZURE } from '../../../theme';

const OPTIONS = [
  { key: 'revenue',         staticLabel: null,                grossLabel: 'Revenue',       netLabel: 'Net Revenue'       },
  { key: 'impressions',     staticLabel: 'Impressions',       grossLabel: null,            netLabel: null                },
  { key: 'cpm',             staticLabel: null,                grossLabel: 'CPM',           netLabel: 'Net CPM'           },
  { key: 'revenueShare',    staticLabel: null,                grossLabel: 'Revenue Share', netLabel: 'Net Revenue Share', adminOnly: true },
  { key: 'impressionShare', staticLabel: 'Impression Share',  grossLabel: null,            netLabel: null,               adminOnly: true },
];

/**
 * Two-button toggle strip for switching between revenue and impressions.
 *
 * @param {{ metric: string, showGrossMode: boolean, onChange: (key: string) => void, disabled: boolean }} props
 */
const MetricToggle = ({ metric, showGrossMode, onChange, disabled = false, showAdminMetrics = true }) => (
  <div style={{ display: 'flex', gap: 8, marginBottom: 20, flexWrap: 'wrap' }}>
    {OPTIONS.filter((o) => !o.adminOnly || showAdminMetrics).map(({ key, staticLabel, grossLabel, netLabel }) => {
      const isActive = metric === key;
      const label    = staticLabel ?? (showGrossMode ? grossLabel : netLabel);
      return (
        <button
          key={key}
          type="button"
          onClick={() => onChange(key)}
          disabled={disabled}
          style={{
            padding: '8px 20px',
            borderRadius: 20,
            border: isActive ? `1.5px solid ${ELECTRIC_AZURE}` : '1.5px solid #eee',
            background: isActive ? 'rgba(0, 170, 204, 0.06)' : '#fff',
            color: isActive ? ELECTRIC_AZURE : '#666',
            fontWeight: isActive ? 600 : 500,
            cursor: disabled ? 'not-allowed' : 'pointer',
            opacity: disabled ? 0.7 : 1,
            fontSize: 14,
            transition: 'all 0.2s ease',
          }}
        >
          {label}
        </button>
      );
    })}
  </div>
);

export default MetricToggle;

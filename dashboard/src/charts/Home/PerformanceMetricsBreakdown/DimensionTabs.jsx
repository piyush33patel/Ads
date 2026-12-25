import { ELECTRIC_AZURE } from '../../../theme';
import { DIMENSION_TABS } from './constants';

/**
 * Horizontal tab strip for switching between breakdown dimensions
 * (Bidder, Ad unit, Sites, Country, Device, Browser, OS).
 *
 * @param {{ activeDimension: string, onChange: (key: string) => void, disabled: boolean }} props
 */
const DimensionTabs = ({ activeDimension, onChange, disabled = false }) => (
  <div style={{ display: 'flex', gap: 4, marginBottom: 16, borderBottom: '1px solid #eee', flexWrap: 'wrap' }}>
    {DIMENSION_TABS.map(({ key, label, Icon }) => {
      const isActive = activeDimension === key;
      return (
        <button
          key={key}
          type="button"
          onClick={() => onChange(key)}
          disabled={disabled}
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: 6,
            padding: '8px 14px',
            border: 'none',
            borderBottom: isActive ? `2px solid ${ELECTRIC_AZURE}` : '2px solid transparent',
            background: 'none',
            color: isActive ? ELECTRIC_AZURE : '#666',
            fontWeight: isActive ? 600 : 500,
            cursor: disabled ? 'not-allowed' : 'pointer',
            opacity: disabled ? 0.7 : 1,
            fontSize: 13,
            marginBottom: -1,
            transition: 'color 0.2s, border-color 0.2s',
          }}
        >
          <Icon />
          {label}
        </button>
      );
    })}
  </div>
);

export default DimensionTabs;

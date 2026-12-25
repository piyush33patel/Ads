import { Select, Typography } from 'antd';
import { DownOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';

const { Text } = Typography;

/**
 * "Sort by" control row: metric selector + ascending/descending toggle.
 *
 * @param {{
 *   effectiveSortBy:    string,
 *   sortOrder:          'ascend' | 'descend',
 *   availableMetrics:   object[],
 *   showGrossMode:      boolean,
 *   disabled:           boolean,
 *   onSortByChange:     (key: string) => void,
 *   onSortOrderToggle:  () => void,
 * }} props
 */
const SortControls = ({ effectiveSortBy, sortOrder, availableMetrics, showGrossMode, disabled = false, onSortByChange, onSortOrderToggle }) => (
  <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 16 }}>
    <Text type="secondary" style={{ fontSize: 13 }}>Sort by:</Text>
    <Select
      value={effectiveSortBy}
      onChange={onSortByChange}
      suffixIcon={<DownOutlined />}
      options={availableMetrics.map((m) => ({
        value: m.key,
        label: showGrossMode ? m.grossLabel : m.netLabel,
      }))}
      style={{ minWidth: 190 }}
      disabled={disabled}
    />
    <button
      type="button"
      onClick={onSortOrderToggle}
      disabled={disabled}
      style={{
        padding: '4px 8px',
        border: '1px solid #d9d9d9',
        borderRadius: 6,
        background: '#fff',
        cursor: disabled ? 'not-allowed' : 'pointer',
        opacity: disabled ? 0.7 : 1,
        fontSize: 12,
        color: ELECTRIC_AZURE,
      }}
    >
      {sortOrder === 'descend' ? '↓ Desc' : '↑ Asc'}
    </button>
  </div>
);

export default SortControls;

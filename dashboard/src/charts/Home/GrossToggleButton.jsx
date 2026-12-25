import { Button } from 'antd';
import { SwapOutlined } from '@ant-design/icons';

/**
 * Gross-mode toggle button shared by all Home charts.
 * Renders nothing when the current user cannot toggle gross (non-admin / publisher mode).
 *
 * @param {{ showGrossMode: boolean, canToggleGross: boolean, onToggle: () => void, disabled: boolean }} props
 */
const GrossToggleButton = ({ showGrossMode, canToggleGross, onToggle, disabled = false }) => {
  if (!canToggleGross) return null;

  return (
    <Button
      type={showGrossMode ? 'primary' : 'default'}
      size="small"
      icon={<SwapOutlined />}
      onClick={onToggle}
      disabled={disabled}
      style={{
        borderRadius: 6,
        fontSize: 12,
        ...(showGrossMode ? {} : { color: '#888', borderColor: '#ddd' }),
      }}
    >
      {showGrossMode ? 'Showing Gross' : 'Show Gross'}
    </Button>
  );
};

export default GrossToggleButton;

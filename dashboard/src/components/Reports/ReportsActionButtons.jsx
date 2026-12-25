import { Space, Button, Dropdown, Tooltip } from 'antd';
import { DownOutlined } from '@ant-design/icons';
import { useAuth } from '../../hooks/useAuth';
import { DEMO_EMAIL_ID } from '../../constants';

const ReportsActionButtons = ({
  onRun,
  onExportCsv,
  onExportSheets,
  isExportingSheets = false,
  isExportingCsv = false,
  canExportSheets = false,
  loading = false,
}) => {
  const { userEmail } = useAuth();
  const isDemo = userEmail === DEMO_EMAIL_ID;

  const menuItems = [
    {
      key: 'csv',
      label: 'to CSV'
    },
    {
      key: 'sheets',
      disabled: isDemo,
      label: isDemo ? (
        <Tooltip title="Export to Google Sheets is not available for the demo account">
          <span>to Google Sheets</span>
        </Tooltip>
      ) : 'to Google Sheets',
    },
  ];

  const handleMenuClick = (info) => {
    if (info.key === 'csv') {
      onExportCsv();
    } else if (info.key === 'sheets') {
      onExportSheets();
    }
  };

  return (
    <Space>
      <Button type="primary" onClick={onRun} loading={loading} disabled={isExportingSheets}>
        RUN
      </Button>
      {canExportSheets ? (
        <Dropdown.Button
          type="primary"
          loading={isExportingSheets || isExportingCsv}
          disabled={loading || isExportingSheets || isExportingCsv}
          onClick={onExportCsv}
          menu={{
            items: menuItems,
            onClick: handleMenuClick,
          }}
          icon={<DownOutlined />}
        >
          EXPORT
        </Dropdown.Button>
      ) : (
        <Button
          type="primary"
          loading={isExportingCsv}
          disabled={loading || isExportingCsv}
          onClick={onExportCsv}
        >
          EXPORT
        </Button>
      )}
    </Space>
  );
};

export default ReportsActionButtons;
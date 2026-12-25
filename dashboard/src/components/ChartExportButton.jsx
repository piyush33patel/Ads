import { Button, Dropdown, Tooltip } from 'antd';
import { DownloadOutlined } from '@ant-design/icons';
import { downloadCsv } from '../utils/downloadCsv';
import { useSheetsExport } from '../hooks/useSheetsExport';
import { useAuth } from '../hooks/useAuth';
import { DEMO_EMAIL_ID } from '../constants';

/**
 * Shared table-mode export button for the Prebid Insights charts.
 * Dropdown with "to CSV" (unchanged downloadCsv) and "to Google Sheets"
 * (backend export of the exact same headers/rows/metadata arrays).
 *
 * `buildExport` is called lazily on click and must return
 * `{ headers, rows, filename, metadata }`.
 */
const ChartExportButton = ({ title, buildExport }) => {
  const { exportOrConnect, isExporting } = useSheetsExport();
  const { userEmail } = useAuth();
  const isDemo = userEmail === DEMO_EMAIL_ID;

  const menuItems = [
    {
      key: 'csv',
      label: 'to CSV',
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
    const { headers, rows, filename, metadata = [] } = buildExport();
    if (info.key === 'csv') {
      downloadCsv(headers, rows, filename, metadata);
    } else if (info.key === 'sheets') {
      exportOrConnect({
        type: 'values',
        origin: '/prebid-insights',
        payload: { title, metadata, headers, rows },
      });
    }
  };

  return (
    <Dropdown
      menu={{ items: menuItems, onClick: handleMenuClick }}
      trigger={['click']}
    >
      <Button
        title="Download"
        size="small"
        icon={<DownloadOutlined />}
        loading={isExporting}
      />
    </Dropdown>
  );
};

export default ChartExportButton;

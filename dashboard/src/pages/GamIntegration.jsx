import { useEffect, useCallback, useRef } from 'react';
import { Table, Tooltip, message } from 'antd';
import { GoogleOutlined } from '@ant-design/icons';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { 
  useGamCallbackMutation,
  useGetCredentialsWithWrappersQuery,
  useLazyGetGamAuthUrlQuery,
  useDisconnectGamMutation
} from '../store/gamApi';

const GamIntegration = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  
  // Use a ref to track if the callback has been processed
  const processedCallback = useRef(false);

  // RTK Query hooks
  const [gamCallback] = useGamCallbackMutation();
  const [getAuthUrl] = useLazyGetGamAuthUrlQuery();
  const [disconnectGam, { isLoading: isDisconnecting }] = useDisconnectGamMutation();
  const { data: credentials = [], isLoading: isLoadingCredentials, isFetching: isFetchingCredentials } = useGetCredentialsWithWrappersQuery();

  const handleCallback = useCallback(async (code) => {
    // Prevent double execution
    if (processedCallback.current) return;
    processedCallback.current = true;

    try {
      // Retrieve the networkCode that was stored before OAuth redirect
      const networkCode = sessionStorage.getItem('gamNetworkCode');
      if (!networkCode) {
        message.error('Network code not found. Please try connecting again.');
        processedCallback.current = false;
        navigate('/gam-integration', { replace: true });
        return;
      }

      await gamCallback({ code, networkCode }).unwrap();
      message.success('Successfully connected to Google Ad Manager!');
      
      // Clean up the stored network code
      sessionStorage.removeItem('gamNetworkCode');
      
      navigate('/gam-integration', { replace: true });
    } catch (error) {
      console.error(error);
      if (error.status === 403) {
        const failedNetworkCode = sessionStorage.getItem('gamNetworkCode') || 'unknown';
        message.error(`You do not have access to network code (${failedNetworkCode}) or Google Ad Manager API has not been enabled`, 8);
      } else {
        message.error('Failed to connect to Google Ad Manager.');
      }
      processedCallback.current = false; // Allow retry if failed
    }
  }, [gamCallback, navigate]);

  useEffect(() => {
    const code = searchParams.get('code');
    if (code) {
      handleCallback(code);
    }
  }, [searchParams, handleCallback]);

  // Backward-compatible status: fall back to isConnected if backend doesn't send status yet
  const getStatus = (record) =>
    record.status || (record.isConnected ? 'CONNECTED' : 'NOT_CONNECTED');

  const STATUS_STYLES = {
    CONNECTED: { background: '#e6f4ea', icon: '#34a853' },
    NEEDS_REAUTH: { background: '#fce8e6', icon: '#ea4335' },
    NOT_CONNECTED: { background: '#f5f5f5', icon: '#bfbfbf' },
  };

  const handleGoogleClick = async (record) => {
    const status = getStatus(record);
    if (status !== 'NOT_CONNECTED') {
      // Disconnect logic — for stale (NEEDS_REAUTH) credentials this removes the
      // stale DB entry; the refreshed list then shows "connect" again
      try {
        await disconnectGam(record.networkCode).unwrap();
        if (status === 'NEEDS_REAUTH') {
          message.success(`Removed stale credentials for network ${record.networkCode}. Click again to reconnect.`);
        } else {
          message.success(`Disconnected network ${record.networkCode}`);
        }
      } catch (error) {
        console.error(error);
        message.error('Error during disconnect.');
      }
    } else {
      // Connect logic
      try {
        const data = await getAuthUrl().unwrap();
        if (data?.url) {
          // Store networkCode in session storage to retrieve after OAuth callback
          sessionStorage.setItem('gamNetworkCode', record.networkCode);
          window.location.href = data.url;
        } else {
          message.error('Failed to initiate connection.');
        }
      } catch (error) {
        console.error(error);
        message.error('Error getting auth URL.');
      }
    }
  };

  // Columns for the main table (parent rows)
  const mainColumns = [
    {
      title: 'Network Code',
      dataIndex: 'networkCode',
      key: 'networkCode',
      width: '60%',
      sorter: (a, b) => (a.networkCode || '').localeCompare(b.networkCode || ''),
    },
    {
      title: 'Wrappers Count',
      key: 'wrappersCount',
      width: '20%',
      align: 'center',
      render: (_, record) => record.wrappers?.length || 0,
    },
    {
      title: 'Connection Status',
      key: 'isConnected',
      width: '20%',
      align: 'center',
      render: (_, record) => {
        const status = getStatus(record);
        const colors = STATUS_STYLES[status] || STATUS_STYLES.NOT_CONNECTED;

        let tooltipTitle = 'Click to connect';
        if (status === 'CONNECTED') {
          tooltipTitle = record.createdAt
            ? `Connected on: ${new Date(record.createdAt).toLocaleDateString()} (Click to disconnect)`
            : 'Connected (Click to disconnect)';
        } else if (status === 'NEEDS_REAUTH') {
          tooltipTitle = 'Authorization expired or revoked — click to disconnect, then reconnect';
        }

        return (
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            <Tooltip title={tooltipTitle}>
              <div
                onClick={() => handleGoogleClick(record)}
                style={{
                  width: 28,
                  height: 28,
                  backgroundColor: colors.background,
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  borderRadius: 4,
                  cursor: 'pointer'
                }}
              >
                <GoogleOutlined style={{ color: colors.icon, fontSize: '16px' }} />
              </div>
            </Tooltip>
          </div>
        );
      },
    },
  ];

  // Expandable row render
  const expandedRowRender = (record) => {
    return (
      <div style={{ paddingLeft: 24 }}>
        {record.wrappers?.map((wrapper) => (
          <div key={wrapper.wrapperId} style={{ padding: '4px 0' }}>
            <span style={{ color: '#888', marginRight: 8 }}>({wrapper.wrapperId})</span>
            <span>{wrapper.displayName}</span>
          </div>
        ))}
      </div>
    );
  };

  const tableData = credentials.map((item, index) => ({
    key: index,
    ...item,
  }));

  const isLoading = isLoadingCredentials || isFetchingCredentials || isDisconnecting;

  return (
    <div style={{ padding: 24 }}>
      <Table
        columns={mainColumns}
        dataSource={tableData}
        loading={isLoading}
        pagination={false}
        bordered
        size="middle"
        expandable={{
          expandedRowRender,
          rowExpandable: (record) => record.wrappers && record.wrappers.length > 0,
        }}
      />
    </div>
  );
};

export default GamIntegration;
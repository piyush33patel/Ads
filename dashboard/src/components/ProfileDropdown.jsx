import { GoogleOutlined, LogoutOutlined, UserOutlined } from '@ant-design/icons';
import { Avatar, Button, Divider, Dropdown, Space, Switch, Typography, message, theme } from 'antd';
import { useState } from 'react';
import { useSelector } from 'react-redux';
import { LOGOUT_URL } from '../constants';
import { useAuth } from '../hooks/useAuth';
import { useGetSheetsStatusQuery, useDisconnectSheetsMutation } from '../store/sheetsApi';
import { ACCENT_WHITE, DEEP_BLUE, ELECTRIC_AZURE, GRADIENT_BLUE } from '../theme';
import LoadingOverlay from './LoadingOverlay';

const { Text } = Typography;

const ProfileDropdown = () => {
  const auth = useAuth();
  const { token } = theme.useToken();
  const isPublisherMode = useSelector((state) => state.auth.isPublisherMode);
  const isAdmin = useSelector((state) => state.auth.isAdmin);
  const [isSwitchingMode, setIsSwitchingMode] = useState(false);
  const [dropdownOpen, setDropdownOpen] = useState(false);

  const { data: sheetsStatus } = useGetSheetsStatusQuery();
  const [disconnectSheets, { isLoading: isDisconnectingSheets }] = useDisconnectSheetsMutation();

  const handleLogout = () => {
    auth.signOut();
    window.location.href = LOGOUT_URL;
  }

  // Deletes only our stored connection (no Google-side revoke — GAM shares the
  // OAuth client). The next Sheets export prompts a fresh Google login, which
  // is also how users switch Google accounts.
  const handleDisconnectSheets = async () => {
    try {
      await disconnectSheets().unwrap();
      message.success('Google account disconnected');
    } catch (err) {
      console.error('Failed to disconnect Google account:', err);
      message.error('Failed to disconnect Google account');
    }
  };

  const handlePublisherModeChange = () => {
    setIsSwitchingMode(true);
  };

  const onSwitchComplete = () => {
    const newMode = !isPublisherMode;
    localStorage.setItem('isPublisherMode', newMode ? 'on' : 'off');
    window.location.href = '/home';
  };

  const sectionLabelStyle = {
    fontSize: 9.5,
    fontWeight: 600,
    letterSpacing: '0.06em',
    textTransform: 'uppercase',
    color: token.colorTextTertiary,
  };

  const dropdownPanel = (
    <div
      style={{
        width: 280,
        background: token.colorBgElevated,
        borderRadius: 12,
        border: `1px solid ${token.colorBorderSecondary}`,
        boxShadow: '0 10px 28px rgba(11, 28, 63, 0.18)',
        overflow: 'hidden',
      }}
    >
      {/* Identity header */}
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 10,
          padding: '12px 14px',
          background: `linear-gradient(135deg, ${DEEP_BLUE} 0%, ${GRADIENT_BLUE} 100%)`,
        }}
      >
        <Avatar
          size={32}
          icon={<UserOutlined />}
          style={{
            backgroundColor: ACCENT_WHITE,
            color: ELECTRIC_AZURE,
            flexShrink: 0,
            border: '2px solid rgba(255, 255, 255, 0.5)',
          }}
        />
        <div style={{ minWidth: 0 }}>
          <div
            style={{
              fontSize: 9.5,
              letterSpacing: '0.06em',
              textTransform: 'uppercase',
              color: 'rgba(255, 255, 255, 0.65)',
              marginBottom: 1,
            }}
          >
            Signed in as
          </div>
          <Text
            style={{
              color: ACCENT_WHITE,
              fontWeight: 600,
              fontSize: 12.5,
              display: 'block',
              lineHeight: 1.3,
              overflowWrap: 'anywhere',
            }}
          >
            {auth.userEmail}
          </Text>
        </div>
      </div>

      {/* Connected Google account */}
      {sheetsStatus?.connected && (
        <div style={{ padding: '10px 14px' }}>
          <div style={sectionLabelStyle}>Google Sheets Export</div>
          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              gap: 8,
              marginTop: 6,
              padding: '7px 9px',
              background: token.colorFillQuaternary,
              border: `1px solid ${token.colorBorderSecondary}`,
              borderRadius: 8,
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 8, minWidth: 0 }}>
              <GoogleOutlined style={{ fontSize: 15, color: token.colorTextSecondary, flexShrink: 0 }} />
              <div style={{ minWidth: 0 }}>
                <div style={{ fontSize: 9.5, color: token.colorTextTertiary, lineHeight: 1.2 }}>Google</div>
                <Text
                  style={{
                    fontSize: 11.5,
                    fontWeight: 500,
                    display: 'block',
                    lineHeight: 1.3,
                    overflowWrap: 'anywhere',
                  }}
                >
                  {sheetsStatus.googleEmail}
                </Text>
              </div>
            </div>
            <Button
              size="small"
              danger
              loading={isDisconnectingSheets}
              onClick={handleDisconnectSheets}
              style={{ fontSize: 11.5, flexShrink: 0 }}
            >
              Disconnect
            </Button>
          </div>
        </div>
      )}

      {/* Publisher mode */}
      {isAdmin && !isPublisherMode && (
        <>
          <Divider style={{ margin: 0 }} />
          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              gap: 10,
              padding: '10px 14px',
            }}
          >
            <div style={{ fontWeight: 600, fontSize: 12.5 }}>Publisher Mode</div>
            <Switch size="small" checked={isPublisherMode} onChange={handlePublisherModeChange} />
          </div>
        </>
      )}

      {/* Sign out */}
      <Divider style={{ margin: 0 }} />
      <div style={{ padding: 6 }}>
        <Button
          block
          type="text"
          icon={<LogoutOutlined />}
          onClick={handleLogout}
          style={{
            height: 32,
            justifyContent: 'flex-start',
            color: token.colorError,
            fontWeight: 600,
            fontSize: 12.5,
          }}
        >
          Sign Out
        </Button>
      </div>
    </div>
  );

  return (
    <>
      {isSwitchingMode && <LoadingOverlay onComplete={onSwitchComplete} />}
      <Dropdown
        dropdownRender={() => dropdownPanel}
        trigger={['click']}
        placement="bottomRight"
        open={dropdownOpen}
        onOpenChange={setDropdownOpen}
      >
        <Button
          type="text"
          style={{
            height: '40px',
            padding: '0 8px',
            border: 'none',
            background: 'transparent',
            borderRadius: '8px',
            color: ACCENT_WHITE,
            display: 'flex',
            alignItems: 'center',
            transition: 'all 0.2s ease',
          }}
          onMouseEnter={(e) => {
            e.currentTarget.style.background = 'rgba(255, 255, 255, 0.1)';
          }}
          onMouseLeave={(e) => {
            e.currentTarget.style.background = 'transparent';
          }}
        >
          <Space>
            <Avatar
              size={32}
              icon={<UserOutlined />}
              style={{
                backgroundColor: 'rgba(255, 255, 255, 0.9)',
                color: ELECTRIC_AZURE,
                border: '2px solid rgba(255, 255, 255, 0.4)',
                boxShadow: '0 2px 6px rgba(0, 0, 0, 0.1)',
              }}
            />
          </Space>
        </Button>
      </Dropdown>
    </>
  );
};

export default ProfileDropdown;
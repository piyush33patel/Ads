import { Layout } from 'antd';
import ProfileDropdown from './ProfileDropdown';
import SignIn from './SignIn';
import { useAuth } from '../hooks/useAuth';
import { DEEP_BLUE } from '../theme';

const { Header: AntHeader } = Layout;

const Header = () => {
  const auth = useAuth();

  return (
    <AntHeader
      style={{
        display: 'flex',
        background: DEEP_BLUE,
        justifyContent: 'space-between',
        alignItems: 'center',
        padding: '0 24px',
        height: 56,
        lineHeight: '56px',
        flexShrink: 0,
      }}
    >
      <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginLeft: 4 }}>
        <span
          style={{
            background: 'repeating-linear-gradient(90deg, #a259ff 0%, #1B7BFF 50%, #a259ff 100%)',
            WebkitBackgroundClip: 'text',
            WebkitTextFillColor: 'transparent',
            backgroundClip: 'text',
            fontWeight: 700,
            fontSize: 20,
            letterSpacing: '0.5px',
          }}
        >
          Dashboard
        </span>
      </div>
      {auth.isAuthenticated ? <ProfileDropdown /> : <SignIn />}
    </AntHeader>
  );
};

export default Header;

import { Button } from 'antd';
import { LoginOutlined } from '@ant-design/icons';
import { useAuth } from '../hooks/useAuth';

const SignIn = () => {
  const auth = useAuth();

  const handleSignIn = () => {
    auth.signIn();
  };

  return (
    <Button
      type="primary"
      icon={<LoginOutlined />}
      onClick={handleSignIn}
      style={{
        borderRadius: '8px',
        fontWeight: 500,
        height: '40px',
        padding: '0 16px',
      }}
    >
      Sign In
    </Button>
  );
};

export default SignIn;

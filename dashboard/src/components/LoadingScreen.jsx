import { theme } from 'antd';

const LoadingScreen = () => {
  const { token } = theme.useToken();
  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        width: '100vw',
        height: '100vh',
        background: token.colorPrimary,
        zIndex: 12129999,
        animation: 'pulse 2s ease-in-out infinite',
      }}
    >
      <style>
        {`
          @keyframes pulse {
            0%, 100% {
              opacity: 1;
            }
            50% {
              opacity: 0.4;
            }
          }
        `}
      </style>
    </div>
  );
};

export default LoadingScreen;

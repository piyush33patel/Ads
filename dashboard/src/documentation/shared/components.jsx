import { Card, Space } from 'antd';
import { DEEP_BLUE } from '../../theme';

export const BASE_URL = "api.example.com";

export const codeBlockStyle = {
  background: '#0d1117',
  color: '#c9d1d9',
  borderRadius: 8,
  padding: '16px 20px',
  fontSize: 13,
  fontFamily: "'JetBrains Mono', 'Fira Code', 'Consolas', monospace",
  overflowX: 'auto',
  lineHeight: 1.6,
  whiteSpace: 'pre',
  display: 'block',
  border: '1px solid #21262d',
};

const inlineCodeStyle = {
  background: '#f0f2f5',
  borderRadius: 4,
  padding: '2px 6px',
  fontSize: 13,
  fontFamily: "'JetBrains Mono', 'Fira Code', 'Consolas', monospace",
  color: DEEP_BLUE,
};

export const CodeBlock = ({ children, language = '' }) => (
  <div style={{ position: 'relative', margin: '12px 0' }}>
    {language && (
      <div style={{
        position: 'absolute', top: 0, right: 0, background: '#161b22',
        color: '#8b949e', padding: '2px 10px', borderRadius: '0 8px 0 6px', fontSize: 11,
        textTransform: 'uppercase', letterSpacing: 0.5,
      }}>
        {language}
      </div>
    )}
    <pre style={codeBlockStyle}>{children}</pre>
  </div>
);

export const IC = ({ children }) => <code style={inlineCodeStyle}>{children}</code>;

export const SectionCard = ({ icon, title, id, children, extra }) => (
  <Card
    id={id}
    style={{ marginBottom: 24, border: '1px solid #e8ecf1' }}
    styles={{ body: { padding: '28px 32px' } }}
    title={
      <Space size={10}>
        {icon}
        <span style={{ fontSize: 18, fontWeight: 600 }}>{title}</span>
      </Space>
    }
    extra={extra}
  >
    {children}
  </Card>
);

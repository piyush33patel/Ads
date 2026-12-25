import { useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import { Typography, Anchor, Card, Row, Col } from 'antd';

const { Title, Text } = Typography;

const getContainer = () => document.getElementById('main-scroll-container') || window;

const DocumentationPageLayout = ({ title, subtitle, anchorItems, children }) => {
  const { hash, pathname } = useLocation();

  useEffect(() => {
    const container = document.getElementById('main-scroll-container');

    if (!hash) {
      if (container) container.scrollTo({ top: 0 });
      else window.scrollTo({ top: 0 });
      return;
    }

    const id = hash.replace('#', '');
    const timer = setTimeout(() => {
      const element = document.getElementById(id);
      if (!element) return;

      if (container) {
        const top = element.getBoundingClientRect().top - container.getBoundingClientRect().top + container.scrollTop;
        container.scrollTo({ top: top - 20, behavior: 'smooth' });
        return;
      }

      element.scrollIntoView({ behavior: 'smooth' });
    }, 100);

    return () => clearTimeout(timer);
  }, [hash, pathname]);

  return (
    <div style={{ padding: '32px 40px 60px', maxWidth: 1200, margin: '0 auto' }}>
      <Row gutter={32}>
        <Col xs={24} lg={18}>
          <div style={{ marginBottom: 32 }}>
            <Title level={2} style={{ marginBottom: 4, marginTop: 8 }}>
              {title}
            </Title>
            {subtitle && (
              <Text type="secondary" style={{ fontSize: 16 }}>
                {subtitle}
              </Text>
            )}
          </div>

          {children}
        </Col>

        <Col xs={0} lg={6}>
          <div style={{ position: 'sticky', top: 24 }}>
            <Card size="small" styles={{ body: { padding: '16px 8px' } }} style={{ border: '1px solid #e8ecf1' }}>
              <Text
                strong
                style={{
                  fontSize: 13,
                  color: '#8c8c8c',
                  textTransform: 'uppercase',
                  letterSpacing: 0.5,
                  display: 'block',
                  padding: '0 16px 8px',
                }}
              >
                On this page
              </Text>
              <Anchor affix={false} items={anchorItems} targetOffset={80} getContainer={getContainer} />
            </Card>
          </div>
        </Col>
      </Row>
    </div>
  );
};

export default DocumentationPageLayout;

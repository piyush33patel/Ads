import { useState, useEffect } from 'react';
import { Typography, message, Tooltip } from 'antd';
import { Link } from 'react-router-dom';
import { CopyOutlined, CheckOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE, DEEP_BLUE } from '../theme';

const useScrollToTop = () => {
  useEffect(() => {
    const container = document.getElementById('main-scroll-container');
    if (container) container.scrollTo({ top: 0 });
    else window.scrollTo({ top: 0 });
  }, []);
};

const { Title, Text } = Typography;

const sections = [
  {
    title: 'Application',
    items: [
      { name: 'Architecture', path: '/documentation/application/architecture', summary: 'Backend structure, request flow, security model, integrations, and controller families.' },
      { name: 'Queries', path: '/documentation/application/queries', summary: 'Athena query patterns, table schemas, and how report queries are built dynamically.' },
      {
        name: 'API',
        summary: 'Endpoint-level documentation for the backend REST controllers.',
        children: [
          { name: 'Log Ingestion', path: '/documentation/application/log-ingestion', summary: 'How browser ad events are received, enriched, and delivered to AWS Firehose.' },
          { name: 'Analytics', path: '/documentation/application/analytics', summary: 'The reporting pipeline that processes requests through handlers to build analytics data.' },
        ],
      },
      { name: 'Replication', path: '/documentation/application/replication', summary: 'How GAM reporting data is replicated to S3 on a cron schedule for Athena queries.' },
    ],
  },
  {
    title: 'Dashboard',
    items: [
      { name: 'Home', path: '/documentation/dashboard/home', summary: 'Overview dashboard, domain selector, summary charts for publisher performance.' },
      { name: 'Reports', path: '/documentation/dashboard/reports', summary: 'Report building, filtering, column ordering, results display, and CSV exports.' },
      { name: 'Ads.txt', path: '/documentation/dashboard/ads-txt', summary: 'Managing global and per-domain ads.txt files and url for hosted ads.txt files.' },
      { name: 'Payments', path: '/documentation/dashboard/payments', summary: 'Monthly publisher payout schedule, SaaS fee calculations.' },
      { name: 'Prebid Insights', path: '/documentation/dashboard/prebid-insights', summary: 'Ad request volumes, bidder performance, latency, and User ID modules.' },
      { name: 'GAM Integration', path: '/documentation/dashboard/gam-integration', summary: 'OAuth management for connecting and disconnecting Google Ad Manager networks.' },
      { name: 'Admin', path: '/documentation/dashboard/admin', summary: 'User lifecycle, domain mappings, revenue share configuration, and wrapper management.' },
    ],
  },
];

const CopyButton = ({ path }) => {
  const [copied, setCopied] = useState(false);

  const handleCopy = async (e) => {
    e.stopPropagation();
    const url = `${window.location.origin}${path}`;
    await navigator.clipboard.writeText(url);
    setCopied(true);
    message.success({ content: 'URL copied', duration: 1.5 });
    setTimeout(() => setCopied(false), 1500);
  };

  return (
    <Tooltip title="Copy URL">
      <span
        onClick={handleCopy}
        style={{
          cursor: 'pointer',
          color: copied ? '#52c41a' : '#bfbfbf',
          fontSize: 14,
          padding: 4,
          borderRadius: 4,
          transition: 'color 0.2s',
          display: 'inline-flex',
          alignItems: 'center',
        }}
        onMouseEnter={(e) => { if (!copied) e.currentTarget.style.color = ELECTRIC_AZURE; }}
        onMouseLeave={(e) => { if (!copied) e.currentTarget.style.color = '#bfbfbf'; }}
      >
        {copied ? <CheckOutlined /> : <CopyOutlined />}
      </span>
    </Tooltip>
  );
};

const DocRow = ({ item, depth = 0 }) => {
  if (item.children) {
    return (
      <>
        <div style={{ paddingLeft: 16 + depth * 20, marginTop: depth > 0 ? 4 : 0 }}>
          <Text strong style={{ fontSize: 14, color: '#595959' }}>{item.name}</Text>
          {item.summary && (
            <Text type="secondary" style={{ fontSize: 13, marginTop: 2, display: 'block' }}>
              {item.summary}
            </Text>
          )}
        </div>
        {item.children.map((child) => (
          <DocRow key={child.path} item={child} depth={depth + 1} />
        ))}
      </>
    );
  }

  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'flex-start',
        gap: 12,
        padding: '10px 16px',
        paddingLeft: 16 + depth * 20,
        borderRadius: 8,
        transition: 'background 0.15s',
        cursor: 'default',
      }}
      onMouseEnter={(e) => { e.currentTarget.style.background = '#f0f5ff'; }}
      onMouseLeave={(e) => { e.currentTarget.style.background = 'transparent'; }}
    >
      <div style={{ flex: 1, minWidth: 0 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
          <Link to={item.path} style={{ fontSize: 15, fontWeight: 500 }}>{item.name}</Link>
        </div>
        {item.summary && (
          <Text type="secondary" style={{ fontSize: 13, marginTop: 2, display: 'block' }}>
            {item.summary}
          </Text>
        )}
      </div>
      <CopyButton path={item.path} />
    </div>
  );
};

const DocumentationHome = () => {
  useScrollToTop();

  return (
  <div style={{ padding: '32px 40px 60px', maxWidth: 820, margin: '0 auto' }}>
    <div style={{ marginBottom: 32 }}>
      <Title level={2} style={{ margin: '0 0 4px' }}>Documentation</Title>
      <Text type="secondary" style={{ fontSize: 15 }}>
        Browse all available guides. Click a title to open, or use the copy button to share a direct link.
      </Text>
    </div>

    {sections.map((section) => (
      <div key={section.title} style={{ marginBottom: 28 }}>
        <div
          style={{
            fontSize: 12,
            fontWeight: 700,
            textTransform: 'uppercase',
            letterSpacing: 1,
            color: DEEP_BLUE,
            padding: '0 16px 8px',
            borderBottom: `2px solid ${ELECTRIC_AZURE}`,
            marginBottom: 8,
          }}
        >
          {section.title}
        </div>
        <div style={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
          {section.items.map((item) => (
            <DocRow key={item.path || item.name} item={item} />
          ))}
        </div>
      </div>
    ))}
  </div>
  );
};

export default DocumentationHome;

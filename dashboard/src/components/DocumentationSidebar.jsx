import { useState, useMemo, useEffect } from 'react';
import { Anchor, Card, Typography } from 'antd';
import { useLocation, useNavigate } from 'react-router-dom';

const { Text } = Typography;

const sidebarItems = [
  {
    key: '/documentation',
    href: '/documentation',
    title: 'Index',
  },
  {
    key: 'application',
    href: '#application',
    title: 'Application',
    children: [
      { key: '/documentation/application/architecture', href: '/documentation/application/architecture', title: 'Architecture' },
      { key: '/documentation/application/queries', href: '/documentation/application/queries', title: 'Queries' },
      {
        key: 'application-api',
        href: '#application-api',
        title: 'API',
        children: [
          { key: '/documentation/application/log-ingestion', href: '/documentation/application/log-ingestion', title: 'Log Ingestion' },
          { key: '/documentation/application/analytics', href: '/documentation/application/analytics', title: 'Analytics' },
        ],
      },
      { key: '/documentation/application/replication', href: '/documentation/application/replication', title: 'Replication' },
    ],
  },
  {
    key: 'dashboard',
    href: '#dashboard',
    title: 'Dashboard',
    children: [
      { key: '/documentation/dashboard/home', href: '/documentation/dashboard/home', title: 'Home' },
      { key: '/documentation/dashboard/reports', href: '/documentation/dashboard/reports', title: 'Reports' },
      { key: '/documentation/dashboard/ads-txt', href: '/documentation/dashboard/ads-txt', title: 'Ads.txt' },
      { key: '/documentation/dashboard/payments', href: '/documentation/dashboard/payments', title: 'Payments' },
      { key: '/documentation/dashboard/prebid-insights', href: '/documentation/dashboard/prebid-insights', title: 'Prebid Insights' },
      { key: '/documentation/dashboard/gam-integration', href: '/documentation/dashboard/gam-integration', title: 'GAM Integration' },
      { key: '/documentation/dashboard/admin', href: '/documentation/dashboard/admin', title: 'Admin' },
    ],
  },
];

const collectParentKeys = (items, pathname, parents = []) => {
  for (const item of items) {
    if (item.key === pathname) return parents;
    if (item.children) {
      const found = collectParentKeys(item.children, pathname, [...parents, item.key]);
      if (found) return found;
    }
  }
  return null;
};

const filterVisible = (items, expanded) =>
  items.map((item) => {
    if (!item.children) return item;
    if (!expanded.has(item.key)) return { ...item, children: undefined };
    return { ...item, children: filterVisible(item.children, expanded) };
  });

const DocumentationSidebar = () => {
  const { pathname } = useLocation();
  const navigate = useNavigate();

  const initialOpen = useMemo(() => {
    const keys = collectParentKeys(sidebarItems, pathname) || [];
    return new Set(keys);
  }, [pathname]);

  const [expanded, setExpanded] = useState(initialOpen);

  useEffect(() => {
    const keys = collectParentKeys(sidebarItems, pathname) || [];
    if (keys.length > 0) {
      setExpanded((prev) => {
        const next = new Set(prev);
        keys.forEach((k) => next.add(k));
        return next;
      });
    }
  }, [pathname]);

  const visibleItems = useMemo(() => filterVisible(sidebarItems, expanded), [expanded]);

  const toggleExpand = (key) =>
    setExpanded((prev) => {
      const next = new Set(prev);
      if (next.has(key)) next.delete(key);
      else next.add(key);
      return next;
    });

  const handleClick = (e, link) => {
    if (link.href.startsWith('#')) {
      e.preventDefault();
      toggleExpand(link.href.replace('#', ''));
      return;
    }
    e.preventDefault();
    navigate(link.href);
  };

  const getCurrentAnchor = () => pathname;

  return (
    <div style={{ position: 'sticky', top: 24, padding: 16 }}>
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
          Documentation
        </Text>
        <Anchor
          affix={false}
          items={visibleItems}
          onClick={handleClick}
          getCurrentAnchor={getCurrentAnchor}
        />
      </Card>
    </div>
  );
};

export default DocumentationSidebar;

import React, { Suspense } from 'react';
import { Layout, Spin } from 'antd';
import { Routes, Route, Navigate, useLocation, matchPath } from 'react-router-dom';
import { useSelector } from 'react-redux';
import Home from '../pages/Home';
import Reports from '../pages/Reports';
import ReportHistory from '../pages/ReportHistory';
import Payments from '../pages/Payments';
import PrebidInsights from '../pages/PrebidInsights';
import AdsTxt from '../pages/AdsTxt';
import SheetsCallback from '../pages/SheetsCallback';
import PrivateRoute from './PrivateRoute';
import Admin from '../pages/Admin';
import GamIntegration from '../pages/GamIntegration';

const DocumentationHome = React.lazy(() => import('../pages/DocumentationHome'));
const ApplicationArchitectureDocs = React.lazy(() => import('../pages/ApplicationArchitectureDocs'));
const DashboardReportsDocs = React.lazy(() => import('../pages/DashboardReportsDocs'));
const LogIngestionDocs = React.lazy(() => import('../pages/LogIngestionDocs'));
const DashboardHomeDocs = React.lazy(() => import('../pages/DashboardHomeDocs'));
const DashboardAdsTxtDocs = React.lazy(() => import('../pages/DashboardAdsTxtDocs'));
const DashboardPaymentsDocs = React.lazy(() => import('../pages/DashboardPaymentsDocs'));
const DashboardPrebidInsightsDocs = React.lazy(() => import('../pages/DashboardPrebidInsightsDocs'));
const DashboardGamIntegrationDocs = React.lazy(() => import('../pages/DashboardGamIntegrationDocs'));
const DashboardAdminDocs = React.lazy(() => import('../pages/DashboardAdminDocs'));
const ApplicationQueriesDocs = React.lazy(() => import('../pages/ApplicationQueriesDocs'));
const AnalyticsControllerDocs = React.lazy(() => import('../pages/AnalyticsControllerDocs'));
const ApplicationReplicationDocs = React.lazy(() => import('../pages/ApplicationReplicationDocs'));

const appRoutes = [
  { path: '/home', element: <PrivateRoute><Home /></PrivateRoute> },
  { path: '/reports', element: <PrivateRoute><Reports /></PrivateRoute> },
  { path: '/reports/history', element: <PrivateRoute><ReportHistory /></PrivateRoute> },
  { path: '/sheets-callback', element: <PrivateRoute><SheetsCallback /></PrivateRoute> },
  { path: '/ads-txt', element: <PrivateRoute><AdsTxt /></PrivateRoute> , adminOnly: true, hideInPublisherMode: true },
  { path: '/payments', element: <PrivateRoute><Payments /></PrivateRoute> },
  { path: '/prebid-insights', element: <PrivateRoute><PrebidInsights /></PrivateRoute> },
  { path: '/gam-integration', element: <PrivateRoute><GamIntegration /></PrivateRoute>, adminOnly: true, hideInPublisherMode: true },
  { path: '/admin/*', element: <PrivateRoute><Admin /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation', element: <PrivateRoute><DocumentationHome /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/application/architecture', element: <PrivateRoute><ApplicationArchitectureDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/application/log-ingestion', element: <PrivateRoute><LogIngestionDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/application/queries', element: <PrivateRoute><ApplicationQueriesDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/application/analytics', element: <PrivateRoute><AnalyticsControllerDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/application/replication', element: <PrivateRoute><ApplicationReplicationDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/home', element: <PrivateRoute><DashboardHomeDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/reports', element: <PrivateRoute><DashboardReportsDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/ads-txt', element: <PrivateRoute><DashboardAdsTxtDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/payments', element: <PrivateRoute><DashboardPaymentsDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/prebid-insights', element: <PrivateRoute><DashboardPrebidInsightsDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/gam-integration', element: <PrivateRoute><DashboardGamIntegrationDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
  { path: '/documentation/dashboard/admin', element: <PrivateRoute><DashboardAdminDocs /></PrivateRoute>, hideInPublisherMode: true, adminOnly: true },
];

const { Content } = Layout;

const MainContent = () => {
  const isPublisherMode = useSelector((state) => state.auth.isPublisherMode);
  const isAdmin = useSelector((state) => state.auth.isAdmin);
  const location = useLocation();

  const isDocumentationRoute = location.pathname === '/documentation' || location.pathname.startsWith('/documentation/');

  if (isDocumentationRoute && isAdmin === null) {
    return (
      <Content id="main-scroll-container" style={{ margin: 0, flex: 1, overflowY: 'auto' }}>
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%' }}>
          <Spin size="large" />
        </div>
      </Content>
    );
  }

  if (isAdmin === null && appRoutes.some((route) => route.adminOnly && matchPath(route.path, location.pathname))) {
    return (
      <Content id="main-scroll-container" style={{ margin: 0, flex: 1, overflowY: 'auto' }}>
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%' }}>
          <Spin size="large" />
        </div>
      </Content>
    );
  }

  let visibleRoutes = appRoutes;
  if (isPublisherMode) {
    visibleRoutes = visibleRoutes.filter(route => !route.hideInPublisherMode);
  }
  if (!isAdmin) {
    visibleRoutes = visibleRoutes.filter(route => !route.adminOnly);
  }

  const isKnownRoute = visibleRoutes.some(route => matchPath(route.path, location.pathname));

  return (
    <Content id="main-scroll-container" style={{ margin: 0, flex: 1, overflowY: 'auto' }}>
      <Suspense fallback={<div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%' }}><Spin size="large" /></div>}>
        <Routes>
          {visibleRoutes.map((route) => (
            <Route key={route.path} path={route.path} element={route.element} />
          ))}
          {/* Redirect root to /home */}
          <Route path="/" element={<Navigate to="/home" replace />} />
          {!isKnownRoute && <Route path="*" element={<Navigate to="/home" replace />} />}
        </Routes>
      </Suspense>
    </Content>
  );
};

export default MainContent;
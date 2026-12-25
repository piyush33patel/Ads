import { Layout } from 'antd';
import { useLocation } from 'react-router-dom';
import { useSelector } from 'react-redux';
import MenuSidebar from './MenuSidebar';
import DocumentationSidebar from './DocumentationSidebar';
import { HIDDEN_SIDEBAR_PREFIXES } from '../constants/hiddenSidebarRoutes';

const { Sider } = Layout;

const Sidebar = () => {
  const { pathname } = useLocation();
  const isAdmin = useSelector((state) => state.auth.isAdmin);

  const isDocumentationRoute = pathname === '/documentation' || pathname.startsWith('/documentation/');
  const shouldHideSidebar = HIDDEN_SIDEBAR_PREFIXES.some((prefix) => pathname.startsWith(prefix));

  if (shouldHideSidebar && !(isAdmin && isDocumentationRoute)) return null;

  if (isAdmin && isDocumentationRoute) {
    return (
      <Sider width={300} style={{ overflowY: 'auto', height: '100%', background: '#f7f9fc', borderRight: '1px solid #e8ecf1' }}>
        <DocumentationSidebar />
      </Sider>
    );
  }

  return (
    <Sider width={220} style={{ overflowY: 'auto', height: '100%' }}>
      <MenuSidebar />
    </Sider>
  );
};

export default Sidebar;

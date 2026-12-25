import { Menu } from 'antd';
import {
  HomeOutlined,
  FileTextOutlined,
  BarChartOutlined,
  CrownOutlined,
  DollarOutlined,
  ApiOutlined,
  GlobalOutlined,
} from '@ant-design/icons';
import { Link, useLocation } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { DEEP_BLUE } from '../theme';

// Menu items configuration: add/remove items here to update the sidebar
const menuItems = [
  { key: '/home', icon: <HomeOutlined />, label: 'Home' },
  { key: '/reports', icon: <FileTextOutlined />, label: 'Reports' },
  { key: '/ads-txt', icon: <GlobalOutlined />, label: 'Ads.txt', adminOnly: true, hideInPublisherMode: true },
  { key: '/payments', icon: <DollarOutlined />, label: 'Payments' },
  { key: '/prebid-insights', icon: <BarChartOutlined />, label: 'Prebid Insights' },
  { key: '/gam-integration', icon: <ApiOutlined />, label: 'GAM Integration', adminOnly: true, hideInPublisherMode: true },
  { key: '/admin', icon: <CrownOutlined />, label: 'Admin', hideInPublisherMode: true, adminOnly: true },
];

const MenuSidebar = () => {
  const location = useLocation();
  const isPublisherMode = useSelector((state) => state.auth.isPublisherMode);
  const isAdmin = useSelector((state) => state.auth.isAdmin);
  let visibleMenuItems = menuItems;
  if (isPublisherMode) {
    visibleMenuItems = visibleMenuItems.filter(item => !item.hideInPublisherMode);
  }
  if (!isAdmin) {
    visibleMenuItems = visibleMenuItems.filter(item => !item.adminOnly);
  }

  const getSelectedKey = () => {
    if (location.pathname.startsWith('/admin')) {
      return '/admin';
    }
    if (location.pathname.startsWith('/reports')) {
      return '/reports';
    }
    return location.pathname;
  };

  return (
    <Menu
      mode="inline"
      selectedKeys={[getSelectedKey()]}
      style={{ backgroundColor: DEEP_BLUE, paddingTop: 0 }}
      items={visibleMenuItems.map(item => ({
        key: item.key,
        icon: item.icon,
        label: (
          <Link to={item.key} style={{ display: 'flex', justifyContent: 'start', alignItems: 'center' }}>
            <span>{item.label}</span>
          </Link>
        ),
      }))}
    />
  );
};

export default MenuSidebar; 
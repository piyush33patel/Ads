import { Tabs } from 'antd';
import { Routes, Route, useNavigate, useLocation, Navigate } from 'react-router-dom';
import ManagePublisher from '../admin/ManagePublisher';
import Users from '../admin/Users';
import WrapperAndDomains from '../admin/WrapperAndDomains';
import BiddersRecord from '../admin/BiddersRecord';

const { TabPane } = Tabs;

const Admin = () => {
  const navigate = useNavigate();
  const location = useLocation();

  const handleTabClick = (key) => {
    navigate(key);
  };

  const getActiveKey = () => {
    if (location.pathname.startsWith('/admin/wrapper-domains')) {
      return '/admin/wrapper-domains';
    }
    if (location.pathname.startsWith('/admin/bidders-record')) {
      return '/admin/bidders-record';
    }
    return '/admin/user-management';
  };

  return (
    <div style={{ padding: '20px' }}>
      <Tabs activeKey={getActiveKey()} onTabClick={handleTabClick}>
        <TabPane tab="User Management" key="/admin/user-management" />
        <TabPane tab="Wrapper & Domains" key="/admin/wrapper-domains" />
        <TabPane tab="Bidders Record" key="/admin/bidders-record" />
      </Tabs>
      <Routes>
        <Route path="user-management" element={<Users />} />
        <Route path="user-management/manage/:email" element={<ManagePublisher />} />
        <Route path="wrapper-domains" element={<WrapperAndDomains />} />
        <Route path="bidders-record" element={<BiddersRecord />} />
        <Route index element={<Navigate to="user-management" replace />} />
      </Routes>
    </div>
  );
};

export default Admin; 
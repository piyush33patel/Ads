import { ConfigProvider, Layout } from 'antd';
import { useEffect, useLayoutEffect } from 'react';
import { BrowserRouter as Router } from 'react-router-dom';
import './styles/App.css';
import Header from './components/Header';
import LoadingScreen from './components/LoadingScreen';
import MainContent from './components/MainContent';
import Sidebar from './components/Sidebar';
import theme from './theme';
import { useAuth } from './hooks/useAuth';
import { useDispatch, useSelector } from 'react-redux';
import { setToken, clearToken, setIdToken, setIsAdmin, setEmailDomainMapping, setReportFilterOptions } from './store/authSlice';
import { setAvailableDomains, setSelectedDomain, setOriginalDomains } from './store/domainSlice';
import { useGetProfileQuery } from './store/adminApi';
import PublisherModeBar from './components/PublisherModeBar';
import { DEMO_DOMAIN, DEMO_EMAIL_ID } from './constants';

function App() {
  const auth = useAuth();
  const dispatch = useDispatch();
  const token = useSelector((state) => state.auth.token);
  const { isPublisherMode, selectedPublisherEmail } = useSelector((state) => state.auth);

  const { data: profileData, isSuccess: isProfileSuccess, isError: isProfileError, isLoading: isProfileLoading } = useGetProfileQuery(undefined, {
    skip: !token,
  });

  useLayoutEffect(() => {
    if (isProfileSuccess && profileData) {
      dispatch(setIsAdmin(profileData.isAdmin || false));
      if (profileData.emailDomainMapping) {
        dispatch(setEmailDomainMapping(profileData.emailDomainMapping));
      }
      if (profileData.reportFilterOptions) {
        dispatch(setReportFilterOptions(profileData.reportFilterOptions));
      }
      if (profileData.domains) {
        if ([auth.userEmail, selectedPublisherEmail].includes(DEMO_EMAIL_ID)) {
          dispatch(setOriginalDomains([DEMO_DOMAIN]));
          dispatch(setAvailableDomains([DEMO_DOMAIN]));
          dispatch(setSelectedDomain([DEMO_DOMAIN]));
        } else if (isPublisherMode && selectedPublisherEmail) {
          // In publisher mode, scope domains to the impersonated publisher rather than
          // the admin's full domain list. originalDomains stays the admin's list so
          // exiting publisher mode can restore it.
          const publisherDomains = profileData.emailDomainMapping?.[selectedPublisherEmail] || [];
          dispatch(setOriginalDomains(profileData.domains));
          dispatch(setAvailableDomains(publisherDomains));
          dispatch(setSelectedDomain(publisherDomains));
        } else {
          dispatch(setOriginalDomains(profileData.domains));
          dispatch(setAvailableDomains(profileData.domains));
          if (profileData.domains.length > 0) {
            dispatch(setSelectedDomain(profileData.domains));
          }
        }
      }
    } else if (token && isProfileError && !isProfileLoading) {
      dispatch(setIsAdmin(false));
    }
  }, [isProfileSuccess, isProfileError, isProfileLoading, profileData, isPublisherMode, token, auth.userEmail, selectedPublisherEmail, dispatch]);

  useEffect(() => {
    if (auth.isAuthenticated && auth.accessToken) {
      dispatch(setToken(auth.accessToken));
      dispatch(setIdToken(auth.idToken));
    } else {
      dispatch(clearToken());
    }
  }, [auth.isAuthenticated, auth.accessToken, auth.idToken, dispatch]);

  useEffect(() => {
    if (!auth.isLoading && !auth.isAuthenticated) {
      const timer = setTimeout(() => {
        auth.signIn();
      }, 2000);

      return () => clearTimeout(timer);
    }
  }, [auth.isLoading, auth.isAuthenticated, auth]);

  return (
    <ConfigProvider theme={theme}>
      <Router>
        {auth.isAuthenticated && token && !isProfileLoading ? (
          <Layout style={{ height: '100vh', width: '100vw', overflow: 'hidden', display: 'flex', flexDirection: 'column' }}>
            {isPublisherMode && <PublisherModeBar emails={profileData?.emailDomainMapping ? Object.keys(profileData.emailDomainMapping) : []} />}
            <Header />
            <Layout style={{ flex: 1, overflow: 'hidden' }}>
              <Sidebar />
              <Layout style={{ flex: 1, overflow: 'hidden' }}>
                <MainContent />
              </Layout>
            </Layout>
          </Layout>
        ) : (
          <LoadingScreen />
        )}
      </Router>
    </ConfigProvider>
  );
}

export default App;
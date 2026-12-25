import { CloseOutlined } from '@ant-design/icons';
import { Select } from 'antd';
import { useDispatch, useSelector } from 'react-redux';
import { setSelectedPublisherEmail } from '../store/authSlice';
import { setAvailableDomains, setSelectedDomain } from '../store/domainSlice';

const PublisherModeBar = ({ emails = [] }) => {
  const dispatch = useDispatch();
  const selectedEmail = useSelector((state) => state.auth.selectedPublisherEmail);
  const emailDomainMapping = useSelector((state) => state.auth.emailDomainMapping);
  const originalDomains = useSelector((state) => state.domain.originalDomains);

  const handleEmailChange = (email) => {
    dispatch(setSelectedPublisherEmail(email));
    const publisherDomains = emailDomainMapping[email] || [];
    dispatch(setAvailableDomains(publisherDomains));
    dispatch(setSelectedDomain(publisherDomains));
  };

  const handleClose = () => {
    localStorage.setItem('isPublisherMode', 'off');
    dispatch(setSelectedPublisherEmail(null));
    dispatch(setAvailableDomains(originalDomains));
    dispatch(setSelectedDomain(originalDomains));
    window.location.href = '/home';
  };

  return (
    <div
      style={{
        backgroundColor: '#E65100',
        color: 'white',
        textAlign: 'center',
        padding: '10px',
        fontWeight: 'bold',
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        position: 'relative',
        gap: '50px',
      }}
    >
      <span>Publisher Mode is active</span>
      <Select
        style={{ width: 350 }}
        placeholder="Select an email to impersonate"
        value={selectedEmail}
        onChange={handleEmailChange}
        options={emails.map(email => ({ label: email, value: email }))}
        showSearch
        optionFilterProp="label"
        filterOption={(input, option) =>
          String(option?.label ?? '')
            .toLowerCase()
            .includes(input.trim().toLowerCase())
        }
      />
      <CloseOutlined
        style={{
          cursor: 'pointer',
          fontSize: '16px',
          position: 'absolute',
          right: '15px',
        }}
        onClick={handleClose}
      />
    </div>
  );
};

export default PublisherModeBar;

import { Button, Typography } from 'antd';
import { ArrowLeftOutlined } from '@ant-design/icons';
import { useParams, useNavigate } from 'react-router-dom';
import RevenueShare from './revenueShare/RevenueShare';

const { Text } = Typography;

const ManagePublisher = () => {
  const { email: selectedEmail } = useParams();
  const navigate = useNavigate();

  const onBack = () => {
    navigate('/admin/user-management');
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <Button
          type="link"
          icon={<ArrowLeftOutlined />}
          onClick={onBack}
          style={{ paddingLeft: 0 }}
        >
          Back to Publishers
        </Button>
        <Text strong style={{ fontSize: '16px' }}>{selectedEmail}</Text>
      </div>
      <RevenueShare selectedEmail={selectedEmail} />
    </div>
  );
};

export default ManagePublisher;

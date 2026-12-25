import { useEffect, useMemo, useState } from 'react';
import { Select, List, Empty, Spin, Alert, Tag, Input, Button, message, Modal } from 'antd';
import { EditOutlined } from '@ant-design/icons';
import { useGetBidderOwnershipByDomainQuery, useReplaceBidderOwnershipsByDomainMutation } from '../../store/revenueShareApi';

const { Option } = Select;

const Owner = ({ domains = [] }) => {
  const [selectedDomain, setSelectedDomain] = useState(domains[0] || null);
  const [searchTerm, setSearchTerm] = useState('');

  const [isModalVisible, setIsModalVisible] = useState(false);
  const [modalSelectedBidders, setModalSelectedBidders] = useState([]);

  useEffect(() => {
    if (!domains.length) {
      if (selectedDomain !== null) {
        setSelectedDomain(null);
      }
      return;
    }

    if (!selectedDomain || !domains.includes(selectedDomain)) {
      setSelectedDomain(domains[0]);
    }
  }, [domains, selectedDomain]);

  const {
    data: ownershipData = [],
    isFetching,
    isError,
    error,
    refetch,
  } = useGetBidderOwnershipByDomainQuery(selectedDomain, {
    skip: !selectedDomain,
  });
  const [replaceOwnerships, { isLoading: isSaving }] = useReplaceBidderOwnershipsByDomainMutation();

  const ownershipList = useMemo(() => {
    return ownershipData
      .map((item) => ({
        bidderCode: item?.bidderCode,
        wrapId: item?.wrapId,
        isPlatformOwner: Boolean(item?.isPlatformOwner),
      }))
      .filter((item) => item.bidderCode)
      .sort((a, b) => a.bidderCode.localeCompare(b.bidderCode));
  }, [ownershipData]);

  const renderContent = () => {
    if (!domains.length) {
      return <Alert message="No domains available." type="info" />;
    }

    if (!selectedDomain) {
      return <Alert message="Select a domain to see ownership details." type="info" />;
    }

    if (isFetching) {
      return <div style={{ display: 'flex', justifyContent: 'center', padding: '2rem 0' }}><Spin size="large" /></div>;
    }

    if (isError) {
      return <Alert message="Failed to load ownership details." description={error?.toString()} type="error" showIcon />;
    }

    if (!ownershipList.length) {
      return <Empty description="No ownership data available for this domain." />;
    }

    const normalizedSearch = (searchTerm || '').toLowerCase();
    const filteredList = ownershipList.filter(({ bidderCode }) =>
      bidderCode.toLowerCase().includes(normalizedSearch)
    );

    if (!filteredList.length) {
      return <Empty description="No ownership data matches this search." />;
    }

    return (
      <List
        bordered
        dataSource={filteredList}
        renderItem={({ bidderCode, isPlatformOwner }, index) => (
          <List.Item style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div style={{ fontWeight: 600 }}>
              {index + 1}. {bidderCode}
            </div>
            <Tag color={isPlatformOwner ? 'green' : 'default'}>
              {isPlatformOwner ? 'Platform Owned' : 'Publisher Owned'}
            </Tag>
          </List.Item>
        )}
      />
    );
  };

  const handleEditClick = () => {
    if (!selectedDomain) {
      message.info('Select a domain before editing ownership.');
      return;
    }

    if (!ownershipList.length) {
      message.info('No ownership data available to edit.');
      return;
    }

    const publisherManaged = ownershipList.filter((item) => !item.isPlatformOwner).map((item) => item.bidderCode);
    setModalSelectedBidders(publisherManaged);
    setIsModalVisible(true);
  };

  const handleModalCancel = () => {
    setIsModalVisible(false);
  };

  const handleModalSave = async () => {
    if (!selectedDomain) {
      return;
    }

    const payload = ownershipList.map((item) => ({
      wrapId: item.wrapId,
      bidderCode: item.bidderCode,
      isPlatformOwner: !modalSelectedBidders.includes(item.bidderCode),
    }));

    try {
      await replaceOwnerships({
        domain: selectedDomain,
        ownerships: payload,
      }).unwrap();
      message.success('Ownership updated successfully.');
      setIsModalVisible(false);
      refetch();
    } catch (err) {
      console.error('Failed to update ownership:', err);
      message.error('Failed to update ownership. Please try again.');
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', flexWrap: 'wrap' }}>
        <Select
          style={{ width: 240 }}
          placeholder="Select a domain"
          onChange={(value) => setSelectedDomain(value)}
          value={selectedDomain || undefined}
          showSearch
          optionFilterProp="children"
          disabled={!domains.length}
        >
          {domains.map((domain) => (
            <Option key={domain} value={domain}>
              {domain}
            </Option>
          ))}
        </Select>

        <div style={{ flex: 1, display: 'flex', justifyContent: 'flex-end' }}>
          <Button
            type="primary"
            icon={<EditOutlined />}
            onClick={handleEditClick}
            disabled={!selectedDomain || !ownershipList.length}
          >
            Edit
          </Button>
        </div>
      </div>

      <Input.Search
        placeholder="Search bidder..."
        allowClear
        onChange={(e) => setSearchTerm(e.target.value)}
        value={searchTerm}
        disabled={!ownershipList.length}
        styles={{ input: { color: '#000' } }}
      />

      {renderContent()}

      <Modal
        title={`Manage Publisher Ownership${selectedDomain ? ` - ${selectedDomain}` : ''}`}
        open={isModalVisible}
        onOk={handleModalSave}
        confirmLoading={isSaving}
        onCancel={handleModalCancel}
        okText="Save"
        cancelText="Cancel"
        destroyOnClose
      >
        <p style={{ marginBottom: '0.75rem' }}>Select bidders that are managed by the publisher.</p>
        <Select
          mode="multiple"
          style={{ width: '100%' }}
          placeholder="Select bidders"
          value={modalSelectedBidders}
          onChange={(values) => setModalSelectedBidders(values)}
          optionFilterProp="children"
          showSearch
        >
          {ownershipList.map((item) => (
            <Option key={item.bidderCode} value={item.bidderCode}>
              {item.bidderCode}
            </Option>
          ))}
        </Select>
      </Modal>
    </div>
  );
};

export default Owner;


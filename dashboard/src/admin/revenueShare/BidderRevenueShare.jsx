import { useState, useMemo } from 'react';
import { useSelector } from 'react-redux';
import { InputNumber, Button, Select, Popconfirm, Space } from 'antd';
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons';

const { Option } = Select;

const BidderRevenueShare = ({
  domains,
  selectedDomainForBidder,
  setSelectedDomainForBidder,
  bidderEditMode,
  tempBidderRevenueShares,
  bidderRevenueShares,
  handleBidderRevenueShareChange,
  handleBidderAdd,
  handleBidderRemove,
  handleBidderCancelClick,
  handleBidderSaveClick,
  isUpdatingBidder,
  isDeletingBidder,
  handleBidderEditClick,
}) => {
  const [addingBidder, setAddingBidder] = useState(false);
  const [selectedBidders, setSelectedBidders] = useState([]);
  const { reportFilterOptions } = useSelector((state) => state.auth);

  const bidderOptionsFromProfile = useMemo(() => {
    return (reportFilterOptions?.bidderCode || [])
      .map((option) => option?.value)
      .filter(Boolean);
  }, [reportFilterOptions]);

  const allPossibleBidders = useMemo(() => {
    const apiBidders = Object.keys(bidderRevenueShares);
    return [...new Set([...bidderOptionsFromProfile, ...apiBidders])];
  }, [bidderOptionsFromProfile, bidderRevenueShares]);

  const currentBidders = Object.keys(bidderEditMode ? tempBidderRevenueShares : bidderRevenueShares);
  const remainingBidders = allPossibleBidders.filter(b => !currentBidders.includes(b));

  const handleAddClick = () => {
    setAddingBidder(true);
  };

  const handleAddConfirm = () => {
    if (selectedBidders.length > 0) {
      selectedBidders.forEach(handleBidderAdd);
      setSelectedBidders([]);
      setAddingBidder(false);
    }
  };

  const handleAddCancel = () => {
    setAddingBidder(false);
    setSelectedBidders([]);
  };

  return (
    <div style={{ display: 'flex', gap: '5rem', alignItems: 'flex-start' }}>
      <Select
        style={{ width: 200 }}
        placeholder="Select a domain"
        onChange={(value) => setSelectedDomainForBidder(value)}
        value={selectedDomainForBidder}
      >
        {domains.map(domain => (
          <Option key={domain} value={domain}>{domain}</Option>
        ))}
      </Select>

      {selectedDomainForBidder && (
        <div>
          {currentBidders.map((bidder) => (
            <div key={bidder} style={{ marginBottom: '10px', display: 'flex', alignItems: 'center' }}>
              <span style={{ minWidth: '150px', marginRight: '10px' }}>{bidder}</span>
              <InputNumber
                min={0}
                max={100}
                formatter={(value) => `${value} %`}
                parser={(value) => value.replace(' %', '')}
                placeholder="Revenue Share"
                value={bidderEditMode ? tempBidderRevenueShares[bidder] : bidderRevenueShares[bidder]}
                onChange={(value) => handleBidderRevenueShareChange(bidder, value)}
                style={{ width: '100px', marginRight: '10px', color: bidderEditMode ? 'rgba(0, 0, 0, 0.88)' : undefined }}
                disabled={!bidderEditMode}
              />
              {bidderEditMode && (
                <Popconfirm
                  title="Are you sure you want to remove this bidder?"
                  onConfirm={() => handleBidderRemove(bidder)}
                  okText="Yes"
                  cancelText="No"
                >
                  <Button icon={<DeleteOutlined />} danger disabled={!bidderEditMode || isDeletingBidder} />
                </Popconfirm>
              )}
            </div>
          ))}

          {bidderEditMode && !addingBidder && (
            <Button
              type="dashed"
              onClick={handleAddClick}
              style={{ marginTop: '10px' }}
              icon={<PlusOutlined />}
            >
              Add Bidder
            </Button>
          )}

          {bidderEditMode && addingBidder && (
            <Space style={{ marginTop: '10px' }}>
              <Select
                mode="multiple"
                allowClear
                showSearch
                style={{ width: 200 }}
                placeholder="Select bidder(s)"
                optionFilterProp="children"
                onChange={(values) => setSelectedBidders(values)}
                value={selectedBidders}
                filterOption={(input, option) =>
                  option.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
                }
              >
                {remainingBidders.map(b => <Option key={b} value={b}>{b}</Option>)}
              </Select>
              <Button onClick={handleAddConfirm} type="primary">Add</Button>
              <Button onClick={handleAddCancel}>Cancel</Button>
            </Space>
          )}

          <div style={{ textAlign: 'right', marginTop: '20px' }}>
            {bidderEditMode ? (
              <>
                <Button onClick={handleBidderCancelClick} style={{ marginRight: '10px' }} disabled={isUpdatingBidder}>
                  Cancel
                </Button>
                <Button type="primary" onClick={handleBidderSaveClick} loading={isUpdatingBidder}>
                  Save
                </Button>
              </>
            ) : (
              <Button type="primary" onClick={handleBidderEditClick}>
                Edit
              </Button>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default BidderRevenueShare;

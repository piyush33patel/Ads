import { useState, useMemo, useEffect } from 'react';
import {
  Card,
  Spin,
  Alert,
  message,
  InputNumber,
  Button,
  Table,
  Tag,
  Input,
  Space,
  Popconfirm,
  Select,
  Modal,
} from 'antd';
import { EditOutlined, PlusOutlined, DeleteOutlined } from '@ant-design/icons';
import {
  useGetDomainRevenueShareByEmailQuery,
  useSaveOrUpdateDomainRevenueShareMutation,
  useGetBiddersRevenueShareByDomainQuery,
  useSaveOrUpdateBidderRevenueShareMutation,
  useDeleteBiddersRevenueShareForDomainMutation,
  useGetBidderOwnershipByDomainQuery,
  useReplaceBidderOwnershipsByDomainMutation,
  useGetResolutionByDomainQuery,
} from '../../store/revenueShareApi';
import { useSelector } from 'react-redux';

const { Option } = Select;

const RevenueShare = ({ selectedEmail }) => {
  const [selectedDomain, setSelectedDomain] = useState(null);
  const [editMode, setEditMode] = useState(false);
  const [tempRevenueShares, setTempRevenueShares] = useState({});
  const [tempSaasFees, setTempSaasFees] = useState({});
  const [bidderModalVisible, setBidderModalVisible] = useState(false);
  const [tempBidderRevenueShares, setTempBidderRevenueShares] = useState({});
  const [searchTerm, setSearchTerm] = useState('');
  const [ownershipModalVisible, setOwnershipModalVisible] = useState(false);
  const [modalSelectedBidders, setModalSelectedBidders] = useState([]);
  const [addingBidder, setAddingBidder] = useState(false);
  const [selectedBiddersToAdd, setSelectedBiddersToAdd] = useState([]);

  const { data: revenueData = [], isLoading, isError, error, isFetching: isDomainListFetching } = useGetDomainRevenueShareByEmailQuery(selectedEmail, {
    skip: !selectedEmail,
  });
  const [saveOrUpdateDomainRevenueShare, { isLoading: isUpdating }] = useSaveOrUpdateDomainRevenueShareMutation();

  const isDomainListRefreshing = isUpdating || isDomainListFetching;

  const { data: bidderRevenueData = [], isLoading: bidderLoading, isFetching: bidderFetching } = useGetBiddersRevenueShareByDomainQuery(selectedDomain, {
    skip: !selectedDomain,
  });
  const { data: ownershipData = [], isLoading: ownershipLoading, isFetching: ownershipFetching } = useGetBidderOwnershipByDomainQuery(selectedDomain, {
    skip: !selectedDomain,
  });
  const { data: resolutionData, isLoading: resolutionLoading, isFetching: resolutionFetching } = useGetResolutionByDomainQuery(selectedDomain, {
    skip: !selectedDomain,
  });

  const [saveOrUpdateBidderRevenueShare, { isLoading: isUpdatingBidder }] = useSaveOrUpdateBidderRevenueShareMutation();
  const [deleteBiddersRevenueShareForDomain, { isLoading: isDeletingBidder }] = useDeleteBiddersRevenueShareForDomainMutation();
  const [replaceOwnerships, { isLoading: isSavingOwnership }] = useReplaceBidderOwnershipsByDomainMutation();

  const { reportFilterOptions } = useSelector((state) => state.auth);

  const domains = useMemo(() => revenueData.map((item) => item.domain), [revenueData]);
  const revenueShares = useMemo(() => {
    return revenueData.reduce((acc, item) => {
      acc[item.domain] = item.revenueShare;
      return acc;
    }, {});
  }, [revenueData]);
  const saasFees = useMemo(() => {
    return revenueData.reduce((acc, item) => {
      acc[item.domain] = item.saasFee;
      return acc;
    }, {});
  }, [revenueData]);

  // Bidder revenue share: map of bidderCode -> revenueShare % (from domain bidders API).
  const bidderRevenueShares = useMemo(() => {
    return bidderRevenueData.reduce((acc, item) => {
      acc[item.bidderCode] = item.revenueShare;
      return acc;
    }, {});
  }, [bidderRevenueData]);

  // Ownership: list of { bidderCode, wrapId, isPlatformOwner } per domain (Platform vs Publisher owned).
  const ownershipList = useMemo(() => {
    return (ownershipData || [])
      .filter((item) => item?.bidderCode)
      .map((item) => ({
        bidderCode: item.bidderCode,
        wrapId: item.wrapId,
        isPlatformOwner: Boolean(item.isPlatformOwner),
      }))
      .sort((a, b) => a.bidderCode.localeCompare(b.bidderCode));
  }, [ownershipData]);

  // Effective resolution: map of bidderCode -> resolution % (effective share from resolution API).
  const resolutionMap = useMemo(() => (resolutionData && typeof resolutionData === 'object' ? resolutionData : {}), [resolutionData]);

  const isTableLoading = useMemo(
    () =>
      bidderLoading ||
      bidderFetching ||
      ownershipLoading ||
      ownershipFetching ||
      resolutionLoading ||
      resolutionFetching ||
      isUpdatingBidder ||
      isDeletingBidder ||
      isSavingOwnership,
    [
      bidderLoading,
      bidderFetching,
      ownershipLoading,
      ownershipFetching,
      resolutionLoading,
      resolutionFetching,
      isUpdatingBidder,
      isDeletingBidder,
      isSavingOwnership,
    ]
  );

  const bidderOptionsFromProfile = useMemo(() => {
    return (reportFilterOptions?.bidderCode || []).map((opt) => opt?.value).filter(Boolean);
  }, [reportFilterOptions]);

  const allPossibleBidders = useMemo(() => {
    const fromBidder = Object.keys(bidderModalVisible ? tempBidderRevenueShares : bidderRevenueShares);
    return [...new Set([...bidderOptionsFromProfile, ...fromBidder])];
  }, [bidderOptionsFromProfile, bidderRevenueShares, bidderModalVisible, tempBidderRevenueShares]);

  const modalCurrentBidders = Object.keys(bidderModalVisible ? tempBidderRevenueShares : bidderRevenueShares);
  const remainingBidders = allPossibleBidders.filter((b) => !modalCurrentBidders.includes(b));

  const isBidderModalBusy = isDeletingBidder || isUpdatingBidder || bidderLoading || bidderFetching;

  // Merge bidder revenue share, ownership, and effective resolution into one table by bidder.
  const mergedTableData = useMemo(() => {
    // Union of all bidders from the three sources (bidders share, ownership, resolution).
    const bidderSet = new Set([
      ...Object.keys(bidderRevenueShares),
      ...ownershipList.map((o) => o.bidderCode),
      ...Object.keys(resolutionMap),
    ]);
    const bidders = Array.from(bidderSet).filter((b) =>
      (searchTerm || '').trim() ? b.toLowerCase().includes(searchTerm.toLowerCase()) : true
    );
    return bidders.sort((a, b) => a.localeCompare(b)).map((bidderCode) => {
      const ownership = ownershipList.find((o) => o.bidderCode === bidderCode);
      const revenueShare = bidderRevenueShares[bidderCode];
      const resolution = resolutionMap[bidderCode];
      return {
        key: bidderCode,
        bidderCode,
        revenueShare: revenueShare != null ? revenueShare : '—',
        owner: ownership ? (ownership.isPlatformOwner ? 'Platform Owned' : 'Publisher Owned') : '—',
        isPlatformOwner: ownership?.isPlatformOwner,
        wrapId: ownership?.wrapId,
        resolution: resolution != null ? Number(resolution).toFixed(2) + ' %' : '—',
      };
    });
  }, [bidderRevenueShares, ownershipList, resolutionMap, searchTerm]);

  useEffect(() => {
    if (domains.length && !selectedDomain) {
      setSelectedDomain(domains[0]);
    }
    if (selectedDomain && !domains.includes(selectedDomain)) {
      setSelectedDomain(domains[0] || null);
    }
  }, [domains, selectedDomain]);

  useEffect(() => {
    if (bidderModalVisible) {
      setTempBidderRevenueShares({ ...bidderRevenueShares });
    }
  }, [bidderRevenueShares, bidderModalVisible]);

  const handleRevenueShareChange = (domain, value) => {
    setTempRevenueShares((prev) => ({ ...prev, [domain]: value }));
  };
  const handleSaasFeesChange = (domain, value) => {
    setTempSaasFees((prev) => ({ ...prev, [domain]: value }));
  };
  const handleBidderRevenueShareChange = (bidderCode, value) => {
    setTempBidderRevenueShares((prev) => ({ ...prev, [bidderCode]: value }));
  };

  const handleEditClick = () => {
    setTempRevenueShares({ ...revenueShares });
    setTempSaasFees({ ...saasFees });
    setEditMode(true);
  };
  const handleSaveClick = async () => {
    const updatedData = domains.map((domain) => ({
      domain,
      revenueShare: tempRevenueShares[domain] ?? 0,
      saasFee: tempSaasFees[domain] ?? 0,
    }));
    try {
      await saveOrUpdateDomainRevenueShare(updatedData).unwrap();
      message.success('Revenue shares and SAAS fees updated successfully!');
      setEditMode(false);
    } catch (err) {
      message.error('Failed to update revenue shares and SAAS fees.');
      console.error(err);
    }
  };
  const handleCancelClick = () => setEditMode(false);

  const handleBidderEditClick = () => {
    setTempBidderRevenueShares({ ...bidderRevenueShares });
    setAddingBidder(false);
    setSelectedBiddersToAdd([]);
    setBidderModalVisible(true);
  };
  const handleBidderSaveClick = async () => {
    const updatedData = Object.entries(tempBidderRevenueShares).map(([bidderCode, revenueShare]) => ({
      bidderCode,
      revenueShare: revenueShare ?? 0,
    }));
    try {
      await saveOrUpdateBidderRevenueShare({ domain: selectedDomain, bidderRevenueShares: updatedData }).unwrap();
      message.success('Bidder revenue shares updated successfully!');
      setBidderModalVisible(false);
    } catch (err) {
      message.error('Failed to update bidder revenue shares.');
      console.error(err);
    }
  };
  const handleBidderModalCancel = () => setBidderModalVisible(false);

  const handleBidderAdd = (bidderCode) => {
    setTempBidderRevenueShares((prev) => ({ ...prev, [bidderCode]: 0 }));
  };
  const handleAddBiddersConfirm = () => {
    selectedBiddersToAdd.forEach(handleBidderAdd);
    setSelectedBiddersToAdd([]);
    setAddingBidder(false);
  };

  const handleBidderRemove = async (bidderCode) => {
    const existing = bidderRevenueData.find((b) => b.bidderCode === bidderCode);
    if (!existing) {
      setTempBidderRevenueShares((prev) => {
        const next = { ...prev };
        delete next[bidderCode];
        return next;
      });
      return;
    }
    try {
      await deleteBiddersRevenueShareForDomain({
        domain: selectedDomain,
        bidderRevenueShares: [existing],
      }).unwrap();
      message.success(`Bidder ${bidderCode} removed.`);
    } catch (err) {
      message.error(`Failed to remove bidder ${bidderCode}.`);
      console.error(err);
    }
  };

  const handleOwnershipEdit = () => {
    const publisherManaged = ownershipList.filter((o) => !o.isPlatformOwner).map((o) => o.bidderCode);
    setModalSelectedBidders(publisherManaged);
    setOwnershipModalVisible(true);
  };
  const handleOwnershipSave = async () => {
    const payload = ownershipList.map((item) => ({
      wrapId: item.wrapId,
      bidderCode: item.bidderCode,
      isPlatformOwner: !modalSelectedBidders.includes(item.bidderCode),
    }));
    try {
      await replaceOwnerships({ domain: selectedDomain, ownerships: payload }).unwrap();
      message.success('Ownership updated successfully.');
      setOwnershipModalVisible(false);
    } catch (err) {
      message.error('Failed to update ownership.');
      console.error(err);
    }
  };

  if (!selectedEmail) return null;
  if (isLoading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '200px' }}>
        <Spin size="large" />
      </div>
    );
  }
  if (isError) {
    return <Alert message="Error" description={error?.toString()} type="error" showIcon />;
  }

  return (
    <Card title="Revenue Share">
      <div style={{ display: 'flex', gap: '24px', minHeight: '400px' }}>
        {/* Left: Domain list with Revenue Share & SAAS Fee */}
        <div style={{ flex: '0 0 420px', borderRight: '1px solid #f0f0f0', paddingRight: '24px', position: 'relative' }}>
          {isDomainListRefreshing && (
            <div
              style={{
                position: 'absolute',
                inset: 0,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                backgroundColor: 'rgba(255, 255, 255, 0.7)',
                zIndex: 10,
                borderRadius: 4,
              }}
            >
              <Spin size="large" tip="Updating..." />
            </div>
          )}
          <div style={{ marginBottom: 30, fontWeight: 600, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span>Domains</span>
            {editMode ? (
              <Space>
                <Button size="small" onClick={handleCancelClick} disabled={isUpdating}>
                  Cancel
                </Button>
                <Button size="small" type="primary" onClick={handleSaveClick} loading={isUpdating}>
                  Save
                </Button>
              </Space>
            ) : (
              <Button size="small" type="primary" onClick={handleEditClick} icon={<EditOutlined />}>
                Edit
              </Button>
            )}
          </div>
          <div style={{ fontWeight: 500, color: '#666', fontSize: 10, marginBottom: 8, display: 'flex', alignItems: 'center' }}>
            <span style={{ display: 'inline-block', width: 160, flexShrink: 0 }}>Domain</span>
            <span style={{ display: 'inline-block', width: 100, flexShrink: 0, textAlign: 'right' }}>Rev Share %</span>
            <span style={{ display: 'inline-block', width: 100, flexShrink: 0, textAlign: 'right' }}>SAAS Fee</span>
          </div>
          {domains.map((domain) => (
            <div
              key={domain}
              onClick={() => setSelectedDomain(domain)}
              style={{
                display: 'flex',
                alignItems: 'center',
                padding: '8px 0',
                borderBottom: '1px solid #f0f0f0',
                cursor: 'pointer',
                backgroundColor: selectedDomain === domain ? '#e6f4ff' : undefined,
                borderRadius: 4,
                paddingLeft: 4,
                paddingRight: 4,
              }}
            >
              <span style={{ width: 160, flexShrink: 0, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', fontWeight: 500 }}>
                {domain}
              </span>
              <span style={{ width: 100, flexShrink: 0, textAlign: 'right', display: 'inline-flex', justifyContent: 'flex-end' }}>
                {editMode ? (
                  <InputNumber
                    min={0}
                    max={100}
                    size="small"
                    style={{ width: '100%' }}
                    value={tempRevenueShares[domain]}
                    onChange={(v) => handleRevenueShareChange(domain, v)}
                    formatter={(v) => `${v}%`}
                    parser={(v) => (v ? v.replace('%', '') : 0)}
                  />
                ) : (
                  `${revenueShares[domain] ?? 0}%`
                )}
              </span>
              <span style={{ width: 100, flexShrink: 0, textAlign: 'right', display: 'inline-flex', justifyContent: 'flex-end' }}>
                {editMode ? (
                  <InputNumber
                    min={0}
                    step={0.00001}
                    precision={5}
                    size="small"
                    style={{ width: '100%' }}
                    value={tempSaasFees[domain]}
                    onChange={(v) => handleSaasFeesChange(domain, v)}
                    formatter={(v) => `$${v}`}
                    parser={(v) => (v ? String(v).replace('$', '') : 0)}
                  />
                ) : (
                  `$${saasFees[domain] ?? 0}`
                )}
              </span>
            </div>
          ))}
        </div>

        {/* Right: Bidder | Revenue Share | Owner | Resolution table (when domain selected) */}
        <div style={{ flex: 1, minWidth: 0 }}>
          {!selectedDomain ? (
            <Alert message="Select a domain from the list to view bidder, owner and resolution details." type="info" />
          ) : (
            <>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12, flexWrap: 'wrap', gap: 8 }}>
                <Input.Search
                  placeholder="Search bidders"
                  allowClear
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  style={{ width: 220 }}
                  styles={{ input: { color: 'rgba(0, 0, 0, 0.88)' } }}
                />
                <Space>
                  <Button size="small" icon={<EditOutlined />} onClick={handleBidderEditClick}>
                    Edit Bidders
                  </Button>
                  <Button
                    size="small"
                    icon={<EditOutlined />}
                    onClick={handleOwnershipEdit}
                    disabled={!ownershipList.length}
                  >
                    Edit Ownership
                  </Button>
                </Space>
              </div>

              {isTableLoading ? (
                <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 280, padding: '2rem 0' }}>
                  <Spin size="large" tip="Loading..." />
                </div>
              ) : (
                <Table
                  size="small"
                  pagination={false}
                  scroll={{ x: 500 }}
                  dataSource={mergedTableData}
                  columns={[
                    {
                      title: 'Bidder Name',
                      dataIndex: 'bidderCode',
                      key: 'bidderCode',
                      width: 180,
                      fixed: 'left',
                    },
                    {
                      title: 'Revenue Share (%)',
                      dataIndex: 'revenueShare',
                      key: 'revenueShare',
                      width: 140,
                      render: (val) => (val !== '—' ? val + '%' : val),
                    },
                    {
                      title: 'Owner',
                      dataIndex: 'owner',
                      key: 'owner',
                      width: 140,
                      render: (owner) =>
                        owner === '—' ? owner : <Tag color={owner === 'Platform Owned' ? 'green' : 'default'}>{owner}</Tag>,
                    },
                    {
                      title: 'Resolution (%)',
                      dataIndex: 'resolution',
                      key: 'resolution',
                      width: 120,
                    },
                  ]}
                />
              )}
            </>
          )}
        </div>
      </div>

      <Modal
        title={`Edit Ownership – ${selectedDomain}`}
        open={ownershipModalVisible}
        onOk={handleOwnershipSave}
        confirmLoading={isSavingOwnership}
        onCancel={() => setOwnershipModalVisible(false)}
        okText="Save"
        cancelText="Cancel"
        destroyOnClose
        maskClosable={!isSavingOwnership}
        closable={!isSavingOwnership}
        cancelButtonProps={{ disabled: isSavingOwnership }}
      >
        <p style={{ marginBottom: 8 }}>Select bidders that are managed by the publisher (Publisher Owned).</p>
        <Select
          mode="multiple"
          style={{ width: '100%' }}
          placeholder="Select bidders"
          value={modalSelectedBidders}
          onChange={setModalSelectedBidders}
          optionFilterProp="label"
          showSearch
          options={ownershipList.map((o) => ({ label: o.bidderCode, value: o.bidderCode }))}
        />
      </Modal>

      <Modal
        title={`Edit Bidder Revenue Share – ${selectedDomain}`}
        open={bidderModalVisible}
        onCancel={handleBidderModalCancel}
        footer={null}
        width={520}
        destroyOnClose
        maskClosable={!isBidderModalBusy}
        closable={!isBidderModalBusy}
      >
        <div style={{ marginBottom: 16 }}>
          <div style={{ display: 'flex', marginBottom: 12, fontWeight: 600 }}>
            <span style={{ minWidth: 180 }}>Bidder</span>
            <span style={{ minWidth: 140, textAlign: 'center' }}>Revenue Share (%)</span>
          </div>
          {bidderModalVisible && modalCurrentBidders.map((bidder) => (
            <div key={bidder} style={{ marginBottom: 10, display: 'flex', alignItems: 'center' }}>
              <span style={{ minWidth: 180, marginRight: 10 }}>{bidder}</span>
              <InputNumber
                min={0}
                max={100}
                formatter={(value) => `${value} %`}
                parser={(value) => value.replace(' %', '')}
                placeholder="Revenue Share"
                value={tempBidderRevenueShares[bidder]}
                onChange={(value) => handleBidderRevenueShareChange(bidder, value)}
                style={{ width: 120, marginRight: 10 }}
              />
              <Popconfirm
                title="Remove this bidder?"
                onConfirm={() => handleBidderRemove(bidder)}
                okText="Yes"
                cancelText="No"
              >
                <Button icon={<DeleteOutlined />} danger disabled={isDeletingBidder} size="small" />
              </Popconfirm>
            </div>
          ))}
          {bidderModalVisible && !addingBidder && (
            <Button
              type="dashed"
              onClick={() => setAddingBidder(true)}
              style={{ marginTop: 8 }}
              icon={<PlusOutlined />}
            >
              Add Bidder
            </Button>
          )}
          {bidderModalVisible && addingBidder && (
            <Space style={{ marginTop: 10 }}>
              <Select
                mode="multiple"
                allowClear
                showSearch
                style={{ width: 220 }}
                placeholder="Select bidder(s)"
                optionFilterProp="children"
                onChange={(values) => setSelectedBiddersToAdd(values)}
                value={selectedBiddersToAdd}
                filterOption={(input, option) =>
                  (option?.label ?? '').toLowerCase().indexOf(input.toLowerCase()) >= 0
                }
                options={remainingBidders.map((b) => ({ label: b, value: b }))}
              />
              <Button onClick={handleAddBiddersConfirm} type="primary" disabled={!selectedBiddersToAdd.length}>
                Add
              </Button>
              <Button onClick={() => { setAddingBidder(false); setSelectedBiddersToAdd([]); }}>
                Cancel
              </Button>
            </Space>
          )}
        </div>
        <div style={{ textAlign: 'right', marginTop: 20, paddingTop: 16, borderTop: '1px solid #f0f0f0' }}>
          <Button onClick={handleBidderModalCancel} style={{ marginRight: 8 }} disabled={isBidderModalBusy}>
            Cancel
          </Button>
          <Button type="primary" onClick={handleBidderSaveClick} loading={isUpdatingBidder} disabled={isBidderModalBusy}>
            Save
          </Button>
        </div>
      </Modal>
    </Card>
  );
};

export default RevenueShare;

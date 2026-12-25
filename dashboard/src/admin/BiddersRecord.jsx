import { useState, useMemo, useEffect } from 'react';
import { Card, Tag, Typography, Spin, Alert, Select, Button, Modal, Empty, Input, Badge, Space, Divider, Row, Col, message } from 'antd';
import { SwapOutlined, SearchOutlined, PlusOutlined } from '@ant-design/icons';
import { diffArrays } from 'diff';
import { useGetBiddersListQuery, useLazyGetBiddersVersionQuery, useUpdateBiddersMutation } from '../store/biddersApi';

const { Title, Text } = Typography;

const formatDate = (iso) => {
  const d = new Date(iso);
  return d.toLocaleDateString('en-US', {
    year: 'numeric', month: 'short', day: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
};

const VersionLabel = ({ version }) => (
  <span>
    {formatDate(version.lastModified)}
    {version.isLatest && (
      <Tag color="green" style={{ marginLeft: 8, fontSize: 11 }}>Latest</Tag>
    )}
  </span>
);

const DiffView = ({ oldBidders, newBidders, oldLabel, newLabel }) => {
  const changes = diffArrays(oldBidders, newBidders);

  const added = [];
  const removed = [];
  const unchanged = [];

  changes.forEach((part) => {
    if (part.added) added.push(...part.value);
    else if (part.removed) removed.push(...part.value);
    else unchanged.push(...part.value);
  });

  const allEntries = [
    ...added.map((v) => ({ value: v, type: 'added' })),
    ...removed.map((v) => ({ value: v, type: 'removed' })),
    ...unchanged.map((v) => ({ value: v, type: 'unchanged' })),
  ].sort((a, b) => a.value.localeCompare(b.value));

  return (
    <div>
      <div style={{ display: 'flex', gap: 16, marginBottom: 20, flexWrap: 'wrap' }}>
        <Space>
          <Badge color="#f5222d" />
          <Text type="secondary">Removed in newer version ({removed.length})</Text>
        </Space>
        <Space>
          <Badge color="#52c41a" />
          <Text type="secondary">Added in newer version ({added.length})</Text>
        </Space>
        <Space>
          <Badge color="#d9d9d9" />
          <Text type="secondary">Unchanged ({unchanged.length})</Text>
        </Space>
      </div>

      <Row gutter={[24, 0]}>
        <Col xs={24} md={12}>
          <Card
            size="small"
            title={<Text strong>{oldLabel} ({oldBidders.length} bidders)</Text>}
            style={{ marginBottom: 16 }}
          >
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {oldBidders.map((b) => {
                const wasRemoved = removed.includes(b);
                return (
                  <Tag
                    key={b}
                    color={wasRemoved ? 'red' : undefined}
                    style={wasRemoved ? { fontWeight: 600 } : { color: '#8c8c8c' }}
                  >
                    {wasRemoved ? `- ${b}` : b}
                  </Tag>
                );
              })}
            </div>
          </Card>
        </Col>

        <Col xs={24} md={12}>
          <Card
            size="small"
            title={<Text strong>{newLabel} ({newBidders.length} bidders)</Text>}
            style={{ marginBottom: 16 }}
          >
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
              {newBidders.map((b) => {
                const wasAdded = added.includes(b);
                return (
                  <Tag
                    key={b}
                    color={wasAdded ? 'green' : undefined}
                    style={wasAdded ? { fontWeight: 600 } : { color: '#8c8c8c' }}
                  >
                    {wasAdded ? `+ ${b}` : b}
                  </Tag>
                );
              })}
            </div>
          </Card>
        </Col>
      </Row>

      <Divider>Unified Diff</Divider>
      <Card size="small">
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
          {allEntries.map(({ value, type }) => {
            const color = type === 'added' ? 'green' : type === 'removed' ? 'red' : undefined;
            const prefix = type === 'added' ? '+ ' : type === 'removed' ? '- ' : '';
            return (
              <Tag
                key={`${type}-${value}`}
                color={color}
                style={type === 'unchanged' ? { color: '#8c8c8c' } : { fontWeight: 600 }}
              >
                {prefix}{value}
              </Tag>
            );
          })}
        </div>
      </Card>
    </div>
  );
};

const BiddersRecord = () => {
  const { data, isLoading, isError, error } = useGetBiddersListQuery();
  const [fetchVersionA] = useLazyGetBiddersVersionQuery();
  const [fetchVersionB] = useLazyGetBiddersVersionQuery();
  const [updateBidders, { isLoading: isUpdating }] = useUpdateBiddersMutation();
  const [searchTerm, setSearchTerm] = useState('');
  const [versionA, setVersionA] = useState(null);
  const [versionB, setVersionB] = useState(null);
  const [diffData, setDiffData] = useState(null);
  const [diffModalOpen, setDiffModalOpen] = useState(false);
  const [comparing, setComparing] = useState(false);
  const [addModalOpen, setAddModalOpen] = useState(false);
  const [editableBidders, setEditableBidders] = useState([]);
  const [inputValue, setInputValue] = useState('');

  const bidders = data?.bidders ?? [];
  const versions = data?.versions ?? [];

  useEffect(() => {
    if (addModalOpen) {
      setEditableBidders([...bidders]);
      setInputValue('');
    }
  }, [addModalOpen]);

  const handleAddBidder = () => {
    const trimmed = inputValue.trim();
    if (!trimmed) return;
    const newEntries = trimmed
      .split(',')
      .map((s) => s.trim())
      .filter((s) => s && !editableBidders.includes(s));
    if (newEntries.length > 0) {
      setEditableBidders([...editableBidders, ...newEntries]);
    }
    setInputValue('');
  };

  const handleRemoveBidder = (bidder) => {
    setEditableBidders(editableBidders.filter((b) => b !== bidder));
  };

  const handleUpdateBidders = async () => {
    if (editableBidders.length === 0) {
      message.warning('Bidders list cannot be empty');
      return;
    }
    try {
      await updateBidders(editableBidders).unwrap();
      message.success('Bidders updated successfully');
      setAddModalOpen(false);
    } catch (err) {
      message.error('Failed to update bidders');
      console.error('Failed to update bidders', err);
    }
  };

  const filteredBidders = useMemo(() => {
    if (!searchTerm.trim()) return bidders;
    const term = searchTerm.toLowerCase();
    return bidders.filter((b) => b.toLowerCase().includes(term));
  }, [bidders, searchTerm]);

  const versionOptions = versions.map((v) => ({
    value: v.versionId,
    label: `${formatDate(v.lastModified)}${v.isLatest ? ' (Latest)' : ''}`,
  }));

  const handleCompare = async () => {
    if (!versionA || !versionB) return;
    setComparing(true);
    try {
      const [resA, resB] = await Promise.all([
        fetchVersionA(versionA).unwrap(),
        fetchVersionB(versionB).unwrap(),
      ]);

      const vA = versions.find((v) => v.versionId === versionA);
      const vB = versions.find((v) => v.versionId === versionB);
      const dateA = new Date(vA?.lastModified ?? 0);
      const dateB = new Date(vB?.lastModified ?? 0);

      const [older, newer] = dateA <= dateB
        ? [{ bidders: resA.bidders, version: vA }, { bidders: resB.bidders, version: vB }]
        : [{ bidders: resB.bidders, version: vB }, { bidders: resA.bidders, version: vA }];

      setDiffData({
        oldBidders: older.bidders,
        newBidders: newer.bidders,
        oldLabel: formatDate(older.version.lastModified),
        newLabel: formatDate(newer.version.lastModified),
      });
      setDiffModalOpen(true);
    } catch (err) {
      console.error('Failed to fetch versions for comparison', err);
    } finally {
      setComparing(false);
    }
  };

  if (isLoading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: 200 }}>
        <Spin size="large" />
      </div>
    );
  }

  if (isError) {
    return <Alert message="Error" description={error?.toString()} type="error" showIcon />;
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 24 }}>
        <Button
          type="primary"
          icon={<PlusOutlined />}
          onClick={() => setAddModalOpen(true)}
        >
          Add Bidders
        </Button>
      </div>
 
      {/* Version Comparison */}
      <Card style={{ marginBottom: 24 }}>
        <Title level={5} style={{ marginTop: 0 }}>Compare Versions</Title>
        <div style={{ display: 'flex', gap: 12, alignItems: 'center', flexWrap: 'wrap' }}>
          <Select
            placeholder="Select version A"
            style={{ minWidth: 260 }}
            options={versionOptions}
            value={versionA}
            onChange={setVersionA}
            showSearch
            optionFilterProp="label"
          />
          <SwapOutlined style={{ fontSize: 18, color: '#8c8c8c' }} />
          <Select
            placeholder="Select version B"
            style={{ minWidth: 260 }}
            options={versionOptions}
            value={versionB}
            onChange={setVersionB}
            showSearch
            optionFilterProp="label"
          />
          <Button
            type="primary"
            onClick={handleCompare}
            disabled={!versionA || !versionB || versionA === versionB}
            loading={comparing}
          >
            Compare
          </Button>
        </div>
        {versionA && versionB && versionA === versionB && (
          <Text type="warning" style={{ display: 'block', marginTop: 8 }}>
            Please select two different versions to compare.
          </Text>
        )}
      </Card>

      {/* Current Bidders List */}
      <Card
        title={
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
            <Space>
              <Title level={5} style={{ margin: 0 }}>
                Current Bidders
              </Title>
              <Tag color="blue">{bidders.length}</Tag>
              {versions.length > 0 && (
                <Text type="secondary" style={{ fontSize: 13 }}>
                  Last updated: {formatDate(versions.find((v) => v.isLatest)?.lastModified ?? versions[0].lastModified)}
                </Text>
              )}
            </Space>
            <Input
              placeholder="Search bidders..."
              prefix={<SearchOutlined />}
              onChange={(e) => setSearchTerm(e.target.value)}
              style={{ width: 260 }}
              allowClear
            />
          </div>
        }
      >
        {filteredBidders.length > 0 ? (
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            {filteredBidders.map((bidder) => (
              <Tag key={bidder} style={{ fontSize: 13, padding: '4px 10px' }}>
                {bidder}
              </Tag>
            ))}
          </div>
        ) : (
          <Empty description="No bidders match your search" />
        )}
      </Card>

      {/* Diff Modal */}
      <Modal
        title="Version Comparison"
        open={diffModalOpen}
        onCancel={() => setDiffModalOpen(false)}
        footer={null}
        width={1000}
        destroyOnClose
      >
        {diffData && (
          <DiffView
            oldBidders={diffData.oldBidders}
            newBidders={diffData.newBidders}
            oldLabel={diffData.oldLabel}
            newLabel={diffData.newLabel}
          />
        )}
      </Modal>

      {/* Add Bidders Modal */}
      <Modal
        title="Manage Bidders"
        open={addModalOpen}
        onCancel={() => setAddModalOpen(false)}
        onOk={handleUpdateBidders}
        okText="Update Bidders"
        confirmLoading={isUpdating}
        width={700}
        destroyOnClose
      >
        <div style={{ marginBottom: 12 }}>
          <Text type="secondary">
            Add new bidders or remove existing ones. The full list will be saved when you click "Update Bidders".
          </Text>
        </div>
        <Space.Compact style={{ width: '100%', marginBottom: 16 }}>
          <Input
            placeholder="Enter bidder name (comma-separated for multiple)"
            value={inputValue}
            onChange={(e) => setInputValue(e.target.value)}
            onPressEnter={handleAddBidder}
          />
          <Button type="primary" onClick={handleAddBidder}>
            Add
          </Button>
        </Space.Compact>
        <div
          style={{
            border: '1px solid #d9d9d9',
            borderRadius: 8,
            padding: 12,
            minHeight: 100,
            maxHeight: 350,
            overflowY: 'auto',
          }}
        >
          {editableBidders.length > 0 ? (
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
              {editableBidders.map((bidder) => (
                <Tag
                  key={bidder}
                  closable
                  onClose={(e) => {
                    e.preventDefault();
                    handleRemoveBidder(bidder);
                  }}
                  style={{ fontSize: 13, padding: '4px 10px' }}
                >
                  {bidder}
                </Tag>
              ))}
            </div>
          ) : (
            <Empty description="No bidders added" image={Empty.PRESENTED_IMAGE_SIMPLE} />
          )}
        </div>
        <div style={{ marginTop: 8, textAlign: 'right' }}>
          <Text type="secondary">{editableBidders.length} bidder(s)</Text>
        </div>
      </Modal>
    </div>
  );
};

export default BiddersRecord;

import { useState, useMemo } from 'react';
import { Button, Modal, Form, Input, Table, Select, Popconfirm, Spin, Space, Typography, Tooltip, message } from 'antd';
import { SearchOutlined, EditOutlined, DeleteOutlined, LinkOutlined, CopyOutlined } from '@ant-design/icons';
import {
  useGetWrappersQuery,
  useCreateWrapperMutation,
  useUpdateWrapperMutation,
  useDeleteWrapperMutation,
} from '../store/wrapperApi';

function formatCompactUrl(full) {
  let s;
  try {
    const u = new URL(full);
    const path = (u.pathname === '/' ? '' : u.pathname) + u.search + u.hash;
    s = path ? `${u.host}${path}` : u.host;
  } catch {
    s = full.replace(/^https?:\/\//i, '');
  }
  const maxLen = 24;
  if (s.length <= maxLen) {
    return s;
  }
  const ellipsis = '…';
  const inner = maxLen - ellipsis.length;
  const headLen = Math.ceil(inner / 2);
  const tailLen = Math.floor(inner / 2);
  return `${s.slice(0, headLen)}${ellipsis}${s.slice(-tailLen)}`;
}


function singleUrlTooltipTitle(text) {
  return (
    <div style={{ whiteSpace: 'nowrap', textAlign: 'left' }}>
      {text}
    </div>
  );
}

const URL_PREVIEW_TOOLTIP_STYLES = {
  root: { maxWidth: 'none' },
  body: { maxWidth: 'none', whiteSpace: 'nowrap' },
};

function copyUrlToClipboard(text) {
  navigator.clipboard.writeText(text).then(
    () => message.success('Copied'),
    () => message.error('Could not copy')
  );
}

function UrlPreviewRow({ full }) {
  const compact = formatCompactUrl(full);
  return (
    <div
      style={{
        display: 'flex',
        alignItems: 'center',
        gap: 8,
        minWidth: 0,
        width: '100%',
      }}
    >
      <Tooltip
        title={singleUrlTooltipTitle(full)}
        placement="topLeft"
        styles={URL_PREVIEW_TOOLTIP_STYLES}
      >
        <span
          style={{
            flex: 1,
            minWidth: 0,
            display: 'block',
            overflow: 'hidden',
            cursor: 'help',
          }}
        >
          <Typography.Text ellipsis style={{ width: '100%', display: 'block', marginBottom: 0, fontSize: 12 }}>
            {compact}
          </Typography.Text>
        </span>
      </Tooltip>
      <Space size={0} style={{ flexShrink: 0, color: 'rgba(0, 0, 0, 0.45)' }}>
        <Tooltip title="Copy this URL">
          <Button
            type="text"
            size="small"
            icon={<CopyOutlined />}
            onClick={(e) => {
              e.stopPropagation();
              copyUrlToClipboard(full);
            }}
            aria-label="Copy URL"
            style={{ width: 28, height: 28, padding: 0 }}
          />
        </Tooltip>
        <Tooltip title="Open in new tab">
          <Button
            type="text"
            size="small"
            icon={<LinkOutlined />}
            href={full}
            target="_blank"
            rel="noopener noreferrer"
            onClick={(e) => e.stopPropagation()}
            aria-label="Open URL in new tab"
            style={{ width: 28, height: 28, padding: 0 }}
          />
        </Tooltip>
      </Space>
    </div>
  );
}

function UrlsTableCell({ urls }) {
  if (!urls?.length) {
    return <span style={{ color: 'rgba(0, 0, 0, 0.25)' }}>—</span>;
  }

  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        gap: 6,
        minWidth: 0,
      }}
    >
      {urls.map((urlObj, index) => (
        <UrlPreviewRow key={`${urlObj.path}-${index}`} full={urlObj.path} />
      ))}
    </div>
  );
}

const WrapperAndDomains = () => {
  const [isModalVisible, setIsModalVisible] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [form] = Form.useForm();
  const [searchText, setSearchText] = useState('');

  const { data: wrappers, isFetching, isError, error } = useGetWrappersQuery();
  const [createWrapper, { isLoading: isCreating }] = useCreateWrapperMutation();
  const [updateWrapper, { isLoading: isUpdating }] = useUpdateWrapperMutation();
  const [deleteWrapper, { isLoading: isDeleting }] = useDeleteWrapperMutation();
  const [deletingKey, setDeletingKey] = useState('');

  const filteredData = useMemo(() => {
    if (!wrappers) {
      return [];
    }
    const lowercasedSearchText = searchText.toLowerCase();
    if (!lowercasedSearchText) {
      return wrappers;
    }
    return wrappers.filter((item) => {
      const urlsMatch =
        item.urls && item.urls.some((url) => 
          url.path.toLowerCase().includes(lowercasedSearchText) ||
          url.host.toLowerCase().includes(lowercasedSearchText)
        );
      const displayNameMatch =
        item.displayName && item.displayName.toLowerCase().includes(lowercasedSearchText);
      const wrapperIdMatch =
        item.wrapperId && String(item.wrapperId).toLowerCase().includes(lowercasedSearchText);
      const networkCodeMatch =
        item.networkCode && String(item.networkCode).toLowerCase().includes(lowercasedSearchText);
      const clientMatch =
        item.client && item.client.toLowerCase().includes(lowercasedSearchText);
      const accountManagersMatch =
        item.accountManagers && item.accountManagers.some((am) =>
          am.toLowerCase().includes(lowercasedSearchText)
        );
      return urlsMatch || displayNameMatch || wrapperIdMatch || networkCodeMatch || clientMatch || accountManagersMatch;
    });
  }, [searchText, wrappers]);

  const showModal = () => {
    setEditingRecord(null);
    form.resetFields();
    setIsModalVisible(true);
  };

  const showEditModal = (record) => {
    setEditingRecord(record);
    const urlPaths = record.urls.map(url => url.path);
    form.setFieldsValue({
      urls: urlPaths,
      displayName: record.displayName,
      wrapperId: record.wrapperId,
      networkCode: record.networkCode,
      client: record.client,
    });
    setIsModalVisible(true);
  };

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      console.log('Form values: ', values);
      const newUrls = values.urls.map((url) => ({
        path: url,
        host: new URL(url).hostname,
      }));
      const payload = {
        urls: newUrls,
        displayName: values.displayName?.trim() || undefined,
        wrapperId: values.wrapperId?.trim() || undefined,
        networkCode: values.networkCode?.trim() || undefined,
        client: values.client?.trim() || undefined,
      };

      if (editingRecord) {
        // Update existing wrapper
        await updateWrapper({ wrapperId: editingRecord.wrapperId, wrapperDto: payload }).unwrap();
      } else {
        // Create new wrapper
        await createWrapper(payload).unwrap();
      }

      form.resetFields();
      setEditingRecord(null);
      setIsModalVisible(false);
    } catch (info) {
      console.log('Validate Failed:', info);
    }
  };

  const handleCancel = () => {
    setEditingRecord(null);
    form.resetFields();
    setIsModalVisible(false);
  };

  const handleDelete = (wrapperId) => {
    setDeletingKey(wrapperId);
    deleteWrapper(wrapperId);
  };

  const columns = [
    {
      title: 'URLs',
      dataIndex: 'urls',
      key: 'urls',
      width: 300,
      render: (urls) => <UrlsTableCell urls={urls} />,
    },
    {
      title: 'Display Name',
      dataIndex: 'displayName',
      key: 'displayName',
    },
    {
      title: 'Wrapper ID',
      dataIndex: 'wrapperId',
      key: 'wrapperId',
    },
    {
      title: 'Network Code',
      dataIndex: 'networkCode',
      key: 'networkCode',
      render: (text) => text || '-',
    },
    {
      title: 'Client',
      dataIndex: 'client',
      key: 'client',
      render: (text) => text || '-',
    },
    {
      title: 'Account Managers',
      dataIndex: 'accountManagers',
      key: 'accountManagers',
      render: (managers) =>
        managers?.length ? managers.join(', ') : '-',
    },
    {
      title: 'Action',
      key: 'action',
      render: (_, record) => {
        const isCurrentlyDeleting = isDeleting && deletingKey === record.wrapperId;
        
        return (
          <Space>
            <Button
              type="text"
              icon={<EditOutlined />}
              onClick={() => showEditModal(record)}
              disabled={isCurrentlyDeleting}
            />
            {wrappers && wrappers.length >= 1 && (
              <Popconfirm 
                title="Sure to delete?" 
                onConfirm={() => handleDelete(record.wrapperId)}
                disabled={isCurrentlyDeleting}
              >
                {isCurrentlyDeleting ? (
                  <Spin size="small" />
                ) : (
                  <Button
                    type="text"
                    icon={<DeleteOutlined />}
                    danger
                  />
                )}
              </Popconfirm>
            )}
          </Space>
        );
      },
    },
  ];

  if (isError) {
    return <div>Error fetching data: {error.toString()}</div>;
  }

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <Button type="primary" onClick={showModal}>
          Add New
        </Button>
        <Input
          placeholder="Search URLs, Display Name, Wrapper ID, Network Code, Client, or Account Manager"
          onChange={(e) => setSearchText(e.target.value)}
          style={{ width: 400, color: 'black' }}
          allowClear
          prefix={<SearchOutlined />}
        />
      </div>
      <Table columns={columns} dataSource={filteredData} loading={isFetching} rowKey="wrapperId" />
      <Modal
        title={editingRecord ? "Edit Wrapper or Domain" : "Add New Wrapper or Domain"}
        open={isModalVisible}
        onOk={handleOk}
        onCancel={handleCancel}
        confirmLoading={isCreating || isUpdating}
      >
        <Form form={form} layout="vertical" name="form_in_modal">
          <Form.Item
            name="urls"
            label="URLs"
            rules={[
              {
                required: true,
                message: 'Please input at least one URL!',
              },
              {
                validator: (_, value) => {
                  if (!value || value.length === 0) {
                    return Promise.resolve();
                  }
                  const invalidUrls = value.filter((url) => {
                    try {
                      new URL(url);
                      return false;
                    } catch {
                      return true;
                    }
                  });
                  if (invalidUrls.length > 0) {
                    return Promise.reject(new Error(`Invalid URLs: ${invalidUrls.join(', ')}`));
                  }
                  return Promise.resolve();
                },
              },
            ]}
            normalize={(values) => (values || []).map((v) => v.trim()).filter(Boolean)}
          >
            <Select
              mode="tags"
              style={{ width: '100%' }}
              placeholder="Add actual URL paths and press Enter"
              tokenSeparators={[',', ' ']}
            />
          </Form.Item>
          <Form.Item
            name="displayName"
            label="Display Name"
            normalize={(value) => (value || '').trim()}
          >
            <Input style={{ color: 'black' }} />
          </Form.Item>
          <Form.Item
            name="wrapperId"
            label="Wrapper ID"
            rules={[
              {
                pattern: /^[0-9]+$/,
                message: 'Wrapper ID must contain only numbers.',
              },
            ]}
            normalize={(value) => (value || '').trim()}
          >
            <Input style={{ color: 'black' }} />
          </Form.Item>
          <Form.Item
            name="networkCode"
            label="Network Code"
            normalize={(value) => (value || '').trim()}
          >
            <Input style={{ color: 'black' }} />
          </Form.Item>
          <Form.Item
            name="client"
            label="Client"
          >
            <Input style={{ color: 'black' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default WrapperAndDomains;

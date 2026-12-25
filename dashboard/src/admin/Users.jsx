import { useMemo, useState } from 'react';
import { Card, Tabs, Typography, Button, Spin, Alert, Input, FloatButton, Modal, Form, Select, message, List, Tag, Popconfirm, Checkbox, Space } from 'antd';
import { useNavigate } from 'react-router-dom';
import { PlusOutlined, UserAddOutlined, ApartmentOutlined, UserDeleteOutlined, CloseOutlined } from '@ant-design/icons';
import { useGetUsersQuery, useGetProfileQuery, useAddWrapperMappingMutation, useCreateCognitoUserMutation, useDeleteCognitoUserMutation, useLazyGetDomainMappingsQuery, useDeleteWrapperMappingMutation, useAddAccountManagerMappingMutation, useDeleteAccountManagerMappingMutation } from '../store/adminApi';

const { TabPane } = Tabs;
const { Text } = Typography;
const { Option } = Select;

const SHOW_CLIENT_NAME_KEY = 'admin-publishers-show-client-name';
const SHOW_DOMAINS_KEY = 'admin-publishers-show-domains';

const getStoredBool = (key, fallback = true) => {
  try {
    const v = localStorage.getItem(key);
    if (v === null) return fallback;
    return v === 'true';
  } catch {
    return fallback;
  }
};

const setStoredBool = (key, value) => {
  try {
    localStorage.setItem(key, String(value));
  } catch {
    // ignore localStorage errors (e.g. private mode)
  }
};

/** Format list as "A and B" or "A, B and C" */
const formatClientsList = (list) => {
  if (!Array.isArray(list) || list.length === 0) return null;
  const trimmed = list.map((s) => String(s).trim()).filter(Boolean);
  if (trimmed.length === 0) return null;
  if (trimmed.length === 1) return trimmed[0];
  if (trimmed.length === 2) return `${trimmed[0]} and ${trimmed[1]}`;
  const last = trimmed.pop();
  return `${trimmed.join(', ')} and ${last}`;
};

const Users = () => {
  const { data: userData = [], isLoading, isFetching, isError, error } = useGetUsersQuery();
  const { data: profileData } = useGetProfileQuery();
  const [addWrapperMapping, { isLoading: isMapping }] = useAddWrapperMappingMutation();
  const [createCognitoUser, { isLoading: isCreatingUser }] = useCreateCognitoUserMutation();
  const [deleteCognitoUser] = useDeleteCognitoUserMutation();
  const [fetchDomainMappings, { data: domainMappingsData, isFetching: isFetchingMappings }] = useLazyGetDomainMappingsQuery();
  const [deleteWrapperMapping] = useDeleteWrapperMappingMutation();
  const [addAccountManagerMapping, { isLoading: isAddingAccountManager }] = useAddAccountManagerMappingMutation();
  const [deleteAccountManagerMapping] = useDeleteAccountManagerMappingMutation();
  const [hoveredEmail, setHoveredEmail] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [showClientName, setShowClientName] = useState(() => getStoredBool(SHOW_CLIENT_NAME_KEY));
  const [showDomains, setShowDomains] = useState(() => getStoredBool(SHOW_DOMAINS_KEY));
  const [domainMappingSearchTerm, setDomainMappingSearchTerm] = useState('');
  const [isMapUserModalVisible, setIsMapUserModalVisible] = useState(false);
  const [mapModalTab, setMapModalTab] = useState('publishers');
  const [isAddUserModalVisible, setIsAddUserModalVisible] = useState(false);
  const [isRemoveUserModalVisible, setIsRemoveUserModalVisible] = useState(false);
  const [removeMappingTab, setRemoveMappingTab] = useState('publishers');
  const [mapUserForm] = Form.useForm();
  const [accountManagerForm] = Form.useForm();
  const [addUserForm] = Form.useForm();
  const navigate = useNavigate();

  const admins = useMemo(() => userData.filter(user => user.isAdmin), [userData]);
  const publishers = useMemo(() => userData.filter(user => !user.isAdmin), [userData]);

  const filteredAdmins = useMemo(() =>
    admins.filter(user => user.email.toLowerCase().includes(searchTerm.toLowerCase())),
    [admins, searchTerm]
  );

  const filteredPublishers = useMemo(() => {
    if (!searchTerm.trim()) return publishers;
    const term = searchTerm.toLowerCase().trim();
    return publishers.filter((user) => {
      if (user.email?.toLowerCase().includes(term)) return true;
      const clients = user.clients ?? [];
      if (clients.some((c) => String(c).toLowerCase().includes(term))) return true;
      const domains = user.domains ?? user.domainDisplayNames ?? [];
      return domains.some((d) => String(d).toLowerCase().includes(term));
    });
  }, [publishers, searchTerm]);

  const domains = useMemo(() => profileData?.domains || [], [profileData]);

  /** Distinct client names referenced by publishers (for account-manager UI). */
  const publisherClients = useMemo(() => {
    const seen = new Set();
    publishers.forEach((u) => {
      (u.clients ?? []).forEach((c) => {
        const s = String(c).trim();
        if (s) seen.add(s);
      });
    });
    return Array.from(seen).sort((a, b) => a.localeCompare(b));
  }, [publishers]);

  const filteredDomainMappings = useMemo(() => {
    if (!domainMappingsData || !domainMappingSearchTerm) {
      return domainMappingsData;
    }

    const searchLower = domainMappingSearchTerm.toLowerCase();
    const filtered = {};

    Object.entries(domainMappingsData).forEach(([domain, mapping]) => {
      const pubs = mapping.publishers ?? [];
      const managers = mapping.accountManagers ?? [];
      const domainMatches = domain.toLowerCase().includes(searchLower);

      const matchingPubs = pubs.filter(e => e.toLowerCase().includes(searchLower));
      const matchingManagers = managers.filter(e => e.toLowerCase().includes(searchLower));

      if (domainMatches) {
        filtered[domain] = mapping;
      } else if (matchingPubs.length > 0 || matchingManagers.length > 0) {
        filtered[domain] = {
          publishers: matchingPubs.length > 0 ? matchingPubs : pubs,
          accountManagers: matchingManagers.length > 0 ? matchingManagers : managers,
        };
      }
    });

    return filtered;
  }, [domainMappingsData, domainMappingSearchTerm]);

  const showMapUserModal = () => {
    setMapModalTab('publishers');
    accountManagerForm.resetFields();
    setIsMapUserModalVisible(true);
  };

  const showAddUserModal = () => {
    setIsAddUserModalVisible(true);
  };

  const showRemoveUserModal = async () => {
    setRemoveMappingTab('publishers');
    setIsRemoveUserModalVisible(true);
    await fetchDomainMappings();
  };

  const handleRemoveUserCancel = () => {
    setIsRemoveUserModalVisible(false);
    setDomainMappingSearchTerm('');
  };

  const handleMapUserOk = async () => {
    try {
      const values = await mapUserForm.validateFields();
      const mappingDto = {
        email: values.email,
        domainDisplayNames: values.domains,
      };
      await addWrapperMapping(mappingDto).unwrap();
      message.success('User mapped successfully');
      mapUserForm.resetFields();
      setIsMapUserModalVisible(false);
    } catch (info) {
      console.log('Validate Failed:', info);
    }
  };

  const handleAccountManagerOk = async () => {
    try {
      const values = await accountManagerForm.validateFields();
      const scope = values.scopeType ?? 'domains';
      const mappingDto = {
        email: values.adminEmail,
        name: values.accountManagerName,
        ...(scope === 'clients'
          ? { clients: values.accountManagerClients }
          : { domainDisplayNames: values.accountManagerDomains }),
      };
      await addAccountManagerMapping(mappingDto).unwrap();
      message.success('Account manager mapped successfully');
      accountManagerForm.resetFields();
      setIsMapUserModalVisible(false);
    } catch (errorResponse) {
      if (errorResponse?.errorFields) {
        return;
      }
      const errMsg = errorResponse?.data?.message || 'Failed to create account manager mapping';
      message.error(errMsg);
    }
  };

  const handleMapUserCancel = () => {
    accountManagerForm.resetFields();
    setIsMapUserModalVisible(false);
  };

  const handleAddUserCancel = () => {
    addUserForm.resetFields();
    setIsAddUserModalVisible(false);
  };

  const handleAddUserOk = async () => {
    try {
      const values = await addUserForm.validateFields();
      const payload = {
        email: values.email,
        temporaryPassword: values.temporaryPassword,
        sendEmail: values.sendEmail === true,
      };
      await createCognitoUser(payload).unwrap();
      message.success('User created successfully');
      addUserForm.resetFields();
      setIsAddUserModalVisible(false);
    } catch (errorResponse) {
      if (errorResponse?.errorFields) {
        return;
      }
      const errMsg = errorResponse?.data?.message || 'Failed to create user';
      message.error(errMsg);
    }
  };

  const confirmDeleteUser = (email) => {
    Modal.confirm({
      title: `Delete ${email}?`,
      content: 'This action will permanently delete the user',
      okText: 'Delete',
      okType: 'danger',
      cancelText: 'Cancel',
      centered: true,
      onOk: async () => {
        try {
          await deleteCognitoUser(email).unwrap();
          message.success('User deleted successfully');
        } catch (err) {
          const errMsg = err?.data?.message || 'Failed to delete user';
          message.error(errMsg);
        }
      },
    });
  };

  const handleDeleteMapping = async (email, domain) => {
    try {
      const mappingDto = {
        email: email,
        domainDisplayNames: [domain],
      };
      await deleteWrapperMapping(mappingDto).unwrap();
      message.success(`Removed ${email} from ${domain}`);
    } catch (err) {
      const errMsg = err?.data?.message || 'Failed to remove mapping';
      message.error(errMsg);
    }
  };

  const handleDeleteAccountManagerMapping = async (email, domain) => {
    try {
      const mappingDto = {
        email,
        name: '',
        domainDisplayNames: [domain],
      };
      await deleteAccountManagerMapping(mappingDto).unwrap();
      message.success(`Removed account manager ${email} from ${domain}`);
    } catch (err) {
      const errMsg = err?.data?.message || 'Failed to remove account manager mapping';
      message.error(errMsg);
    }
  };

  if (isLoading) {
    return <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '200px' }}><Spin size="large" /></div>;
  }

  if (isError) {
    return <Alert message="Error" description={error.toString()} type="error" showIcon />;
  }

  const renderUserList = (users, options = {}) => {
    const { showClientName: showClient = false, showDomains: showDoms = false } = options;
    return (
    <div style={{ display: 'flex', flexWrap: 'wrap', gap: '16px' }}>
      {users.map(user => {
        const isHovered = hoveredEmail === user.email;
        const clientsList = user.clients ?? [];
        const clientsLabel = formatClientsList(clientsList);
        const domainsList = user.domains ?? user.domainDisplayNames ?? [];
        return (
          <Card
            key={user.email}
            hoverable={!user.isAdmin}
            onMouseEnter={() => !user.isAdmin && setHoveredEmail(user.email)}
            onMouseLeave={() => !user.isAdmin && setHoveredEmail(null)}
            style={{
              transition: 'all 0.2s ease-in-out',
              transform: isHovered && !user.isAdmin ? 'scale(1.05)' : 'scale(1)',
              minHeight: '100px',
              position: 'relative',
            }}
            styles={{
              body: {
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                height: '100%',
                textAlign: 'center',
              },
            }}
          >
            <div style={{ transform: isHovered && !user.isAdmin ? 'translateY(-10px)' : 'translateY(0px)', transition: 'transform 0.2s ease-in-out' }}>
              <Text style={{ fontWeight: 500, color: '#1f1f1f' }}>{user.email}</Text>
              {showClient && clientsLabel && (
                <div><Text type="secondary" style={{ fontSize: 12 }}>{clientsLabel}</Text></div>
              )}
              {showDoms && Array.isArray(domainsList) && domainsList.length > 0 && (
                <div style={{ marginTop: 4 }}>
                  {domainsList.map(d => (
                    <Tag key={d} style={{ margin: 2 }}>{d}</Tag>
                  ))}
                </div>
              )}
            </div>
            {isHovered && !user.isAdmin && (
              <div
                style={{
                  position: 'absolute',
                  bottom: '8px',
                  left: '50%',
                  transform: 'translateX(-50%)',
                  display: 'flex',
                  gap: 8,
                }}
              >
                <Button
                  type="primary"
                  size="small"
                  style={{ fontWeight: 500, fontSize: 12 }}
                  onClick={() => navigate(`/admin/user-management/manage/${user.email}`)}
                >
                  Manage
                </Button>
                <Button
                  danger
                  size="small"
                  style={{ fontWeight: 500, fontSize: 12 }}
                  onClick={(e) => {
                    e.stopPropagation();
                    confirmDeleteUser(user.email);
                  }}
                >
                  Delete
                </Button>
              </div>
            )}
          </Card>
        );
      })}
    </div>
  );
  };

  return (
    <Spin spinning={isFetching} tip="Refreshing users...">
      <Tabs
        defaultActiveKey="2"
        tabBarExtraContent={
          <Space size="middle" wrap>
            <Checkbox
              checked={showClientName}
              onChange={(e) => {
                const v = e.target.checked;
                setShowClientName(v);
                setStoredBool(SHOW_CLIENT_NAME_KEY, v);
              }}
            >
              Show client name
            </Checkbox>
            <Checkbox
              checked={showDomains}
              onChange={(e) => {
                const v = e.target.checked;
                setShowDomains(v);
                setStoredBool(SHOW_DOMAINS_KEY, v);
              }}
            >
              Show domains
            </Checkbox>
            <Input.Search
              placeholder="Search users, domains or clients"
              onChange={e => setSearchTerm(e.target.value)}
              style={{ width: 320 }}
              styles={{ input: { color: 'black' } }}
            />
          </Space>
        }
      >
        <TabPane tab={`Admins (${filteredAdmins.length})`} key="1">
          {renderUserList(filteredAdmins)}
        </TabPane>
        <TabPane tab={`Publishers (${filteredPublishers.length})`} key="2">
          {renderUserList(filteredPublishers, { showClientName, showDomains })}
        </TabPane>
      </Tabs>
      <FloatButton.Group
        trigger="click"
        type="primary"
        style={{ right: 24 }}
        icon={<PlusOutlined />}
      >
        <FloatButton tooltip="Add a new user" icon={<UserAddOutlined />} onClick={showAddUserModal} />
        <FloatButton tooltip="Map user to domain" icon={<ApartmentOutlined />} onClick={showMapUserModal} />
        <FloatButton tooltip="Remove user from domain" icon={<UserDeleteOutlined />} onClick={showRemoveUserModal} />
      </FloatButton.Group>
      <Modal
        title="Map to domain"
        open={isMapUserModalVisible}
        onCancel={handleMapUserCancel}
        footer={
          mapModalTab === 'publishers' ? (
            <>
              <Button key="cancel" onClick={handleMapUserCancel}>
                Cancel
              </Button>
              <Button key="ok" type="primary" loading={isMapping} onClick={handleMapUserOk}>
                OK
              </Button>
            </>
          ) : (
            <>
              <Button key="cancel" onClick={handleMapUserCancel}>
                Cancel
              </Button>
              <Button key="ok" type="primary" loading={isAddingAccountManager} onClick={handleAccountManagerOk}>
                OK
              </Button>
            </>
          )
        }
        width={520}
      >
        <Tabs
          activeKey={mapModalTab}
          onChange={setMapModalTab}
          items={[
            {
              key: 'publishers',
              label: 'Map publishers',
              children: (
                <Form form={mapUserForm} layout="vertical" name="map_user_form">
                  <Form.Item
                    name="email"
                    label="Email"
                    rules={[{ required: true, message: 'Please select an email!' }]}
                  >
                    <Select
                      placeholder="Select a user email"
                      options={publishers.map((user) => ({
                        label: user.email,
                        value: user.email,
                      }))}
                      showSearch
                      optionFilterProp="label"
                      filterOption={(input, option) =>
                        String(option?.label ?? '')
                          .toLowerCase()
                          .includes(input.trim().toLowerCase())
                      }
                    />
                  </Form.Item>
                  <Form.Item
                    name="domains"
                    label="Domains"
                    rules={[{ required: true, message: 'Please select at least one domain!' }]}
                  >
                    <Select mode="multiple" placeholder="Select one or more domains">
                      {domains.map(domain => (
                        <Option key={domain} value={domain}>{domain}</Option>
                      ))}
                    </Select>
                  </Form.Item>
                </Form>
              ),
            },
            {
              key: 'admins',
              label: 'Map admins',
              children: (
                <div>
                  <Form form={accountManagerForm} layout="vertical" name="account_manager_form">
                    <Form.Item
                      name="adminEmail"
                      label="Admin email"
                      rules={[{ required: true, message: 'Please select an admin!' }]}
                    >
                      <Select
                        allowClear
                        placeholder="Select an admin"
                        showSearch
                        optionFilterProp="children"
                      >
                        {admins.map(user => (
                          <Option key={user.email} value={user.email}>{user.email}</Option>
                        ))}
                      </Select>
                    </Form.Item>
                    <Form.Item
                      name="accountManagerName"
                      label="Account manager name"
                      rules={[{ required: true, message: 'Please enter a name!' }]}
                    >
                      <Input
                        allowClear
                        placeholder="Enter display name"
                        style={{ color: 'black' }}
                      />
                    </Form.Item>
                    <Form.Item
                      name="scopeType"
                      label="Assign to"
                      initialValue="clients"
                    >
                      <Select
                        placeholder="Choose Domains or Client"
                        onChange={(value) => {
                          if (value === 'domains') {
                            accountManagerForm.setFieldsValue({ accountManagerClients: undefined });
                          } else {
                            accountManagerForm.setFieldsValue({ accountManagerDomains: undefined });
                          }
                        }}
                      >
                        <Option value="domains">Domains</Option>
                        <Option value="clients">Client</Option>
                      </Select>
                    </Form.Item>
                    <Form.Item noStyle shouldUpdate={(prev, cur) => prev.scopeType !== cur.scopeType}>
                      {({ getFieldValue }) => {
                        const scope = getFieldValue('scopeType') ?? 'domains';
                        if (scope === 'clients') {
                          return (
                            <Form.Item
                              name="accountManagerClients"
                              label="Clients"
                              rules={[{ required: true, message: 'Please select at least one client!' }]}
                            >
                              <Select
                                mode="multiple"
                                allowClear
                                placeholder={
                                  publisherClients.length
                                    ? 'Select one or more clients'
                                    : 'No clients found on publishers'
                                }
                                showSearch
                                optionFilterProp="children"
                                disabled={publisherClients.length === 0}
                              >
                                {publisherClients.map((client) => (
                                  <Option key={client} value={client}>{client}</Option>
                                ))}
                              </Select>
                            </Form.Item>
                          );
                        }
                        return (
                          <Form.Item
                            name="accountManagerDomains"
                            label="Domains"
                            rules={[{ required: true, message: 'Please select at least one domain!' }]}
                          >
                            <Select
                              mode="multiple"
                              allowClear
                              placeholder="Select one or more domains"
                              showSearch
                              optionFilterProp="children"
                            >
                              {domains.map(domain => (
                                <Option key={domain} value={domain}>{domain}</Option>
                              ))}
                            </Select>
                          </Form.Item>
                        );
                      }}
                    </Form.Item>
                  </Form>
                </div>
              ),
            },
          ]}
        />
      </Modal>
      <Modal
        title="Add a New User"
        open={isAddUserModalVisible}
        onOk={handleAddUserOk}
        onCancel={handleAddUserCancel}
        confirmLoading={isCreatingUser}
      >
        <Form form={addUserForm} layout="vertical" name="add_user_form" preserve={false}>
          <Form.Item
            name="email"
            label="Email"
            rules={[
              { required: true, message: 'Please enter an email address' },
              { type: 'email', message: 'Please enter a valid email' },
            ]}
          >
            <Input placeholder="publisher@example.com" style={{ color: 'black' }} />
          </Form.Item>
          <Form.Item
            name="temporaryPassword"
            label="Password"
            rules={[
              { required: true, message: 'Please enter a temporary password' },
              { min: 8, message: 'Password should be at least 8 characters' },
              {
                pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^\w\s]).{8,}$/,
                message: 'Must include a uppercase, lowercase, number and a special character',
              },
            ]}
          >
            <Input.Password placeholder="password" style={{ color: 'black' }} />
          </Form.Item>
          <Form.Item name="sendEmail" valuePropName="checked" initialValue={false}>
            <Checkbox>Send welcome email</Checkbox>
          </Form.Item>
        </Form>
      </Modal>
      <Modal
        title="Remove User from Domain"
        open={isRemoveUserModalVisible}
        onCancel={handleRemoveUserCancel}
        footer={null}
        width={800}
      >
        <Input.Search
          placeholder="Search by domain or email"
          onChange={(e) => setDomainMappingSearchTerm(e.target.value)}
          value={domainMappingSearchTerm}
          style={{ marginBottom: 16 }}
          styles={{ input: { color: 'black' } }}
          allowClear
        />
        <Spin spinning={isFetchingMappings}>
          <Tabs
            activeKey={removeMappingTab}
            onChange={setRemoveMappingTab}
            items={[
              {
                key: 'publishers',
                label: 'Publishers',
                children: (() => {
                  const entries = filteredDomainMappings
                    ? Object.entries(filteredDomainMappings)
                        .filter(([, m]) => (m.publishers ?? []).length > 0)
                    : [];
                  if (entries.length === 0) {
                    return (
                      <Text type="secondary">
                        {domainMappingSearchTerm ? 'No results found.' : 'No publisher mappings found.'}
                      </Text>
                    );
                  }
                  return (
                    <List
                      dataSource={entries}
                      renderItem={([domain, mapping]) => (
                        <List.Item key={domain}>
                          <div style={{ width: '100%' }}>
                            <Typography.Title level={5} style={{ marginBottom: 8 }}>
                              {domain}
                            </Typography.Title>
                            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                              {mapping.publishers.map((email) => (
                                <Popconfirm
                                  key={email}
                                  title={`Remove ${email} from ${domain}?`}
                                  description="This will remove the publisher's access to this domain."
                                  onConfirm={() => handleDeleteMapping(email, domain)}
                                  okText="Remove"
                                  cancelText="Cancel"
                                  okButtonProps={{ danger: true }}
                                >
                                  <Tag
                                    color="blue"
                                    style={{
                                      fontSize: '13px',
                                      padding: '4px 12px',
                                      cursor: 'pointer',
                                      display: 'flex',
                                      alignItems: 'center',
                                      gap: '6px',
                                    }}
                                  >
                                    {email}
                                    <CloseOutlined style={{ fontSize: '10px' }} />
                                  </Tag>
                                </Popconfirm>
                              ))}
                            </div>
                          </div>
                        </List.Item>
                      )}
                    />
                  );
                })(),
              },
              {
                key: 'accountManagers',
                label: 'Account Managers',
                children: (() => {
                  const entries = filteredDomainMappings
                    ? Object.entries(filteredDomainMappings)
                        .filter(([, m]) => (m.accountManagers ?? []).length > 0)
                    : [];
                  if (entries.length === 0) {
                    return (
                      <Text type="secondary">
                        {domainMappingSearchTerm ? 'No results found.' : 'No account manager mappings found.'}
                      </Text>
                    );
                  }
                  return (
                    <List
                      dataSource={entries}
                      renderItem={([domain, mapping]) => (
                        <List.Item key={domain}>
                          <div style={{ width: '100%' }}>
                            <Typography.Title level={5} style={{ marginBottom: 8 }}>
                              {domain}
                            </Typography.Title>
                            <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
                              {mapping.accountManagers.map((email) => (
                                <Popconfirm
                                  key={email}
                                  title={`Remove account manager ${email} from ${domain}?`}
                                  onConfirm={() => handleDeleteAccountManagerMapping(email, domain)}
                                  okText="Remove"
                                  cancelText="Cancel"
                                  okButtonProps={{ danger: true }}
                                >
                                  <Tag
                                    color="green"
                                    style={{
                                      fontSize: '13px',
                                      padding: '4px 12px',
                                      cursor: 'pointer',
                                      display: 'flex',
                                      alignItems: 'center',
                                      gap: '6px',
                                    }}
                                  >
                                    {email}
                                    <CloseOutlined style={{ fontSize: '10px' }} />
                                  </Tag>
                                </Popconfirm>
                              ))}
                            </div>
                          </div>
                        </List.Item>
                      )}
                    />
                  );
                })(),
              },
            ]}
          />
        </Spin>
      </Modal>
    </Spin>
  );
};

export default Users;

import { Drawer, List, Button, Empty, Popconfirm, Typography, Spin } from 'antd';
import { DeleteOutlined, PlayCircleOutlined } from '@ant-design/icons';
import {
  useGetReportConfigurationsQuery,
  useDeleteReportConfigurationMutation,
} from '../../store/reportConfigApi';
import { useApiEmail } from '../../hooks/useApiEmail';

const { Text } = Typography;

const SavedConfigsDrawer = ({ open, onClose, onLoad }) => {
  const apiEmail = useApiEmail();
  const { data: configs = [], isLoading } = useGetReportConfigurationsQuery(apiEmail, {
    skip: !open,
  });
  const [deleteConfig, { isLoading: isDeleting }] = useDeleteReportConfigurationMutation();

  const handleDelete = async (id) => {
    await deleteConfig(id);
  };

  const handleLoad = (config) => {
    try {
      const params = JSON.parse(config.queryParamsJson);
      onLoad({ ...params, dateRange: config.dateRange });
      onClose();
    } catch {
      // If JSON is malformed, do nothing
    }
  };

  return (
    <Drawer
      title="Saved Configurations"
      placement="right"
      width={400}
      onClose={onClose}
      open={open}
    >
      {isLoading ? (
        <div style={{ textAlign: 'center', padding: 48 }}>
          <Spin />
        </div>
      ) : configs.length === 0 ? (
        <Empty
          description="No saved configurations"
          style={{ marginTop: 64 }}
        />
      ) : (
        <List
          dataSource={configs}
          renderItem={(config) => (
            <List.Item
              actions={[
                <Button
                  key="load"
                  type="link"
                  icon={<PlayCircleOutlined />}
                  onClick={() => handleLoad(config)}
                >
                  Load
                </Button>,
                <Popconfirm
                  key="delete"
                  title="Delete this configuration?"
                  onConfirm={() => handleDelete(config.id)}
                  okText="Delete"
                  cancelText="Cancel"
                >
                  <Button
                    type="link"
                    danger
                    icon={<DeleteOutlined />}
                    loading={isDeleting}
                  />
                </Popconfirm>,
              ]}
            >
              <List.Item.Meta
                title={<Text strong>{config.name}</Text>}
                description={
                  config.createdAt && (
                    <Text type="secondary" style={{ fontSize: 11 }}>
                      Created on {new Date(config.createdAt).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' })}{' '}
                      {new Date(config.createdAt).toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' })}
                    </Text>
                  )
                }
              />
            </List.Item>
          )}
        />
      )}
    </Drawer>
  );
};

export default SavedConfigsDrawer;

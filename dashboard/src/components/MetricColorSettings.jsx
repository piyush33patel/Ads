import { useState, useEffect } from 'react';
import { Modal, InputNumber, Button, ColorPicker, Typography, Divider, Space } from 'antd';
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons';
import { METRIC_GROUPS, DEFAULT_COLOR_CONFIG } from '../constants/colorConfig';

const { Title, Text } = Typography;

const MetricColorSettings = ({ open, onClose, config, onSave }) => {
  const [localConfig, setLocalConfig] = useState({});

  useEffect(() => {
    if (open) {
      setLocalConfig(JSON.parse(JSON.stringify(config)));
    }
  }, [open]);

  const handleAddRange = (metricKey) => {
    setLocalConfig(prev => ({
      ...prev,
      [metricKey]: [...(prev[metricKey] || []), { min: 0, max: 100, color: '#1677ff' }],
    }));
  };

  const handleRemoveRange = (metricKey, index) => {
    setLocalConfig(prev => ({
      ...prev,
      [metricKey]: prev[metricKey].filter((_, i) => i !== index),
    }));
  };

  const handleRangeChange = (metricKey, index, field, value) => {
    setLocalConfig(prev => ({
      ...prev,
      [metricKey]: prev[metricKey].map((range, i) =>
        i === index ? { ...range, [field]: value } : range
      ),
    }));
  };

  const handleSave = () => {
    onSave(localConfig);
    onClose();
  };

  const handleReset = () => {
    setLocalConfig(JSON.parse(JSON.stringify(DEFAULT_COLOR_CONFIG)));
  };

  return (
    <Modal
      title="Metric Color Settings"
      open={open}
      onCancel={onClose}
      width={620}
      footer={
        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
          <Button onClick={handleReset}>Reset to Defaults</Button>
          <Space>
            <Button onClick={onClose}>Cancel</Button>
            <Button type="primary" onClick={handleSave}>Save</Button>
          </Space>
        </div>
      }
    >
      {METRIC_GROUPS.map((group, gi) => (
        <div key={group.label}>
          {gi > 0 && <Divider />}
          <Title level={5} style={{ marginBottom: 16 }}>{group.label}</Title>
          {group.metrics.map(metric => (
            <div key={metric.key} style={{ marginBottom: 20 }}>
              <Text strong style={{ display: 'block', marginBottom: 8, fontSize: 13 }}>{metric.label}</Text>
              {(localConfig[metric.key] || []).map((range, ri) => (
                <div key={ri} style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
                  <InputNumber
                    size="small"
                    value={range.min}
                    onChange={(v) => handleRangeChange(metric.key, ri, 'min', v ?? 0)}
                    style={{ width: 100 }}
                    placeholder="Min"
                  />
                  <Text type="secondary" style={{ fontSize: 12 }}>to</Text>
                  <InputNumber
                    size="small"
                    value={range.max}
                    onChange={(v) => handleRangeChange(metric.key, ri, 'max', v ?? 0)}
                    style={{ width: 100 }}
                    placeholder="Max"
                  />
                  <ColorPicker
                    size="small"
                    value={range.color}
                    format="hex"
                    disabledAlpha
                    onChange={(_, hex) => handleRangeChange(metric.key, ri, 'color', hex)}
                  />
                  <Button
                    type="text"
                    danger
                    size="small"
                    icon={<DeleteOutlined />}
                    onClick={() => handleRemoveRange(metric.key, ri)}
                  />
                </div>
              ))}
              <Button
                type="dashed"
                size="small"
                icon={<PlusOutlined />}
                onClick={() => handleAddRange(metric.key)}
              >
                Add Range
              </Button>
            </div>
          ))}
        </div>
      ))}
    </Modal>
  );
};

export default MetricColorSettings;

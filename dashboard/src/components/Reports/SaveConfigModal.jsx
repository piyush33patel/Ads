import { useState } from 'react';
import { Modal, Input, message } from 'antd';
import { useCreateReportConfigurationMutation } from '../../store/reportConfigApi';
import { useApiEmail } from '../../hooks/useApiEmail';

const SaveConfigModal = ({
  open,
  onCancel,
  dateRangeRef,
  filterRef,
  checkedReports,
  checkedDimensions,
  checkedMetrics,
}) => {
  const [configName, setConfigName] = useState('');
  const apiEmail = useApiEmail();
  const [createConfig, { isLoading: isSaving }] = useCreateReportConfigurationMutation();

  const handleSaveConfig = async () => {
    if (!configName.trim()) {
      message.error('Please enter a name for this configuration');
      return;
    }

    const dateRange = dateRangeRef.current?.getDateRange?.();
    if (!dateRange) return;

    const filters = (filterRef.current?.getFilters?.() || []).map(
      ({ dimension, operator, values }) => ({ dimension, operator, values })
    );

    const queryParams = {
      reports: checkedReports,
      dateFrom: dateRange?.dateFrom?.format('YYYY-MM-DD') || '',
      dateTo: dateRange?.dateTo?.format('YYYY-MM-DD') || '',
      dimensions: checkedDimensions,
      metrics: checkedMetrics,
      filters,
    };

    try {
      await createConfig({
        email: apiEmail,
        name: configName.trim(),
        dateRange: dateRange?.preset || '',
        queryParamsJson: JSON.stringify(queryParams),
      }).unwrap();
      message.success('Configuration saved');
      setConfigName('');
      onCancel();
    } catch {
      message.error('Failed to save configuration');
    }
  };

  const handleClose = () => {
    setConfigName('');
    onCancel();
  };

  return (
    <Modal
      title="Save Report Configuration"
      open={open}
      onOk={handleSaveConfig}
      onCancel={handleClose}
      okText="Save"
      confirmLoading={isSaving}
    >
      <Input
        placeholder="Configuration name"
        value={configName}
        onChange={(e) => setConfigName(e.target.value)}
        onPressEnter={handleSaveConfig}
        autoFocus
      />
    </Modal>
  );
};

export default SaveConfigModal;

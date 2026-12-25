import { useState, useEffect, useMemo } from 'react';
import { Checkbox, Typography, Card, theme } from 'antd';
import { DEEP_BLUE } from '../../theme';

const { Text } = Typography;

const CheckboxList = ({
  options,
  defaultChecked = [],
  onCheckedChange,
  maxHeight = 413,
  title = 'Options',
  disabledValues = [],
  showSelectAll = false,
  width = 280
}) => {
  const [checkedValues, setCheckedValues] = useState(
    defaultChecked.filter(value => !disabledValues.includes(value))
  );

  const { token } = theme.useToken();

  // Compute options with disabled flag merged in
  const renderedOptions = useMemo(() => {
    return options.map(opt => ({
      ...opt,
      disabled: opt.disabled || disabledValues.includes(opt.value)
    }));
  }, [options, disabledValues]);

  // Get available (non-disabled) options for select all functionality
  const availableOptions = useMemo(() => {
    return renderedOptions.filter(opt => !opt.disabled);
  }, [renderedOptions]);

  // Check if all available options are selected
  const allSelected = useMemo(() => {
    return availableOptions.length > 0 && availableOptions.every(opt => checkedValues.includes(opt.value));
  }, [availableOptions, checkedValues]);

  // Check if some (but not all) available options are selected
  const someSelected = useMemo(() => {
    return availableOptions.some(opt => checkedValues.includes(opt.value)) && !allSelected;
  }, [availableOptions, checkedValues, allSelected]);

  // Emit count & checked values on change
  useEffect(() => {
    if (onCheckedChange) onCheckedChange(checkedValues, checkedValues.length);
  }, [checkedValues, onCheckedChange]);

  // Remove any values that have become disabled from the checked list when the
  // disabledValues prop changes.
  useEffect(() => {
    if (!disabledValues || disabledValues.length === 0) return;

    setCheckedValues(prev => {
      const filtered = prev.filter(val => !disabledValues.includes(val));
      if (filtered.length === prev.length) {
        return prev;
      }
      return filtered;
    });
  }, [disabledValues]);

  const handleChange = list => {
    setCheckedValues(list); 
  };

  // Handle select all checkbox
  const handleSelectAll = (checked) => {
    if (checked) {
      const allAvailableValues = availableOptions.map(opt => opt.value);
      setCheckedValues(allAvailableValues);
    } else {
      setCheckedValues([]);
    }
  };

  return (
    <Card
      size="medium"
      title={title}
      className="report-checklist-card"
      style={{
        flex: `0 0 ${width}px`,
        width,
        minWidth: width,
        maxWidth: width,
        borderRadius: 12,
        background: '#fff',
        border: '1px solid #e6e9ee',
        boxShadow: '0 1px 4px rgba(11, 28, 63, 0.05)',
      }}
      styles={{
        header: {
          color: DEEP_BLUE,
          fontWeight: 700,
          fontSize: 16,
          borderBottom: '1px solid #eef1f5',
          minHeight: 52,
        },
        body: { padding: '12px 6px 12px 16px' },
      }}
    >
      {showSelectAll && availableOptions.length > 0 && (
        <div style={{ padding: '4px 8px 12px', borderBottom: `1px solid ${token.colorBorder}`, marginBottom: 8 }}>
          <Checkbox
            checked={allSelected}
            indeterminate={someSelected}
            onChange={(e) => handleSelectAll(e.target.checked)}
          >
            <Text strong>Select All</Text>
          </Checkbox>
        </div>
      )}
      <div
        className="report-checklist-scroll"
        style={{
          maxHeight,
          overflowY: 'scroll',
          paddingRight: 8,
        }}
      >
        <Checkbox.Group
          options={renderedOptions}
          value={checkedValues}
          onChange={handleChange}
          style={{ display: 'flex', flexDirection: 'column', gap: 2 }}
        />
      </div>
      <style>
        {`
          .report-checklist-card .ant-checkbox-group .ant-checkbox-wrapper {
            margin: 0;
            padding: 7px 8px;
            border-radius: 8px;
            transition: background 0.15s ease;
          }
          .report-checklist-card .ant-checkbox-group .ant-checkbox-wrapper:hover {
            background: #f3f6fa;
          }
          .report-checklist-card .ant-checkbox-group .ant-checkbox-wrapper-checked {
            background: #eaf7fb;
          }
          .report-checklist-card .ant-checkbox-group .ant-checkbox-wrapper-disabled:hover {
            background: transparent;
          }
          .report-checklist-scroll::-webkit-scrollbar {
            width: 8px;
          }
          .report-checklist-scroll::-webkit-scrollbar-thumb {
            background: #cbd2db;
            border-radius: 4px;
          }
          .report-checklist-scroll::-webkit-scrollbar-thumb:hover {
            background: #aeb7c2;
          }
          .report-checklist-scroll {
            scrollbar-gutter: stable;
          }
        `}
      </style>
    </Card>
  );
};

export default CheckboxList;
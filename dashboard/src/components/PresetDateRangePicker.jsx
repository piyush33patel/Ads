import { useState, forwardRef, useImperativeHandle, useEffect } from 'react';
import { Row, Col, Select, DatePicker, Tooltip } from 'antd';
import dayjs from 'dayjs';

const { RangePicker } = DatePicker;

const CUSTOM_RANGE_VALUE = 'custom';

// Preset options
export const presetOptions = [
  { label: 'Today', value: 'today' },
  { label: 'Yesterday', value: 'yesterday' },
  { label: 'Last 7 days', value: 'last_7_days' },
  { label: 'Last 14 days', value: 'last_14_days' },
  { label: 'Last 30 days', value: 'last_30_days' },
  { label: 'Month to Date', value: 'month_to_date' },
  { label: 'Last Month', value: 'last_month' },
  { label: 'Year to Date', value: 'year_to_date' },
  { label: 'Custom Date Range', value: CUSTOM_RANGE_VALUE },
];

// Helper to compute date range for a given preset
const computeRange = (preset) => {
  const today = dayjs();
  const yesterday = today.subtract(1, 'day');

  switch (preset) {
    case 'today':
      return [today.startOf('day'), today.endOf('day')];
    case 'yesterday':
      return [yesterday.startOf('day'), yesterday.endOf('day')];
    case 'last_7_days':
      return [today.subtract(7, 'day').startOf('day'), yesterday.endOf('day')];
    case 'last_14_days':
      return [today.subtract(14, 'day').startOf('day'), yesterday.endOf('day')];
    case 'last_30_days':
      return [today.subtract(29, 'day').startOf('day'), today.endOf('day')];
    case 'month_to_date':
      return [today.startOf('month'), yesterday.endOf('day')];
    case 'last_month': {
      const start = today.subtract(1, 'month').startOf('month');
      return [start, start.endOf('month')];
    }
    case 'year_to_date':
      return [today.startOf('year'), yesterday.endOf('day')];
    default:
      return [today.startOf('day'), today.endOf('day')];
  }
};

// maxRangeDays caps the selectable span (inclusive): hides presets that exceed it and
// disables out-of-range dates while picking a custom range. getDateRange() is exposed via ref.
const PresetDateRangePicker = forwardRef(({
  onDateRangeChange,
  allowedPresets,
  showDatePicker = true,
  defaultPreset = 'last_7_days',
  initialRange,
  initialPreset,
  maxRangeDays,
}, ref) => {
  // A preset fits when its inclusive span is within the cap. Custom range is always kept
  // (it is constrained separately via disabledDate).
  const withinMaxRange = (option) => {
    if (!maxRangeDays || option.value === CUSTOM_RANGE_VALUE) return true;
    const [start, end] = computeRange(option.value);
    return end.diff(start, 'day') < maxRangeDays;
  };

  // Filter preset options based on allowedPresets prop and the max range cap
  const filteredPresetOptions = (allowedPresets
    ? presetOptions.filter(option => allowedPresets.includes(option.value))
    : presetOptions
  ).filter(withinMaxRange);

  // Ensure default preset is valid for the allowed presets
  const validDefaultPreset = allowedPresets 
    ? (allowedPresets.includes(defaultPreset) ? defaultPreset : allowedPresets[0])
    : defaultPreset;

  const hasInitialRange = Array.isArray(initialRange) && initialRange.length === 2;

  const resolvedInitialPreset = initialPreset && initialPreset !== CUSTOM_RANGE_VALUE
    ? initialPreset
    : (hasInitialRange ? CUSTOM_RANGE_VALUE : validDefaultPreset);

  const [preset, setPreset] = useState(resolvedInitialPreset);
  const [range, setRange] = useState(() => {
    if (resolvedInitialPreset !== CUSTOM_RANGE_VALUE) {
      return computeRange(resolvedInitialPreset);
    }
    if (hasInitialRange) {
      return [dayjs(initialRange[0]), dayjs(initialRange[1])];
    }
    return computeRange(validDefaultPreset);
  });

  // Expose imperative API
  useImperativeHandle(ref, () => ({
    getDateRange: () => ({ dateFrom: range[0], dateTo: range[1], preset }),
  }), [range, preset]);

  // Notify parent when range changes
  useEffect(() => {
    if (onDateRangeChange) {
      onDateRangeChange(range[0], range[1]);
    }
  }, [range, onDateRangeChange]);

  const isCustomRange = preset === CUSTOM_RANGE_VALUE;

  const handlePresetChange = (value) => {
    setPreset(value);
    if (value !== CUSTOM_RANGE_VALUE) {
      setRange(computeRange(value));
    }
  };

  const handleRangeChange = (values) => {
    if (values && values.length === 2) {
      setRange(values);
    }
  };

  // While picking a custom range, disable dates that would push the span past the cap.
  // `from` is the first-picked endpoint; a diff of maxRangeDays days = maxRangeDays + 1
  // inclusive days, so we stop one short to keep the inclusive span at maxRangeDays.
  const disabledDate = maxRangeDays
    ? (current, { from }) => {
        if (!current || !from) return false;
        return Math.abs(current.diff(from, 'day')) >= maxRangeDays;
      }
    : undefined;

  return (
    <Row gutter={16} align="middle">
      <Col>
        <Select
          style={{ width: 220 }}
          options={filteredPresetOptions}
          value={preset}
          onChange={handlePresetChange}
          placeholder="Custom range"
        />
      </Col>
      {showDatePicker && (
        <Col>
          <Tooltip
            title={
              !isCustomRange
                ? 'Select "Custom Date Range" from the dropdown to pick dates'
                : (maxRangeDays ? `Maximum range is ${maxRangeDays} days` : '')
            }
          >
            <span>
              <RangePicker
                style={{ width: 250 }}
                value={range}
                onChange={handleRangeChange}
                allowClear={false}
                format="MM/DD/YYYY"
                disabled={!isCustomRange}
                disabledDate={disabledDate}
              />
            </span>
          </Tooltip>
        </Col>
      )}
    </Row>
  );
});

export default PresetDateRangePicker; 
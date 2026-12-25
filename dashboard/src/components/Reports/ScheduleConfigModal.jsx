import { useState } from 'react';
import { Modal, Input, Select, TimePicker, Alert, message } from 'antd';
import { useCreateReportScheduleMutation, useGetReportSchedulesQuery } from '../../store/reportScheduleApi';
import { useApiEmail } from '../../hooks/useApiEmail';
import {
  MAX_SCHEDULES_PER_USER,
  MAX_SCHEDULE_RECIPIENTS,
  ALLOWED_SCHEDULE_DATE_RANGES,
  HIGH_CARDINALITY_DIMENSIONS,
  HEAVY_SCHEDULE_DIMENSION_COUNT,
} from '../../constants/reports';

const ALLOWED_DATE_RANGE_VALUES = ALLOWED_SCHEDULE_DATE_RANGES.map((r) => r.value);

// A config is "heavy" if it has many dimensions, or a high-cardinality dimension (e.g. Country)
// combined with any other dimension — both can blow up the row count / report size.
const isHeavyConfig = (dimensions = []) =>
  dimensions.length >= HEAVY_SCHEDULE_DIMENSION_COUNT
  || (dimensions.length > 1 && dimensions.some((d) => HIGH_CARDINALITY_DIMENSIONS.includes(d)));

// normalize presets by lowercasing and swapping '-' for '_'
const isAllowedDateRange = (preset) =>
  ALLOWED_DATE_RANGE_VALUES.includes(String(preset || '').trim().toLowerCase().replace(/-/g, '_'));

const getLocalTimeZone = () => {
  try {
    return Intl.DateTimeFormat().resolvedOptions().timeZone || 'UTC';
  } catch {
    return 'UTC';
  }
};

const ScheduleConfigModal = ({ open, onCancel, dateRangeRef, filterRef, checkedReports, checkedDimensions, checkedMetrics }) => {
  const [scheduleName, setScheduleName] = useState('');
  const [scheduleTime, setScheduleTime] = useState(null);
  const [occurrence, setOccurrence] = useState('daily');
  const [selectedDays, setSelectedDays] = useState([]);
  const [emails, setEmails] = useState([]);
  const apiEmail = useApiEmail();
  const [createSchedule, { isLoading: isScheduling }] = useCreateReportScheduleMutation();
  const { data: existingSchedules } = useGetReportSchedulesQuery(apiEmail, { skip: !open });

  const scheduleCount = existingSchedules?.length ?? 0;
  const limitReached = scheduleCount >= MAX_SCHEDULES_PER_USER;
  const heavyConfig = isHeavyConfig(checkedDimensions);

  const resetForm = () => {
    setScheduleName('');
    setScheduleTime(null);
    setOccurrence('daily');
    setSelectedDays([]);
    setEmails([]);
  };

  const handleEmailsChange = (values) => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const validValues = [];
    for (const val of values) {
      const trimmed = val.trim();
      if (emailRegex.test(trimmed)) {
        validValues.push(trimmed);
      } else {
        message.error(`"${trimmed}" is not a valid email address`);
      }
    }
    if (validValues.length > MAX_SCHEDULE_RECIPIENTS) {
      message.error(`A maximum of ${MAX_SCHEDULE_RECIPIENTS} recipient emails are allowed`);
      setEmails(validValues.slice(0, MAX_SCHEDULE_RECIPIENTS));
      return;
    }
    setEmails(validValues);
  };

  const handleSchedule = async () => {
    if (limitReached) {
      message.error(
        `You can create a maximum of ${MAX_SCHEDULES_PER_USER} scheduled reports. `
        + 'Please delete an existing schedule before adding a new one.');
      return;
    }
    if (!scheduleName.trim()) {
      message.error('Please enter a name for this schedule');
      return;
    }
    if (!scheduleTime) {
      message.error('Please select a schedule time');
      return;
    }

    const minutes = scheduleTime.minute();
    if (minutes !== 0 && minutes !== 30) {
      message.error('Please select a time with a 30-minute interval (e.g., 10:00 or 10:30)');
      return;
    }

    if (['weekly', 'biweekly'].includes(occurrence) && !selectedDays.length) {
      message.error(`Please select at least one day for the ${occurrence} schedule`);
      return;
    }

    if (!emails.length) {
      message.error('Please enter at least one recipient email address');
      return;
    }

    if (emails.length > MAX_SCHEDULE_RECIPIENTS) {
      message.error(`A maximum of ${MAX_SCHEDULE_RECIPIENTS} recipient emails are allowed`);
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const invalidEmails = emails.filter(email => !emailRegex.test(email.trim()));
    if (invalidEmails.length > 0) {
      message.error(`Invalid email format: ${invalidEmails.join(', ')}`);
      return;
    }

    const dateRange = dateRangeRef.current?.getDateRange?.();
    if (!dateRange) return;

    if (!isAllowedDateRange(dateRange?.preset)) {
      message.error('This date range is not supported for scheduled reports. Please change the date range.');
      return;
    }

    const filters = (filterRef.current?.getFilters?.() || [])
      .map(({ dimension, operator, values }) => {
        if (['isAnyOf', 'isNoneOf'].includes(operator)) {
          return { dimension, operator, values };
        }
        if (['contains', 'doesNotContains'].includes(operator)) {
          return { dimension, operator, pattern: values };
        }
        return null;
      })
      .filter(Boolean);

    const queryParams = {
      reports: checkedReports,
      dimensions: checkedDimensions,
      metrics: checkedMetrics,
      dateRange: dateRange?.preset || '',
      dateFrom: dateRange?.dateFrom?.format('YYYY-MM-DD') || '',
      dateTo: dateRange?.dateTo?.format('YYYY-MM-DD') || '',
      filters,
    };

    try {
      await createSchedule({
        email: apiEmail,
        name: scheduleName.trim(),
        occurrence,
        selectedDays: ['weekly', 'biweekly'].includes(occurrence) ? selectedDays : [],
        scheduleTime: scheduleTime.format('HH:mm'),
        emails: emails.map(email => email.trim()),
        timeZone: getLocalTimeZone(),
        queryParamsJson: JSON.stringify(queryParams),
        dateRange: dateRange?.preset || '',
      }).unwrap();
      message.success('Schedule created successfully!');
      resetForm();
      onCancel();
    } catch {
      message.error('Failed to create schedule');
    }
  };

  const handleClose = () => {
    resetForm();
    onCancel();
  };

  return (
    <Modal
      title="Schedule Report Configuration"
      open={open}
      onOk={handleSchedule}
      onCancel={handleClose}
      okText="Schedule"
      cancelText="Cancel"
      confirmLoading={isScheduling}
      okButtonProps={{ disabled: limitReached }}
      width={520}
    >
      <div style={{ display: 'flex', flexDirection: 'column', gap: 16, marginTop: 16 }}>
        {limitReached && (
          <Alert
            type="warning"
            showIcon
            style={{ fontSize: 12, padding: 10 }}
            message={<span style={{ fontSize: 12 }}>{`You have reached the maximum of ${MAX_SCHEDULES_PER_USER} scheduled reports.`}</span>}
            description="Please delete an existing schedule before adding a new one."
          />
        )}
        {heavyConfig && (
          <Alert
            type="warning"
            showIcon
            style={{ fontSize: 12, padding: 10 }}
            message={<span style={{ fontSize: 12 }}>This report configuration may be too large to deliver by email.</span>}
            description="Selecting many dimensions (or a high-cardinality dimension like Country together with others) can produce a very large report. If it can't be emailed, recipients will be notified to run it from the dashboard instead."
          />
        )}
        <div>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>Schedule Name:</div>
          <Input
            placeholder="Schedule name (e.g. Weekly Monday Run)"
            value={scheduleName}
            onChange={(e) => setScheduleName(e.target.value)}
            onPressEnter={handleSchedule}
            autoFocus
          />
        </div>
        <div>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>Occurrence:</div>
          <Select
            value={occurrence}
            onChange={(value) => {
              setOccurrence(value);
              setSelectedDays([]);
            }}
            style={{ width: '100%' }}
            options={[
              { label: 'Daily', value: 'daily' },
              { label: 'Weekly', value: 'weekly' },
              { label: 'Bi-Weekly', value: 'biweekly' },
              { label: 'Monthly (Runs on 1st of the month)', value: 'monthly' },
            ]}
          />
        </div>

        {['weekly', 'biweekly'].includes(occurrence) && (
          <div>
            <div style={{ marginBottom: 8, fontWeight: 500 }}>
              {occurrence === 'weekly' ? 'Weekly on:' : 'Bi-Weekly on:'}
            </div>
            <Select
              mode="multiple"
              placeholder="Select days of the week"
              value={selectedDays}
              onChange={(values) => setSelectedDays(values)}
              style={{ width: '100%' }}
              options={[
                { label: 'Monday', value: 'Monday' },
                { label: 'Tuesday', value: 'Tuesday' },
                { label: 'Wednesday', value: 'Wednesday' },
                { label: 'Thursday', value: 'Thursday' },
                { label: 'Friday', value: 'Friday' },
                { label: 'Saturday', value: 'Saturday' },
                { label: 'Sunday', value: 'Sunday' },
              ]}
            />
          </div>
        )}

        <div>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>Schedule Time (30-min intervals):</div>
          <TimePicker
            format="HH:mm"
            minuteStep={30}
            value={scheduleTime}
            onChange={(value) => setScheduleTime(value)}
            style={{ width: '100%' }}
            placeholder="Select schedule time"
          />
        </div>

        <div>
          <div style={{ marginBottom: 8, fontWeight: 500 }}>Recipient Emails:</div>
          <Select
            mode="tags"
            placeholder="Enter recipient emails (press Enter or comma to add)"
            value={emails}
            onChange={handleEmailsChange}
            style={{ width: '100%' }}
            tokenSeparators={[',', ' ']}
          />
        </div>
      </div>
    </Modal>
  );
};

export default ScheduleConfigModal;

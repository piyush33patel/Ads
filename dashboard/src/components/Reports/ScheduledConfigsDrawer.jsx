import { useState } from 'react';
import { Drawer, List, Button, Empty, Popconfirm, Typography, Spin, Modal, Tag, Descriptions, Space, Select, message } from 'antd';
import { DeleteOutlined, EyeOutlined, MailOutlined, CalendarOutlined, EditOutlined, CheckOutlined, CloseOutlined } from '@ant-design/icons';
import {
  useGetReportSchedulesQuery,
  useDeleteReportScheduleMutation,
  useUpdateReportScheduleRecipientsMutation,
} from '../../store/reportScheduleApi';
import {
  formatReportType,
  formatDimension,
  formatMetric,
  formatOperator,
  formatFilterValue,
} from '../../utils/reportFormatters';
import { presetOptions } from '../PresetDateRangePicker';
import { MAX_SCHEDULES_PER_USER, MAX_SCHEDULE_RECIPIENTS } from '../../constants/reports';
import { useApiEmail } from '../../hooks/useApiEmail';

const { Text } = Typography;

// Maps a stored date-range preset value (e.g. "last_7_days") to its display label.
const dateRangeLabel = (preset) => {
  if (!preset) return 'None';
  const match = presetOptions.find(o => o.value === preset);
  return match ? match.label : preset;
};

// Converts a real Date to the local date/time of the target timezone
const toTimeZoneLocal = (date, tz) => {
  try {
    const formatter = new Intl.DateTimeFormat('en-US', {
      timeZone: tz,
      year: 'numeric', month: 'numeric', day: 'numeric',
      hour: 'numeric', minute: 'numeric', second: 'numeric',
      hour12: false
    });
    const parts = formatter.formatToParts(date);
    const partVal = (type) => parts.find(p => p.type === type).value;
    return new Date(
      Number(partVal('year')),
      Number(partVal('month')) - 1,
      Number(partVal('day')),
      Number(partVal('hour')),
      Number(partVal('minute')),
      Number(partVal('second'))
    );
  } catch {
    return new Date(date);
  }
};

// Converts a local date/time from the target timezone back to a real Date (UTC/browser time)
const fromTimeZoneLocal = (localDate, tz) => {
  try {
    const targetUtc = Date.UTC(
      localDate.getFullYear(),
      localDate.getMonth(),
      localDate.getDate(),
      localDate.getHours(),
      localDate.getMinutes(),
      localDate.getSeconds()
    );

    const formatter = new Intl.DateTimeFormat('en-US', {
      timeZone: tz,
      year: 'numeric', month: '2-digit', day: '2-digit',
      hour: '2-digit', minute: '2-digit', second: '2-digit',
      hour12: false
    });

    const parts = formatter.formatToParts(new Date(targetUtc));
    const partVal = (type) => parts.find(p => p.type === type).value;
    
    const formattedUtc = Date.UTC(
      Number(partVal('year')),
      Number(partVal('month')) - 1,
      Number(partVal('day')),
      Number(partVal('hour')),
      Number(partVal('minute')),
      Number(partVal('second'))
    );
    
    const offsetMs = formattedUtc - targetUtc;
    return new Date(targetUtc - offsetMs);
  } catch {
    return new Date(localDate);
  }
};

/**
 * Calculates the next execution date and time for a given report schedule.
 * Supported occurrences: daily, weekly, biweekly, monthly.
 *
 * @param {Object} schedule - The report schedule object containing occurrence details.
 * @returns {Date|null} The next run date object in browser local time, or null.
 */
export const calculateNextRun = (schedule) => {
  if (!schedule) return null;
  const { occurrence, selectedDays = [], scheduleTime, timeZone = 'UTC', createdAt } = schedule;
  if (!scheduleTime) return null;

  const [hours, minutes] = scheduleTime.split(':').map(Number);
  const now = new Date();
  
  // Convert now into target timezone's local date/time representation
  const localNow = toTimeZoneLocal(now, timeZone);
  
  // Create target date/time inside target timezone
  let localTarget = new Date(localNow);
  localTarget.setHours(hours, minutes, 0, 0);

  // --- Daily Schedule ---
  if (occurrence === 'daily') {
    if (localTarget <= localNow) {
      localTarget.setDate(localTarget.getDate() + 1);
    }
    return fromTimeZoneLocal(localTarget, timeZone);
  }

  // --- Weekly Schedule ---
  if (occurrence === 'weekly') {
    const dayMap = {
      'sunday': 0, 'monday': 1, 'tuesday': 2, 'wednesday': 3,
      'thursday': 4, 'friday': 5, 'saturday': 6
    };
    const targetDays = selectedDays.map(d => dayMap[d.toLowerCase()]).filter(d => d !== undefined);
    if (targetDays.length === 0) return null;

    let closest = null;
    // Look up to 7 days ahead inside the target timezone
    for (let i = 0; i < 8; i++) {
      const checkDate = new Date(localNow);
      checkDate.setDate(localNow.getDate() + i);
      checkDate.setHours(hours, minutes, 0, 0);

      if (targetDays.includes(checkDate.getDay())) {
        if (checkDate > localNow) {
          closest = checkDate;
          break;
        }
      }
    }
    return closest ? fromTimeZoneLocal(closest, timeZone) : null;
  }

  // --- Bi-Weekly Schedule ---
  if (occurrence === 'biweekly') {
    const dayMap = {
      'sunday': 0, 'monday': 1, 'tuesday': 2, 'wednesday': 3,
      'thursday': 4, 'friday': 5, 'saturday': 6
    };
    const targetDays = selectedDays.map(d => dayMap[d.toLowerCase()]).filter(d => d !== undefined);
    if (targetDays.length === 0) return null;

    const created = createdAt ? new Date(createdAt) : new Date();
    // Convert creation date to local target timezone representation
    const createdLocal = toTimeZoneLocal(created, timeZone);
    const createdStartOfWeek = new Date(createdLocal);
    createdStartOfWeek.setDate(createdLocal.getDate() - createdLocal.getDay());
    createdStartOfWeek.setHours(0, 0, 0, 0);

    let closest = null;
    // Look up to 14 days ahead inside target timezone
    for (let i = 0; i < 15; i++) {
      const checkDate = new Date(localNow);
      checkDate.setDate(localNow.getDate() + i);
      checkDate.setHours(hours, minutes, 0, 0);

      if (targetDays.includes(checkDate.getDay())) {
        const checkStartOfWeek = new Date(checkDate);
        checkStartOfWeek.setDate(checkDate.getDate() - checkDate.getDay());
        checkStartOfWeek.setHours(0, 0, 0, 0);

        const diffTime = checkStartOfWeek.getTime() - createdStartOfWeek.getTime();
        const diffWeeks = Math.floor(diffTime / (7 * 24 * 60 * 60 * 1000));
        
        if (diffWeeks % 2 === 0) {
          if (checkDate > localNow) {
            closest = checkDate;
            break;
          }
        }
      }
    }
    return closest ? fromTimeZoneLocal(closest, timeZone) : null;
  }

  // --- Monthly Schedule ---
  if (occurrence === 'monthly') {
    if (localNow.getDate() === 1 && localTarget > localNow) {
      return fromTimeZoneLocal(localTarget, timeZone);
    }
    const nextMonth = new Date(localNow.getFullYear(), localNow.getMonth() + 1, 1, hours, minutes, 0, 0);
    return fromTimeZoneLocal(nextMonth, timeZone);
  }

  return null;
};

const ScheduledConfigsDrawer = ({ open, onClose }) => {
  const apiEmail = useApiEmail();
  const { data: schedules = [], isLoading } = useGetReportSchedulesQuery(apiEmail, {
    skip: !open,
  });
  const [deleteSchedule, { isLoading: isDeleting }] = useDeleteReportScheduleMutation();
  const [updateRecipients, { isLoading: isSavingEmails }] = useUpdateReportScheduleRecipientsMutation();
  const [viewSchedule, setViewSchedule] = useState(null);
  const [editingEmails, setEditingEmails] = useState(false);
  const [emailDraft, setEmailDraft] = useState([]);

  const handleDelete = async (id) => {
    try {
      await deleteSchedule(id).unwrap();
    } catch {}
  };

  const closeView = () => {
    setViewSchedule(null);
    setEditingEmails(false);
    setEmailDraft([]);
  };

  const startEditEmails = () => {
    setEmailDraft(viewSchedule.emails || []);
    setEditingEmails(true);
  };

  const cancelEditEmails = () => {
    setEditingEmails(false);
    setEmailDraft([]);
  };

  const handleEmailDraftChange = (values) => {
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
      setEmailDraft(validValues.slice(0, MAX_SCHEDULE_RECIPIENTS));
      return;
    }
    setEmailDraft(validValues);
  };

  const saveEmails = async () => {
    if (!emailDraft.length) {
      message.error('Please enter at least one recipient email address');
      return;
    }
    try {
      const updated = await updateRecipients({ id: viewSchedule.id, emails: emailDraft }).unwrap();
      setViewSchedule(updated);
      setEditingEmails(false);
      setEmailDraft([]);
      message.success('Recipients updated');
    } catch {
      message.error('Failed to update recipients');
    }
  };

  const getOccurrenceLabel = (schedule) => {
    if (schedule.occurrence === 'daily') return 'Daily';
    if (schedule.occurrence === 'weekly') return `Weekly on ${schedule.selectedDays.join(', ')}`;
    if (schedule.occurrence === 'biweekly') return `Bi-Weekly on ${schedule.selectedDays.join(', ')}`;
    if (schedule.occurrence === 'monthly') return 'Monthly (1st of the month)';
    return schedule.occurrence;
  };

  const renderConfigDetails = (schedule) => {
    if (!schedule || !schedule.queryParamsJson) return null;
    try {
      const config = JSON.parse(schedule.queryParamsJson);
      
      let reports = config.reports || [];
      if (typeof reports === 'string') reports = reports.split(',');
      
      let dimensions = config.dimensions || [];
      if (typeof dimensions === 'string') dimensions = dimensions.split(',');
      
      let metrics = config.metrics || [];
      if (typeof metrics === 'string') metrics = metrics.split(',');

      return (
        <Descriptions column={1} bordered size="small" style={{ marginTop: 16 }}>
          <Descriptions.Item label="Reports">
            {reports.length > 0 ? reports.map(r => <Tag key={r}>{formatReportType(r)}</Tag>) : 'None'}
          </Descriptions.Item>
          <Descriptions.Item label="Dimensions">
            {dimensions.length > 0 ? dimensions.map(d => <Tag key={d}>{formatDimension(d)}</Tag>) : 'None'}
          </Descriptions.Item>
          <Descriptions.Item label="Metrics">
            {metrics.length > 0 ? metrics.map(m => <Tag key={m}>{formatMetric(m)}</Tag>) : 'None'}
          </Descriptions.Item>
          <Descriptions.Item label="Duration">
            <Tag>{dateRangeLabel(config.dateRange)}</Tag>
          </Descriptions.Item>
          {config.filters && config.filters.length > 0 && (
            <Descriptions.Item label="Filters">
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                {config.filters.map((f, i) => {
                  const rawVals = f.values ?? f.pattern;
                  const formattedVals = Array.isArray(rawVals)
                    ? rawVals.map(v => formatFilterValue(f.dimension, v)).join(', ')
                    : formatFilterValue(f.dimension, rawVals);
                  return (
                    <div key={i} style={{ fontSize: 12 }}>
                      <Text strong>{formatDimension(f.dimension)}</Text>{' '}
                      <Text type="secondary">{formatOperator(f.operator)}</Text>{' '}
                      <Text>{formattedVals}</Text>
                    </div>
                  );
                })}
              </div>
            </Descriptions.Item>
          )}
        </Descriptions>
      );
    } catch {
      return <Text type="danger">Malformed query configuration.</Text>;
    }
  };

  return (
    <>
      <Drawer
        title={
          <Space>
            Scheduled Configurations
            <Tag color={schedules.length >= MAX_SCHEDULES_PER_USER ? 'red' : 'blue'}>
              {schedules.length}/{MAX_SCHEDULES_PER_USER}
            </Tag>
          </Space>
        }
        placement="right"
        width={420}
        onClose={onClose}
        open={open}
      >
        {isLoading ? (
          <div style={{ textAlign: 'center', padding: 48 }}>
            <Spin />
          </div>
        ) : schedules.length === 0 ? (
          <Empty
            description="No scheduled configurations"
            style={{ marginTop: 64 }}
          />
        ) : (
          <List
            dataSource={schedules}
            renderItem={(schedule) => {
              const nextRun = calculateNextRun(schedule);
              return (
                <List.Item
                  actions={[
                    <Button
                      key="view"
                      type="link"
                      icon={<EyeOutlined />}
                      onClick={() => setViewSchedule(schedule)}
                    >
                      View
                    </Button>,
                    <Popconfirm
                      key="delete"
                      title="Delete this schedule?"
                      onConfirm={() => handleDelete(schedule.id)}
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
                    title={<Text strong>{schedule.name}</Text>}
                    description={
                      <div style={{ display: 'flex', flexDirection: 'column', gap: 4, marginTop: 4 }}>
                        <Text type="secondary" style={{ fontSize: 11 }}>
                          Occurrence: {getOccurrenceLabel(schedule)}
                        </Text>
                        {schedule.lastRunAt && (
                          <Text type="secondary" style={{ fontSize: 11 }}>
                            Last run on: {new Date(schedule.lastRunAt).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' })}{' '}
                            {new Date(schedule.lastRunAt).toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' })}
                          </Text>
                        )}
                        {nextRun && (
                          <Text type="success" style={{ fontSize: 11, fontWeight: 500 }}>
                            <CalendarOutlined style={{ marginRight: 4 }} />
                            Next run on {nextRun.toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' })}{' '}
                            {nextRun.toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' })}
                          </Text>
                        )}
                      </div>
                    }
                  />
                </List.Item>
              );
            }}
          />
        )}
      </Drawer>

      {/* View Details Modal */}
      <Modal
        title={`Schedule Details: ${viewSchedule?.name || ''}`}
        open={!!viewSchedule}
        onOk={closeView}
        onCancel={closeView}
        width={600}
        footer={[
          <Button key="close" type="primary" onClick={closeView}>
            Close
          </Button>
        ]}
      >
        {viewSchedule && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
            <Descriptions column={2} bordered size="small">
              <Descriptions.Item label="Occurrence" span={2}>
                {getOccurrenceLabel(viewSchedule)}
              </Descriptions.Item>
              <Descriptions.Item label="Time" span={2}>
                {viewSchedule.scheduleTime} ({viewSchedule.timeZone})
              </Descriptions.Item>
              {viewSchedule.lastRunAt && (
                <Descriptions.Item label="Last Run" span={2}>
                  {new Date(viewSchedule.lastRunAt).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' })}{' '}
                  {new Date(viewSchedule.lastRunAt).toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' })}
                </Descriptions.Item>
              )}
              <Descriptions.Item label="Recipient Emails" span={2}>
                {editingEmails ? (
                  <div style={{ display: 'flex', alignItems: 'flex-start', gap: 8 }}>
                    <Select
                      mode="tags"
                      value={emailDraft}
                      onChange={handleEmailDraftChange}
                      style={{ flex: 1, minWidth: 0 }}
                      tokenSeparators={[',', ' ']}
                      placeholder="Enter recipient emails (press Enter or comma to add)"
                      open={false}
                    />
                    <Button
                      type="text"
                      icon={<CheckOutlined style={{ color: '#52c41a' }} />}
                      loading={isSavingEmails}
                      onClick={saveEmails}
                      title="Save"
                    />
                    <Button
                      type="text"
                      icon={<CloseOutlined style={{ color: '#ff4d4f' }} />}
                      disabled={isSavingEmails}
                      onClick={cancelEditEmails}
                      title="Cancel"
                    />
                  </div>
                ) : (
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <Space size={[0, 4]} wrap style={{ flex: 1 }}>
                      {viewSchedule.emails?.length
                        ? viewSchedule.emails.map(email => (
                          <Tag icon={<MailOutlined />} key={email}>
                            {email}
                          </Tag>
                        ))
                        : 'None'}
                    </Space>
                    <Button
                      type="text"
                      size="small"
                      icon={<EditOutlined />}
                      onClick={startEditEmails}
                      title="Edit recipients"
                    />
                  </div>
                )}
              </Descriptions.Item>
            </Descriptions>

            <div>
              <div style={{ fontWeight: 600, marginBottom: 8 }}>Report Configuration:</div>
              {renderConfigDetails(viewSchedule)}
            </div>
          </div>
        )}
      </Modal>
    </>
  );
};

export default ScheduledConfigsDrawer;

import { useState } from 'react';
import { Table, Typography, Tag, Radio, Timeline, Card, Badge, Space, Divider } from 'antd';
import { ClockCircleOutlined, PlayCircleOutlined, CoffeeOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard, IC } from '../../shared/components';

const { Paragraph, Title, Text } = Typography;

const cronEvents = [
  { name: 'Cache Home Data', utcHour: 0, utcMin: 0, duration: 25 },
  { name: 'Cache Home Data', utcHour: 6, utcMin: 0, duration: 25 },
  { name: 'Cache Home Data', utcHour: 12, utcMin: 0, duration: 25 },
  { name: 'Cache Home Data', utcHour: 18, utcMin: 0, duration: 25 },
  { name: 'AdX Replication', utcHour: 1, utcMin: 0, duration: 60 },
  { name: 'AdX Replication', utcHour: 13, utcMin: 0, duration: 60 },
  { name: 'AdX Replication', utcHour: 19, utcMin: 0, duration: 60 },
  { name: 'APS Replication', utcHour: 2, utcMin: 15, duration: 10 },
  { name: 'APS Replication', utcHour: 14, utcMin: 15, duration: 10 },
  { name: 'APS Replication', utcHour: 20, utcMin: 15, duration: 10 },
  { name: 'Open Bidding Replication', utcHour: 2, utcMin: 25, duration: 15 },
  { name: 'Open Bidding Replication', utcHour: 14, utcMin: 25, duration: 15 },
  { name: 'Open Bidding Replication', utcHour: 20, utcMin: 25, duration: 15 },
  { name: 'Total Impressions Replication', utcHour: 2, utcMin: 40, duration: 15 },
  { name: 'Total Impressions Replication', utcHour: 14, utcMin: 40, duration: 15 },
  { name: 'Total Impressions Replication', utcHour: 20, utcMin: 40, duration: 15 },
  { name: 'Session Replication (Yesterday)', utcHour: 3, utcMin: 30, duration: 5 },
  { name: 'Session Replication (Today)', utcHour: 0, utcMin: 0, duration: 5 },
  { name: 'Session Replication (Today)', utcHour: 4, utcMin: 48, duration: 5 },
  { name: 'Session Replication (Today)', utcHour: 9, utcMin: 36, duration: 5 },
  { name: 'Session Replication (Today)', utcHour: 14, utcMin: 24, duration: 5 },
  { name: 'Session Replication (Today)', utcHour: 19, utcMin: 12, duration: 5 },
  { name: 'Home Storage', utcHour: 4, utcMin: 0, duration: 30 },
  { name: 'Database Cleanup', utcHour: 3, utcMin: 15, duration: 5 },
  { name: 'Partition Job', utcHour: 8, utcMin: 30, duration: 5 },
];

const replicationCronRows = [
  {
    key: '1',
    service: 'AdX Replication',
    cron: '0 0 1,13,19 * * *',
    schedule: 'Daily at 01:00, 13:00, and 19:00 UTC',
    range: 'today minus 3 days → today',
  },
  {
    key: '2',
    service: 'APS Replication',
    cron: '0 15 2,14,20 * * *',
    schedule: 'Daily at 02:15, 14:15, and 20:15 UTC',
    range: 'today minus 4 days → today',
  },
  {
    key: '3',
    service: 'Open Bidding Replication',
    cron: '0 25 2,14,20 * * *',
    schedule: 'Daily at 02:25, 14:25, and 20:25 UTC',
    range: 'today minus 4 days → today',
  },
  {
    key: '4',
    service: 'Total Impressions Replication',
    cron: '0 40 2,14,20 * * *',
    schedule: 'Daily at 02:40, 14:40, and 20:40 UTC',
    range: 'today minus 4 days → today',
  },
  {
    key: '5',
    service: 'Session Replication — Yesterday (Athena)',
    cron: '0 30 3 * * *',
    schedule: 'Daily at 03:30 UTC',
    range: 'yesterday only',
  },
  {
    key: '6',
    service: 'Session Replication — Today (Athena)',
    cron: '5 crons · 288 min apart',
    schedule: '00:00, 04:48, 09:36, 14:24, 19:12 UTC',
    range: 'today only',
  },
];

const otherCronRows = [
  {
    key: '5',
    service: 'Home Pre-computation',
    cron: '0 0 4 * * *',
    schedule: 'Daily at 04:00 UTC',
  },
  {
    key: '6',
    service: 'Cache Home Data',
    cron: '0 0 */6 * * *',
    schedule: 'Every 6 hours (00:00, 06:00, 12:00, 18:00)',
  },
  {
    key: '7',
    service: 'Partition Job',
    cron: '0 30 8 * * *',
    schedule: 'Daily at 08:30 UTC',
  },
  {
    key: '9',
    service: 'Database Cleanup',
    cron: '0 15 3 * * *',
    schedule: 'Daily at 03:15 UTC',
  },
];

const replicationColumns = [
  { title: 'Service', dataIndex: 'service', key: 'service', width: 200 },
  { title: 'Cron Expression', dataIndex: 'cron', key: 'cron', render: (v) => <Tag>{v}</Tag>, width: 180 },
  { title: 'Runs At', dataIndex: 'schedule', key: 'schedule' },
  { title: 'Date Range', dataIndex: 'range', key: 'range', width: 200 },
];

const otherColumns = [
  { title: 'Service', dataIndex: 'service', key: 'service', width: 200 },
  { title: 'Cron Expression', dataIndex: 'cron', key: 'cron', render: (v) => <Tag>{v}</Tag>, width: 180 },
  { title: 'Runs At', dataIndex: 'schedule', key: 'schedule' },
];

const CronScheduleSection = () => {
  const [timezoneMode, setTimezoneMode] = useState('utc');

  const formatTime = (minutes) => {
    const h = Math.floor(minutes / 60) % 24;
    const m = minutes % 60;
    return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`;
  };

  const getLocalTimezoneString = () => {
    try {
      return Intl.DateTimeFormat().resolvedOptions().timeZone;
    } catch (e) {
      return 'Local Time';
    }
  };

  const buildTimeline = (mode) => {
    let mapped = cronEvents.map(event => {
      let start = 0;
      if (mode === 'utc') {
        start = event.utcHour * 60 + event.utcMin;
      } else {
        const d = new Date(Date.UTC(2026, 0, 1, event.utcHour, event.utcMin));
        start = d.getHours() * 60 + d.getMinutes();
      }
      const end = start + event.duration;
      return { name: event.name, start, end };
    });

    let processed = [];
    mapped.forEach(item => {
      if (item.end > 1440) {
        processed.push({ name: item.name, start: item.start, end: 1440 });
        processed.push({ name: item.name, start: 0, end: item.end - 1440 });
      } else {
        processed.push(item);
      }
    });

    processed.sort((a, b) => a.start - b.start);

    let timeline = [];
    let currentMin = 0;

    processed.forEach(item => {
      if (item.start > currentMin) {
        timeline.push({
          type: 'idle',
          name: '',
          start: currentMin,
          end: item.start
        });
      }
      timeline.push({
        type: 'running',
        name: item.name,
        start: item.start,
        end: item.end
      });
      currentMin = item.end;
    });

    if (currentMin < 1440) {
      timeline.push({
        type: 'idle',
        name: '',
        start: currentMin,
        end: 1440
      });
    }

    let merged = [];
    timeline.forEach(item => {
      if (merged.length > 0 && merged[merged.length - 1].type === item.type && merged[merged.length - 1].name === item.name) {
        merged[merged.length - 1].end = item.end;
      } else {
        merged.push({ ...item });
      }
    });

    return merged;
  };

  const formatDuration = (mins) => {
    if (mins >= 60) {
      const h = Math.floor(mins / 60);
      const m = mins % 60;
      return m > 0 ? `${h}h ${m}m` : `${h}h`;
    }
    return `${mins} mins`;
  };

  const timelineData = buildTimeline(timezoneMode);

  return (
    <SectionCard
      icon={<ClockCircleOutlined style={{ color: ELECTRIC_AZURE }} />}
      title="Cron Schedule"
      id="cron-schedule"
    >
      <Title level={5}>Replication Jobs</Title>
      <Paragraph>
        The four GAM replication jobs are configured to run sequentially and <strong>three times per
        day</strong> to capture late-arriving data from Google. The <strong>Session Replication</strong> job
        is sourced from Athena (not GAM) — it queries session counts broken down by browser, country,
        date, device, domain, month, and OS. It runs as <strong>two jobs</strong>: a daily run at 03:30 UTC
        that finalises <strong>yesterday's</strong> counts once the day has closed, and an intraday run that
        refreshes <strong>today's</strong> counts 5 times a day (every 288 minutes) so dashboards stay fresh.
      </Paragraph>

      <Table size="small" bordered pagination={false} columns={replicationColumns} dataSource={replicationCronRows} />

      <Paragraph style={{ marginTop: 16 }}>
        Each <strong>GAM</strong> job replicates a <strong>rolling 3 or 4-day window</strong> (e.g., <IC>today - 4</IC> to <IC>today</IC>).
        Running three times daily ensures that late-arriving GAM data is picked up on subsequent runs,
        and the overlapping date range means that corrections or restatements from Google are automatically
        overwritten in S3. Session Replication instead targets a <strong>single day</strong> per run
        (yesterday or today), since its Athena source is complete much sooner.
      </Paragraph>

      <Title level={5} style={{ marginTop: 28 }}>Other Scheduled Jobs</Title>
      <Paragraph>
        Beyond GAM replication, there are jobs for home-page data
        pre-computation, Athena partition management, ad-unit caching, and database retention cleanup.
      </Paragraph>

      <Table size="small" bordered pagination={false} columns={otherColumns} dataSource={otherCronRows} />

      <Title level={5} style={{ marginTop: 24 }}>Home Pre-computation</Title>
      <Paragraph>
        Pre-computes the data that powers the dashboard home
        page. It iterates over <strong>5 date ranges</strong> (Yesterday, Last 7 Days, Last 30 Days,
        Last Month, Month-to-Date) and <strong>10 storage types</strong> (Overall
        Performance, Date-Bidder, Bidder, Ad-Unit, Domain, Country, Device, Browser, OS, and Refresh
        breakdowns). For each combination it runs the analytics query and
        stores the result. Comparison ranges (same-day-last-week, previous 7/30 days, etc.) are also
        computed.
      </Paragraph>

      <Title level={5} style={{ marginTop: 24 }}>Cache Home Data (Admin + Publisher)</Title>
      <Paragraph>
        The pre-computed home data is cached in the <strong>Redis cache</strong> every 6 hours so
        that dashboard home-page loads are instant. It calls two services back-to-back:
      </Paragraph>
      <Paragraph>
        <ul style={{ paddingLeft: 20, margin: 0 }}>
          <li>
            <strong>CacheAdminHomeStorage</strong> — runs for the <IC>admin</IC> user with access to
            all wrappers. For each date range and storage type it fetches the pre-computed home-storage
            report.
          </li>
          <li>
            <strong>CachePublisherHomeStorage</strong> — iterates over every distinct publisher email.
            For each publisher it resolves their permitted wrappers,
            fetches reports scoped to those wrappers, and caches them in Redis ensuring every publisher
            gets dashboard data limited to their own domains.
          </li>
        </ul>
      </Paragraph>
      <Paragraph>
        Both services skip execution entirely if Redis is unavailable, preventing unnecessary Athena
        queries when results cannot be cached.
      </Paragraph>

      <Title level={5} style={{ marginTop: 24 }}>Partition Job</Title>
      <Paragraph>
        It ensures Athena can query upcoming log data by pre-creating Glue
        table partitions. It fetches all domain hosts then creates partitions for three event-log
        tables — <IC>page_view</IC>, <IC>bid_won</IC>, and <IC>auction_end</IC>
      </Paragraph>

      <Title level={5} style={{ marginTop: 24 }}>Database Cleanup</Title>
      <Paragraph>
        A single retention job that purges old rows from every DB table with a time-based retention
        policy, keeping operational tables from growing unbounded. Each table is deleted in one bulk
        statement based on its <IC>created_at</IC> timestamp, with a <strong>14-day retention</strong>.
        Currently it cleans:
      </Paragraph>
      <Paragraph>
        <ul style={{ paddingLeft: 20, margin: 0 }}>
          <li>
            <strong>analytics_query_history</strong> — audit rows for analytics queries.
          </li>
        </ul>
      </Paragraph>
      <Paragraph>
        The job writes one log entry per run reporting how many rows were deleted for each table.
      </Paragraph>

      <Divider style={{ margin: '32px 0 24px 0' }} />

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20, flexWrap: 'wrap', gap: '12px' }}>
        <Title level={5} style={{ margin: 0 }}>24-Hour Visual Timeline</Title>
        <Space size="middle">
          <Text type="secondary" size="small">Timezone:</Text>
          <Radio.Group value={timezoneMode} onChange={(e) => setTimezoneMode(e.target.value)} buttonStyle="solid" size="small">
            <Radio.Button value="utc">UTC (Server)</Radio.Button>
            <Radio.Button value="local">Local ({getLocalTimezoneString()})</Radio.Button>
          </Radio.Group>
        </Space>
      </div>

      <Paragraph style={{ marginBottom: 24 }}>
        A continuous 24-hour chronological visual timeline. Running tasks are highlighted in blue, and periods with no scheduled crons are marked as Idle.
      </Paragraph>

      <div style={{ display: 'flex', justifyContent: 'center', width: '100%', marginTop: 16 }}>
        <div style={{ 
          width: '100%',
          maxWidth: '1200px',
          maxHeight: '480px', 
          overflowY: 'auto', 
          padding: '24px 32px', 
          background: '#fafafa', 
          borderRadius: '8px', 
          border: '1px solid #f0f0f0',
          boxShadow: '0 2px 8px rgba(0,0,0,0.02)'
        }}>
          <style>{`
            .full-width-timeline.ant-timeline .ant-timeline-item-left .ant-timeline-item-label {
              width: 150px !important;
              text-align: right;
            }
            .full-width-timeline.ant-timeline .ant-timeline-item-left .ant-timeline-item-tail {
              left: 166px !important;
            }
            .full-width-timeline.ant-timeline .ant-timeline-item-left .ant-timeline-item-head {
              left: 166px !important;
            }
            .full-width-timeline.ant-timeline .ant-timeline-item-left .ant-timeline-item-head-custom {
              left: 166px !important;
            }
            .full-width-timeline.ant-timeline .ant-timeline-item-left .ant-timeline-item-content {
              left: 166px !important;
              width: calc(100% - 180px) !important;
            }
          `}</style>
          <Timeline mode="left" className="full-width-timeline" style={{ marginTop: 8, width: '100%' }}>
            {timelineData.map((item, index) => {
              const isIdle = item.type === 'idle';
              return (
                <Timeline.Item
                  key={index}
                  label={
                    <div style={{ textAlign: 'right', paddingRight: '8px' }}>
                      <Text strong style={{ color: isIdle ? '#8c8c8c' : 'rgba(0, 0, 0, 0.88)', display: 'block' }}>
                        {formatTime(item.start)} - {formatTime(item.end)}
                      </Text>
                      <Text type="secondary" style={{ fontSize: '12px', display: 'block', marginTop: '2px' }}>
                        ({formatDuration(item.end - item.start)})
                      </Text>
                    </div>
                  }
                  dot={isIdle ? <CoffeeOutlined style={{ fontSize: '14px', color: '#bfbfbf' }} /> : <PlayCircleOutlined style={{ fontSize: '14px', color: ELECTRIC_AZURE }} />}
                  color={isIdle ? 'gray' : ELECTRIC_AZURE}
                >
                  <Card 
                    size="small" 
                    bordered={false} 
                    style={{ 
                      background: isIdle ? '#f5f5f5' : '#e6f7ff', 
                      borderRadius: '6px',
                      borderLeft: `3px solid ${isIdle ? '#d9d9d9' : ELECTRIC_AZURE}`,
                      marginBottom: 4,
                      width: '100%'
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'nowrap', gap: '16px' }}>
                      <Text strong={!isIdle} style={{ color: isIdle ? '#8c8c8c' : 'rgba(0, 0, 0, 0.88)', whiteSpace: 'nowrap' }}>
                        {item.name}
                      </Text>
                      <Badge 
                        status={isIdle ? 'default' : 'processing'} 
                        text={isIdle ? 'Idle' : 'Running'} 
                        style={{ color: isIdle ? '#8c8c8c' : ELECTRIC_AZURE, whiteSpace: 'nowrap', flexShrink: 0 }}
                      />
                    </div>
                  </Card>
                </Timeline.Item>
              );
            })}
          </Timeline>
        </div>
      </div>
    </SectionCard>
  );
};

export default CronScheduleSection;

import { useState } from 'react';
import { useSelector } from 'react-redux';
import { Card, Modal, Button, Space, Tooltip } from 'antd';
import { FolderOpenOutlined, HistoryOutlined, CalendarOutlined } from '@ant-design/icons';
import PresetDateRangePicker from '../PresetDateRangePicker';
import ReportsActionButtons from './ReportsActionButtons';
import CheckboxList from './CheckboxList';
import FilterBuilder from '../FilterBuilder';
import ReorderCard from './ReorderCard';
import SavedConfigsDrawer from './SavedConfigsDrawer';
import ScheduledConfigsDrawer from './ScheduledConfigsDrawer';
import ScheduleConfigModal from './ScheduleConfigModal';
import SaveConfigModal from './SaveConfigModal';
import useReportsForm from './useReportsForm';
import { useAuth } from '../../hooks/useAuth';
import { REPORT_TYPES } from '../../constants/reports';
import { DEMO_EMAIL_ID } from '../../constants';
import { DEEP_BLUE } from '../../theme';


const CARD_WIDTH = 250;
const DEMO_SCHEDULE_DISABLED_MSG = 'Scheduling feature is disabled for demo account';

const ReportsForm = ({ 
  onRun, 
  loading = false,
  dateRangeRef,
  filterRef,
  onExportCsv,
  onExportSheets,
  isExportingSheets = false,
  isExportingCsv = false,
  onHistory,
  onApplySortingOrder,
  onApplyColumnOrder,
  initialValues,
  onLoadConfig,
}) => {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [scheduleDrawerOpen, setScheduleDrawerOpen] = useState(false);
  const [saveModalOpen, setSaveModalOpen] = useState(false);
  const [scheduleModalOpen, setScheduleModalOpen] = useState(false);

  const { isPublisherMode } = useSelector((state) => state.auth);
  const { userEmail } = useAuth();
  const isDemo = userEmail === DEMO_EMAIL_ID;
  const canSchedule = !isPublisherMode;
  // Sheets/CSV export dropdown is open in every scenario. The demo account is handled inside
  // ReportsActionButtons (it disables just the Sheets menu item with a tooltip); the backend
  // still enforces ownership + demo 403 on the actual export.
  const canExportSheets = true;

  const {
    // form key for force-remounting children on preload
    formKey,

    // checkbox data
    allMetrics,
    allDimensions,
    checkedReports,
    checkedDimensions,
    checkedMetrics,
    disabledDimensions,
    disabledMetrics,
    disabledFilters,

    // filter builder
    availableDimensions,
    fetchValueOptions,

    // reorder queues
    sortingOrderQueue,
    columnOrderQueue,
    moveSortingField,
    moveColumnField,
    handleApplySortingOrder,
    handleApplyColumnOrder,
    toggleSortingDirection,

    // change handlers
    handleReportTypesChange,
    handleDimensionsChange,
    handleMetricsChange,
    handleRun,
    validateConfig,

    // confirmation modal
    confirmModalVisible,
    handleConfirmClearFilters,
    handleCancelMetricChange,
    pendingFilterConflicts,
    metricsRevertKey,
  } = useReportsForm({
    onRun,
    dateRangeRef,
    filterRef,
    onApplySortingOrder,
    onApplyColumnOrder,
    initialValues,
  });

  return (
    <>
      {/* Toolbar bar: Saved + Scheduled + History (left) | Date Picker (right) */}
      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          background: '#fff',
          borderRadius: 12,
          border: '1px solid #e6e9ee',
          boxShadow: '0 1px 4px rgba(11, 28, 63, 0.06)',
          padding: '10px 20px',
          marginBottom: 16,
          flexWrap: 'wrap',
          gap: 12,
        }}
      >
        <Space size={4}>
          <Button
            type="text"
            icon={<FolderOpenOutlined />}
            onClick={() => setDrawerOpen(true)}
            style={{ color: DEEP_BLUE, fontWeight: 600 }}
          >
            Saved
          </Button>
          {canSchedule && (
            <Tooltip title={isDemo ? DEMO_SCHEDULE_DISABLED_MSG : ''}>
              <Button
                type="text"
                icon={<CalendarOutlined />}
                onClick={() => setScheduleDrawerOpen(true)}
                disabled={isDemo}
                style={{ color: isDemo ? undefined : DEEP_BLUE, fontWeight: 600 }}
              >
                Scheduled
              </Button>
            </Tooltip>
          )}
          <Button
            type="text"
            icon={<HistoryOutlined />}
            onClick={onHistory}
            style={{ color: DEEP_BLUE, fontWeight: 600 }}
          >
            History
          </Button>
        </Space>
        <PresetDateRangePicker
          key={`date-${formKey}`}
          ref={dateRangeRef}
          initialPreset={initialValues?.dateRange}
          initialRange={initialValues?.dateFrom && initialValues?.dateTo
            ? [initialValues.dateFrom, initialValues.dateTo]
            : undefined
          }
        />
      </div>

    <Card
      style={{
        marginBottom: 24,
        background: '#f4f6f9',
        border: '1px solid #e6e9ee',
        borderRadius: 16,
      }}
      styles={{ body: { padding: 24 } }}
    >
      {/* Save configuration modal */}
      <SaveConfigModal
        open={saveModalOpen}
        onCancel={() => setSaveModalOpen(false)}
        dateRangeRef={dateRangeRef}
        filterRef={filterRef}
        checkedReports={checkedReports}
        checkedDimensions={checkedDimensions}
        checkedMetrics={checkedMetrics}
      />

      {/* Schedule configuration modal */}
      <ScheduleConfigModal
        open={scheduleModalOpen}
        onCancel={() => setScheduleModalOpen(false)}
        dateRangeRef={dateRangeRef}
        filterRef={filterRef}
        checkedReports={checkedReports}
        checkedDimensions={checkedDimensions}
        checkedMetrics={checkedMetrics}
      />

      {/* Saved configs drawer */}
      <SavedConfigsDrawer
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        onLoad={onLoadConfig}
      />

      {/* Scheduled configs drawer */}
      <ScheduledConfigsDrawer
        open={scheduleDrawerOpen}
        onClose={() => setScheduleDrawerOpen(false)}
      />

      {/* Metric confirmation modal */}
      <Modal
        title="Confirm Metric Selection"
        open={confirmModalVisible}
        onOk={handleConfirmClearFilters}
        onCancel={handleCancelMetricChange}
        okText="Confirm & Clear"
        cancelText="Cancel"
      >
        <p>The selected metrics are not compatible with some of your active filters. Continuing will remove:</p>
        <ul style={{ paddingLeft: 20, marginTop: 8 }}>
          {pendingFilterConflicts.map((conflict, index) => (
            <li key={index} style={{ marginBottom: 6 }}>
              <b>{conflict.dimensionLabel}</b> filter ({conflict.operatorLabel}:{' '}
              {conflict.values.slice(0, 5).join(', ')}
              {conflict.values.length > 5 ? ` +${conflict.values.length - 5} more` : ''})
              {' '}— not supported by <b>{conflict.metricLabels.join(', ')}</b>
            </li>
          ))}
        </ul>
      </Modal>

      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'flex-start',
          gap: 10,
          flexWrap: 'wrap',
        }}
      >
        {/* Group A: Report Source / Dimensions / Metrics */}
        <div style={{ display: 'flex', gap: 16, flexWrap: 'wrap', alignItems: 'stretch' }}>
          <CheckboxList
            key={`reports-${formKey}`}
            title="Report Source"
            options={REPORT_TYPES}
            defaultChecked={checkedReports}
            onCheckedChange={handleReportTypesChange}
            showSelectAll={true}
            width={CARD_WIDTH}
          />
          <CheckboxList
            key={`dimensions-${formKey}`}
            title="Dimensions"
            options={allDimensions}
            defaultChecked={checkedDimensions}
            onCheckedChange={handleDimensionsChange}
            disabledValues={disabledDimensions}
            width={CARD_WIDTH}
          />
          <CheckboxList
            key={`metrics-${formKey}-${metricsRevertKey}`}
            title="Metrics"
            options={allMetrics}
            defaultChecked={checkedMetrics}
            onCheckedChange={handleMetricsChange}
            disabledValues={disabledMetrics}
            width={CARD_WIDTH}
          />
        </div>
        {/* Group B: Sorting Order / Column Order */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 16, width: CARD_WIDTH }}>
          <ReorderCard
            title="Sorting Order"
            tooltip="Values sort using this order (top wins)."
            items={sortingOrderQueue}
            onMoveUp={(id) => moveSortingField(id, 'up')}
            onMoveDown={(id) => moveSortingField(id, 'down')}
            onToggleDirection={toggleSortingDirection}
            showDirectionToggle
            onApply={handleApplySortingOrder}
          />
          <ReorderCard
            title="Column Order"
            tooltip="Columns render left to right in this order."
            items={columnOrderQueue}
            onMoveUp={(id) => moveColumnField(id, 'up')}
            onMoveDown={(id) => moveColumnField(id, 'down')}
            onApply={handleApplyColumnOrder}
          />
        </div>
      </div>
      
      <div style={{ margin: '16px 0' }}></div>

      {/* Filter builder */}
      <FilterBuilder
        key={`filters-${formKey}`}
        ref={filterRef}
        dimensions={availableDimensions}
        fetchValueOptions={fetchValueOptions}
        disabledDimensions={disabledFilters}
        initialFilters={initialValues?.filters}
        showCard={false}
      />

      {/* Action buttons */}
      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          marginTop: 20,
          paddingTop: 20,
          borderTop: '1px solid #e6e9ee',
        }}
      >
        <Space>
          <Button
            disabled={isExportingSheets}
            onClick={() => {
              if (validateConfig()) {
                setSaveModalOpen(true);
              }
            }}
          >
            Save
          </Button>
          {canSchedule && (
            <Tooltip title={isDemo ? DEMO_SCHEDULE_DISABLED_MSG : ''}>
              <Button
                disabled={isExportingSheets || isDemo}
                onClick={() => {
                  if (validateConfig()) {
                    setScheduleModalOpen(true);
                  }
                }}
              >
                Schedule
              </Button>
            </Tooltip>
          )}
        </Space>
        <ReportsActionButtons
          onRun={handleRun}
          onExportCsv={onExportCsv}
          onExportSheets={onExportSheets}
          isExportingSheets={isExportingSheets}
          isExportingCsv={isExportingCsv}
          canExportSheets={canExportSheets}
          loading={loading}
        />
      </div>
    </Card>
    </>
  );
};

export default ReportsForm;
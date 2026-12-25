import { Card, Typography, Button, Tooltip } from 'antd';
import { ArrowUpOutlined, ArrowDownOutlined, QuestionCircleOutlined } from '@ant-design/icons';
import { DEEP_BLUE, ELECTRIC_AZURE } from '../../theme';

const { Text } = Typography;

const CardTitleWithTooltip = ({ title, tooltip, onApply }) => (
  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 8 }}>
    <div style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
      <span style={{ color: DEEP_BLUE, fontWeight: 700, fontSize: 16 }}>{title}</span>
      {tooltip && (
        <Tooltip placement="top" title={tooltip}>
          <QuestionCircleOutlined style={{ color: '#8c8c8c' }} />
        </Tooltip>
      )}
    </div>
    {onApply && (
      <Button
        size="small"
        type="text"
        onClick={onApply}
        style={{ padding: '0 6px', height: 24, color: ELECTRIC_AZURE, fontWeight: 600 }}
      >
        Apply
      </Button>
    )}
  </div>
);

const ReorderCard = ({
  title,
  tooltip,
  items,
  onMoveUp,
  onMoveDown,
  onToggleDirection,
  showDirectionToggle = false,
  onApply,
  maxHeight = 160
}) => (
  <Card
    size="medium"
    className="report-reorder-card"
    title={<CardTitleWithTooltip title={title} tooltip={tooltip} onApply={onApply} />}
    styles={{
      header: { padding: '12px 16px', borderBottom: '1px solid #eef1f5', minHeight: 52 },
      body: { padding: '12px' },
    }}
    style={{
      minWidth: 200,
      maxWidth: 400,
      borderRadius: 12,
      background: '#fff',
      border: '1px solid #e6e9ee',
      boxShadow: '0 1px 4px rgba(11, 28, 63, 0.05)',
    }}
  >
    <div
      className="report-reorder-scroll"
      style={{
        maxHeight,
        minHeight: maxHeight,
        overflowY: 'auto',
        paddingRight: 8,
        scrollbarWidth: 'thin',
      }}
    >
      {items.length > 0 ? (
        <ul style={{ padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: 4 }}>
          {items.map((item, index) => (
            <li
              key={item.id}
              style={{
                listStyle: 'none',
                color: '#262626',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 6,
                padding: '6px 8px',
                border: '1px solid #e6e9ee',
                borderRadius: 8,
                background: '#f7f8fa'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, flex: 1 }}>
                <Text style={{ flex: 1, fontWeight: 500, fontSize: 12 }}>{item.label}</Text>
                {showDirectionToggle && (
                  <Button
                    size="small"
                    type="text"
                    onClick={() => onToggleDirection?.(item.id)}
                    style={{
                      padding: '0 6px',
                      height: 22,
                      fontWeight: 600,
                      color: item.direction === 'desc' ? '#fa541c' : '#1677ff'
                    }}
                  >
                    {item.direction === 'desc' ? 'D' : 'A'}
                  </Button>
                )}
              </div>
              <div style={{ display: 'flex', gap: 2 }}>
                <Button
                  size="small"
                  type="default"
                  icon={<ArrowUpOutlined />}
                  onClick={() => onMoveUp(item.id)}
                  disabled={index === 0}
                />
                <Button
                  size="small"
                  type="default"
                  icon={<ArrowDownOutlined />}
                  onClick={() => onMoveDown(item.id)}
                  disabled={index === items.length - 1}
                />
              </div>
            </li>
          ))}
        </ul>
      ) : (
        <div style={{ paddingTop: 8 }}>
          <Text type="secondary">No fields selected yet.</Text>
        </div>
      )}
    </div>
    <style>
      {`
        .report-reorder-scroll::-webkit-scrollbar {
          width: 8px;
        }
        .report-reorder-scroll::-webkit-scrollbar-thumb {
          background: #cbd2db;
          border-radius: 4px;
        }
        .report-reorder-scroll::-webkit-scrollbar-thumb:hover {
          background: #aeb7c2;
        }
        .report-reorder-scroll {
          scrollbar-gutter: stable;
        }
      `}
    </style>
  </Card>
);

export default ReorderCard;
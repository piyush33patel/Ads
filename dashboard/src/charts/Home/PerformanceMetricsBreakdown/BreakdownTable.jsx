import { Table } from 'antd';

/**
 * Ant Design Table wrapper for the breakdown data.
 * Row highlight and click selection are handled here so the index stays lean.
 *
 * @param {{
 *   columns:        object[],
 *   dataSource:     object[],
 *   loading:        boolean,
 *   selectedRowKey: string | null,
 *   onRowClick:     (key: string) => void,
 *   onChange:       (pagination, filters, sorter) => void,
 * }} props
 */
const BreakdownTable = ({ columns, dataSource, loading, selectedRowKey, onRowClick, onChange }) => (
  <Table
    columns={columns}
    dataSource={dataSource}
    loading={loading}
    pagination={false}
    size="small"
    onChange={onChange}
    onRow={(record) => ({
      onClick: () => onRowClick(record.key),
      style: {
        cursor: 'pointer',
        background: selectedRowKey === record.key ? 'rgba(0, 170, 204, 0.06)' : undefined,
      },
    })}
    style={{ marginTop: 8 }}
  />
);

export default BreakdownTable;

import { useState, memo, useEffect, useMemo } from 'react';
import { Collapse, Tree, Table, Typography, Tag, Space, Button } from 'antd';
import { DownOutlined, PlusSquareOutlined, MinusSquareOutlined } from '@ant-design/icons';

const { Text } = Typography;
const { Panel } = Collapse;

const MatchedDataTree = memo(({ matchedRows, joinColumns, getDimensionLabel, getMatchedRowsColumns }) => {
  const [treeExpanded, setTreeExpanded] = useState(false);
  const [expandedKeys, setExpandedKeys] = useState([]);
  const [autoExpandParent, setAutoExpandParent] = useState(true);

  // Find the actual key in the row object that matches the join column (case-insensitive)
  const findMatchingKey = (row, columnName) => {
    const lowerColumnName = columnName.toLowerCase();
    return Object.keys(row).find(key => key.toLowerCase() === lowerColumnName) || columnName;
  };

  // Get normalized join columns (find actual keys from the data)
  const normalizedJoinColumns = useMemo(() => {
    return joinColumns.map(col => {
      if (matchedRows.length > 0) {
        return findMatchingKey(matchedRows[0], col);
      }
      return col;
    });
  }, [joinColumns, matchedRows]);

  const treeData = useMemo(() => {
    if (!matchedRows || matchedRows.length === 0 || !joinColumns || joinColumns.length === 0) {
      return [];
    }

    const groupByColumns = (data, columns, level = 0, parentKey = 'root') => {
      if (level >= columns.length) {
        return data;
      }

      const column = columns[level];
      const grouped = {};

      // Group rows by current column value
      data.forEach((row) => {
        const key = row[column];
        // Handle null/undefined keys gracefully
        const safeKey = key === null || key === undefined ? 'Unknown' : key;
        
        if (!grouped[safeKey]) {
          grouped[safeKey] = [];
        }
        grouped[safeKey].push(row);
      });

      // Convert grouped data to tree nodes
      return Object.keys(grouped).map((key) => {
        const children = grouped[key];
        const isLeaf = level === columns.length - 1;
        // Create a unique key path: parentKey -> currentKey
        // Replace spaces to ensure clean keys, though usually not strictly necessary if unique
        const uniqueKey = `${parentKey}-${key}`; 

        if (isLeaf) {
          // Leaf level - show only join column values
          return children.map((row, idx) => {
            return {
              title: (
                <span>
                  <Text strong>{key}</Text>
                </span>
              ),
              key: `${uniqueKey}-${idx}`,
              isLeaf: true,
            };
          });
        } else {
          // Non-leaf level - continue grouping recursively
          const childNodes = groupByColumns(children, columns, level + 1, uniqueKey);
          return {
            title: (
              <span>
                <Text strong>{key}</Text>
                <Tag color="blue" style={{ marginLeft: 8 }}>{children.length}</Tag>
              </span>
            ),
            key: uniqueKey,
            children: childNodes.flat(),
          };
        }
      }).flat();
    };

    return groupByColumns(matchedRows, normalizedJoinColumns);
  }, [matchedRows, normalizedJoinColumns, joinColumns]);

  const matchedRowsColumns = useMemo(() => 
    getMatchedRowsColumns(matchedRows), 
    [matchedRows, getMatchedRowsColumns]
  );

  // Get all keys from tree data for expand all functionality
  const getAllKeys = (nodes) => {
    let keys = [];
    const traverse = (nodeList) => {
      nodeList.forEach(node => {
        if (!node.isLeaf) {
          keys.push(node.key);
          if (node.children) {
            traverse(node.children);
          }
        }
      });
    };
    traverse(nodes);
    return keys;
  };

  // Initialize expanded keys when tree data changes
  useEffect(() => {
    if (treeData.length > 0) {
      const allKeys = getAllKeys(treeData);
      // Only reset expanded keys if we have new data that looks different
      // or if it's the first load. We avoid resetting on minor updates if possible,
      // but here we default to expanding all on data change.
      setExpandedKeys(allKeys);
      setAutoExpandParent(true);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [matchedRows]); // Only depend on matchedRows changing, not derived treeData ref

  const onExpand = (expandedKeysValue) => {
    setExpandedKeys(expandedKeysValue);
    setAutoExpandParent(false);
  };

  const handleExpandAll = (e) => {
    e.stopPropagation();
    setExpandedKeys(getAllKeys(treeData));
    setAutoExpandParent(true);
  };

  const handleCollapseAll = (e) => {
    e.stopPropagation();
    setExpandedKeys([]);
    setAutoExpandParent(false);
  };

  return (
    <Collapse
      activeKey={treeExpanded ? ['1'] : []}
      onChange={(keys) => setTreeExpanded(keys.includes('1'))}
      expandIcon={({ isActive }) => <DownOutlined rotate={isActive ? 180 : 0} />}
      style={{ marginBottom: 16 }}
    >
      <Panel 
        header={
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
            <Space>
              <Text strong>Matched Data ({matchedRows.length} rows)</Text>
              {joinColumns.length > 0 && (
                <Tag color="green">Grouped by: {joinColumns.map(col => getDimensionLabel(col)).join(', ')}</Tag>
              )}
            </Space>
            {joinColumns.length > 0 && (
              <Space>
                <Button 
                  size="small" 
                  icon={<PlusSquareOutlined />} 
                  onClick={handleExpandAll}
                  title="Expand All"
                />
                <Button 
                  size="small" 
                  icon={<MinusSquareOutlined />} 
                  onClick={handleCollapseAll}
                  title="Collapse All"
                />
              </Space>
            )}
          </div>
        } 
        key="1"
        style={{ background: '#fafafa' }}
      >
        {joinColumns.length > 0 ? (
          <Tree
            showLine
            expandedKeys={expandedKeys}
            autoExpandParent={autoExpandParent}
            onExpand={onExpand}
            treeData={treeData}
            style={{
              background: 'white',
              padding: '16px',
              borderRadius: '8px',
              border: '1px solid #f0f0f0'
            }}
          />
        ) : (
          <Table
            columns={matchedRowsColumns}
            dataSource={matchedRows.map((row, index) => ({ ...row, key: index }))}
            pagination={{
              pageSize: 10,
              showSizeChanger: true,
              showTotal: (total) => `Total ${total} rows`,
            }}
            scroll={{ x: 'max-content' }}
            size="small"
          />
        )}
      </Panel>
    </Collapse>
  );
});

MatchedDataTree.displayName = 'MatchedDataTree';

export default MatchedDataTree;

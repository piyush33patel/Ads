import { useState, useEffect, forwardRef, useImperativeHandle } from 'react';
import { Select, Input, Row, Col, Card, Button, Tooltip } from 'antd';
import { PlusOutlined, DeleteOutlined, CopyOutlined } from '@ant-design/icons';
import { FILTERS } from '../constants/reports';

// Composes a single filter: { dimension, operator, values: string | string[] }.
// getFilter() is exposed via ref.

const operatorMeta = {
  isAnyOf: { label: 'is any of', multi: true, valueType: 'select' },
  isNoneOf: { label: 'is none of', multi: true, valueType: 'select' },
  contains: { label: 'contains', multi: false, valueType: 'text' },
  doesNotContains: { label: 'does not contains', multi: false, valueType: 'text' },
  between: { label: 'between (inclusive)', multi: false, valueType: 'text' },
};

const initialFilter = () => ({ id: Date.now(), dimension: undefined, operator: undefined, values: [], valueOptions: [] });

const FilterRow = ({
  filter,
  dimensions,
  filterConfig,
  fetchValueOptions,
  onChange,
  onRemove,
  onApplyToAll,
  disabledDimensions = [],
  showApplyToAll = false,
}) => {
  const [dimension, setDimension] = useState(filter.dimension);
  const [operator, setOperator] = useState(filter.operator);
  const [values, setValues] = useState(filter.values);
  const [valueOptions, setValueOptions] = useState(filter.valueOptions || []);
  const [operatorOptions, setOperatorOptions] = useState([]);

  useEffect(() => {
    setDimension(filter.dimension);
    setOperator(filter.operator);
    setValues(filter.values);
    setValueOptions(filter.valueOptions || []);
  }, [filter]);

  useEffect(() => {
    if (dimension) {
      const config = filterConfig.find(f => f.dimensionValue === dimension);
      const availableOperators = config ? config.operators : [];
      const options = availableOperators.map(op => ({
        value: op.value,
        label: op.label,
        ...operatorMeta[op.value],
      }));
      setOperatorOptions(options);
    } else {
      setOperatorOptions([]);
    }
  }, [dimension, filterConfig]);

  // Load value options when dimension changes
  useEffect(() => {
    if (!dimension) return;
    if (typeof fetchValueOptions === 'function') {
      const result = fetchValueOptions(dimension);
      if (result && typeof result.then === 'function') {
        result.then(setValueOptions);
      } else if (Array.isArray(result)) {
        setValueOptions(result);
      }
    }
  }, [dimension, fetchValueOptions]);

  const handleValueChange = (newValues) => {
    setValues(newValues);
    onChange({ ...filter, dimension, operator, values: newValues, valueOptions });
  };
  
  const handleOperatorChange = (newOperator) => {
    setOperator(newOperator);
    const newValues = [];
    setValues(newValues);
    onChange({ ...filter, dimension, operator: newOperator, values: newValues, valueOptions });
  };

  const handleDimensionChange = (newDimension) => {
    setDimension(newDimension);
    const newOperator = undefined;
    const newValues = [];
    setOperator(newOperator);
    setValues(newValues);
    onChange({ ...filter, dimension: newDimension, operator: newOperator, values: newValues, valueOptions });
  };

  // Emit changes upward - Now handled in each change handler
  // useEffect(() => {
  //   onChange({ ...filter, dimension, operator, values, valueOptions });
  //   // eslint-disable-next-line react-hooks/exhaustive-deps
  // }, [dimension, operator, values]);

  const isApplyToAllOptionVisible = showApplyToAll && ['domain', 'country'].includes(dimension);
  const canApplyToAll = isApplyToAllOptionVisible && operator && (Array.isArray(values) ? values.length > 0 : !!values);

  const handleApplyToAll = () => {
    if (!onApplyToAll || !canApplyToAll) return;
    // Pass the latest state up when applying to all
    onApplyToAll({ ...filter, dimension, operator, values, valueOptions });
  };

  const selectedOperatorMeta = operatorOptions.find(o => o.value === operator);

  const renderValueInput = () => {
    if (!selectedOperatorMeta) return null;

    if (selectedOperatorMeta.valueType === 'text') {
      return (
        <Input
          placeholder="Enter value"
          value={values}
          onChange={(e) => handleValueChange(e.target.value)}
          style={{ width: '100%', minWidth: 200, color: 'black' }}
        />
      );
    }

    return (
      <Select
        mode={selectedOperatorMeta.multi ? 'multiple' : undefined}
        allowClear
        style={{ width: '100%', minWidth: 200 }}
        placeholder="Select value"
        value={values}
        options={valueOptions}
        onChange={(val) => handleValueChange(val)}
        filterOption={(input, option) =>
          (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
        }
      />
    );
  };

  return (
    <Row gutter={8} align="middle" wrap={false} style={{ marginBottom: 8 }}>
      <Col>
        <Select
          style={{ width: 180 }}
          placeholder="Dimension"
          options={dimensions.map(d => ({ ...d, disabled: disabledDimensions.includes(d.value) }))}
          value={dimension}
          onChange={handleDimensionChange}
          showSearch
          optionFilterProp="label"
          filterOption={(input, option) =>
            String(option?.label ?? '')
              .toLowerCase()
              .includes(input.trim().toLowerCase())
          }
        />
      </Col>
      <Col>
        <Select
          style={{ width: 160 }}
          placeholder="Operator"
          options={operatorOptions.map(({ label, value }) => ({ label, value }))}
          value={operator}
          onChange={handleOperatorChange}
          disabled={!dimension}
        />
      </Col>
      {operator && (
        <Col flex="auto">
          {renderValueInput()}
        </Col>
      )}
      <Col>
        <Button type="text" icon={<DeleteOutlined />} onClick={() => onRemove(filter.id)} />
      </Col>
      {isApplyToAllOptionVisible && (
        <Col>
          <Tooltip title={canApplyToAll ? "Apply to all charts" : "Complete the filter to apply to all"}>
            <Button type="text" icon={<CopyOutlined />} onClick={handleApplyToAll} disabled={!canApplyToAll} />
          </Tooltip>
        </Col>
      )}
    </Row>
  );
};

const FilterBuilder = forwardRef(({
  dimensions = [],
  filterConfig = FILTERS,
  fetchValueOptions,
  onFiltersChange,
  disabledDimensions = [],
  initialFilters,
  onApplyFilterToAll,
  enableApplyToAll = false,
  showCard = true,
}, ref) => {
  const normalizeFilters = (filtersSource) => (Array.isArray(filtersSource) ? filtersSource : []);

  const [filters, setFilters] = useState(() => normalizeFilters(initialFilters));

  useEffect(() => {
    if (initialFilters !== undefined) {
      setFilters(normalizeFilters(initialFilters));
    }
  }, [initialFilters]);

  const updateFilter = (updated) => {
    const newFilters = filters.map(f => (f.id === updated.id ? updated : f));
    setFilters(newFilters);
    if (onFiltersChange) onFiltersChange(newFilters);
  };

  const addFilter = () => {
    const newFilter = initialFilter();
    const newFilters = [...filters, newFilter];
    setFilters(newFilters);
    if (onFiltersChange) onFiltersChange(newFilters);
  };

  const isFilterComplete = (f) => {
    if (!f.dimension || !f.operator) return false;
    if (Array.isArray(f.values)) return f.values.length > 0;
    return !!f.values;
  };

  const canAdd = filters.length === 0 || filters.every(isFilterComplete);

  const removeFilter = (id) => {
    const newFilters = filters.filter(f => f.id !== id);
    setFilters(newFilters);
    if (onFiltersChange) onFiltersChange(newFilters);
  };

  // Expose API
  useImperativeHandle(ref, () => ({
    getFilters: () => filters.filter(isFilterComplete),
    clearFilters: () => setFilters([]),
    removeFiltersByDimensions: (dimensions) => {
      const newFilters = filters.filter(f => !dimensions.includes(f.dimension));
      if (newFilters.length === filters.length) return;
      setFilters(newFilters);
      if (onFiltersChange) onFiltersChange(newFilters);
    },
  }), [filters, onFiltersChange]);


  const cardTitle = filters.length > 0 ? 'Filters' : undefined;

  const content = (
    <>
      {filters.map(f => (
        <FilterRow
          key={f.id}
          filter={f}
          dimensions={dimensions}
          filterConfig={filterConfig}
          fetchValueOptions={fetchValueOptions}
          onChange={updateFilter}
          onRemove={removeFilter}
          onApplyToAll={onApplyFilterToAll}
          showApplyToAll={enableApplyToAll}
          disabledDimensions={disabledDimensions}
        />
      ))}
      <Button type="dashed" icon={<PlusOutlined />} onClick={addFilter} style={{ width: '100%' }} disabled={!canAdd}>
        Add Filter
      </Button>
    </>
  );

  if (!showCard) {
    return content;
  }

  return (
    <Card size="medium" bordered style={{ borderRadius: 0 }} styles={{ body: { padding: 12 } }} title={cardTitle}>
      {content}
    </Card>
  );
});

export default FilterBuilder; 
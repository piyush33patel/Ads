const escapeCsvValue = (val) => {
  const str = String(val ?? '');
  if (str.includes(',') || str.includes('"') || str.includes('\n')) {
    return `"${str.replace(/"/g, '""')}"`;
  }
  return str;
};

const OPERATOR_LABELS = {
  isAnyOf: 'is any of',
  isNoneOf: 'is none of',
  contains: 'contains',
  doesNotContains: 'does not contain',
};

const formatFilters = (filters) => {
  if (!filters || filters.length === 0) return 'None';
  return filters
    .map((f) => {
      const opLabel = OPERATOR_LABELS[f.operator] || f.operator;
      const val = f.values
        ? (Array.isArray(f.values) ? f.values.join(', ') : f.values)
        : f.pattern || '';
      return `${f.dimension} ${opLabel} ${val}`;
    })
    .filter(Boolean)
    .join('; ');
};

export const buildCsvMetadata = ({ reportName, metrics, dimensions, dateFrom, dateTo, filters }) => {
  const meta = [];
  if (reportName) meta.push(['Report', reportName]);
  if (metrics) meta.push(['Metrics', metrics]);
  if (dimensions) meta.push(['Dimensions', dimensions]);
  if (dateFrom && dateTo) meta.push(['Duration', `${dateFrom} to ${dateTo}`]);
  meta.push(['Filters', formatFilters(filters)]);
  return meta;
};

export const downloadCsv = (headers, rows, filename, metadata = []) => {
  const metaLines = metadata.map(([key, value]) => `${escapeCsvValue(key)},${escapeCsvValue(value)}`);
  const lines = [
    ...metaLines,
    ...(metaLines.length > 0 ? [''] : []),
    headers.map(escapeCsvValue).join(','),
    ...rows.map((row) => row.map(escapeCsvValue).join(',')),
  ];
  const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = filename;
  link.click();
  URL.revokeObjectURL(link.href);
};

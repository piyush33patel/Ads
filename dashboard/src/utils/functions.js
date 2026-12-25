import { getAllDimensions, getAllMetrics } from '../constants/reports';

const allDims = getAllDimensions(true, false);
const dimensionMap = allDims.reduce((acc, curr) => ({ ...acc, [curr.value]: curr.label }), {});

const allMetricsList = getAllMetrics(true, false);
const metricMap = allMetricsList.reduce((acc, curr) => ({ ...acc, [curr.value]: curr.label }), {});

const getLabel = (key) => dimensionMap[key] || metricMap[key] || key;

/**
 * Returns the unique intersection of two string arrays.
 *
 * @param {string[]} a
 * @param {string[]} b
 * @returns {string[]}   // unique values present in both arrays
 */
export function intersect(a, b) {
  const setB = new Set(b);
  return [...new Set(a)]
    .filter(x => setB.has(x));
}

export function difference(a, b) {
  const setB = new Set(b);
  return [...new Set(a)].filter(x => !setB.has(x));
}

export function getShortNumber(num) {
  num = Number(num);
  const BILLION = 1_000_000_000;
  const MILLION = 1_000_000;
  const THOUSAND = 1_000;
  if (num >= BILLION) {
    num /= BILLION;
    num = num.toFixed(1) + "B";
  } else if (num >= MILLION) {
    num /= MILLION;
    num = num.toFixed(1) + "M";
  } else if (num >= THOUSAND) {
    num /= THOUSAND;
    num = num.toFixed(1) + "K";
  } else {
    num = num.toFixed(2);
  }
  return num;
}


const normalizeColumnOrder = (columnOrder = []) => {
  if (!Array.isArray(columnOrder)) return [];
  return columnOrder
    .map((item) => {
      if (!item) return null;
      if (typeof item === 'string') return item;
      if (typeof item === 'object' && item.id) return item.id;
      return null;
    })
    .filter(Boolean)
    .map((fieldId) => {
      const [, fieldKey] = fieldId.split(':');
      return fieldKey || fieldId;
    });
};

/**
 * Builds the ordered export rows shared by the CSV and Google Sheets exports.
 *
 * @param {object[]} data        Analytics row objects.
 * @param {Array} columnOrder    Preferred column order (strings or `{ id }`).
 * @returns {{ orderedKeys: string[], rows: Array<Array> }}
 *          `rows` includes the label header row first; cell values are raw
 *          (numbers stay numbers, null/undefined become '').
 */
export function buildExportRows(data, columnOrder = []) {
  if (!Array.isArray(data) || data.length === 0) {
    return { orderedKeys: [], rows: [] };
  }
  const allKeys = Array.from(
    data.reduce((set, row) => {
      Object.keys(row).forEach(key => set.add(key));
      return set;
    }, new Set())
  );

  const preferredKeys = normalizeColumnOrder(columnOrder);
  const orderedKeys = [
    ...preferredKeys.filter((key) => allKeys.includes(key)),
    ...allKeys.filter((key) => !preferredKeys.includes(key))
  ];

  const rows = [
    orderedKeys.map(getLabel),
    ...data.map(row =>
      orderedKeys.map(key => {
        const value = row[key];
        if (value === null || value === undefined) return '';
        if (typeof value === 'number') return value;
        return String(value);
      })
    )
  ];

  return { orderedKeys, rows };
}

/**
 * Builds the `[{ key, label }]` column list for the backend Sheets export from
 * the same columnOrder queue the table/CSV use (strings or `{ id }` entries
 * shaped `dimension:foo` / `metric:bar`).
 */
export function buildSheetsColumns(columnOrder = []) {
  return normalizeColumnOrder(columnOrder).map((key) => ({ key, label: getLabel(key) }));
}

export function exportCsv(data, columnOrder = []) {
  if (!Array.isArray(data) || data.length === 0) {
    return false;
  }

  const { orderedKeys, rows } = buildExportRows(data, columnOrder);

  const csvContent = "data:text/csv;charset=utf-8," +
    rows
      .map(row => row.map(value => `"${String(value).replace(/"/g, '""')}"`).join(","))
      .join("\n");
  const encodedUri = encodeURI(csvContent);
  const link = document.createElement("a");
  link.setAttribute("href", encodedUri);
  link.setAttribute("download", `report-${orderedKeys.join('-')}-${Date.now()}.csv`);
  document.body.appendChild(link);
  link.click();
  return true;
}
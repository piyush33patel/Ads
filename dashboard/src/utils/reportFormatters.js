import {
  REPORT_TYPES,
  getAllDimensions,
  getAllMetrics,
  FILTER_OPERATOR
} from '../constants/reports';

// Build dictionaries for quick lookups
const reportTypeMap = REPORT_TYPES.reduce((acc, curr) => ({ ...acc, [curr.value]: curr.label }), {});

const allDims = getAllDimensions(true, false);
const dimensionMap = allDims.reduce((acc, curr) => ({ ...acc, [curr.value]: curr.label }), {});

const allMetricsList = getAllMetrics(true, false);
const metricMap = allMetricsList.reduce((acc, curr) => ({ ...acc, [curr.value]: curr.label }), {});

const operatorMap = Object.values(FILTER_OPERATOR).reduce((acc, curr) => ({ ...acc, [curr.value]: curr.label }), {});

const regionNames = new Intl.DisplayNames(['en'], { type: 'region' });

export const formatReportType = (value) => reportTypeMap[value] || value;
export const formatDimension = (value) => dimensionMap[value] || value;
export const formatMetric = (value) => metricMap[value] || value;
export const formatOperator = (value) => operatorMap[value] || value;

export const formatFilterValue = (dimension, value) => {
  if (dimension === 'country' && typeof value === 'string' && value.length === 2) {
    try {
      return regionNames.of(value.toUpperCase()) || value;
    } catch (e) {
      return value;
    }
  }
  return value;
};

// Formats YYYY-MM-DD to MM/DD/YYYY
export const formatDateString = (dateStr) => {
  if (!dateStr) return dateStr;
  // If it's a known string like "today", return it as is or capitalized
  if (dateStr === 'today' || dateStr === 'yesterday') {
    return dateStr.charAt(0).toUpperCase() + dateStr.slice(1);
  }
  
  const parts = dateStr.split('-');
  if (parts.length === 3 && parts[0].length === 4) {
    return `${parts[1]}/${parts[2]}/${parts[0]}`;
  }
  return dateStr; // fallback
};

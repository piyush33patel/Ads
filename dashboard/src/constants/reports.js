import { REPORT_TYPE_VALUES, DIMENSION_CONFIG, METRIC_CONFIG } from './reportCompatibility';

export const DOMAINS = [
];

export const REPORT_TYPES = [
  { value: "prebid", label: "Header bidding" },
  { value: "adx", label: "Adx" },
  { value: "aps", label: "Amazon" },
  { value: "open_bidding", label: "Open Bidding" },
];

export const DATE_RANGES = [
  { value: "today", label: "Today" },
  { value: "yesterday", label: "Yesterday" },
  { value: "month-to-date", label: "Month To Date" },
  { value: "last-7-days", label: "Last 7 days" },
  { value: "last-to-last-7-days", label: "Last to Last 7 days" },
  { value: "last-14-days", label: "Last 14 days" },
  { value: "last-30-days", label: "Last 30 days" },
  { value: "last-to-last-30-days", label: "Last to Last 30 days" },
  { value: "last-month", label: "Last month" },
  { value: "last-to-last-month", label: "Last to Last month" },
  { value: "custom-date-range", label: "Custom Date Range" },
];

// Scheduled report limits
export const MAX_SCHEDULES_PER_USER = 5;
export const MAX_SCHEDULE_RECIPIENTS = 10;

// Selecting many dimensions (or a high-cardinality one alongside others) can produce a report too
// large to deliver by email. Used to warn before scheduling.
export const HIGH_CARDINALITY_DIMENSIONS = ['country', 'adUnit', 'bidderCode'];
export const HEAVY_SCHEDULE_DIMENSION_COUNT = 4;

// Date-range presets allowed for scheduled reports.
export const ALLOWED_SCHEDULE_DATE_RANGES = [
  { value: "yesterday", label: "Yesterday" },
  { value: "last_7_days", label: "Last 7 days" },
  { value: "last_14_days", label: "Last 14 days" },
  { value: "month_to_date", label: "Month-to-date" },
  { value: "last_30_days", label: "Last 30 days" },
  { value: "last_month", label: "Last month" },
];

export const TIME_ZONES = [
  { value: "-0700", label: "UTC-7" },
  { value: "-0400", label: "UTC-4" },
  { value: "+0000", label: "UTC+0" },
  { value: "+0100", label: "UTC+1" },
  { value: "+0530", label: "UTC+5:30" },
];

// ── Legacy per-report catalogs, derived from the declarative configs in
// `./reportCompatibility.js` (single source of truth). ─────────────────────
const toOptions = (config, report, adminOnly) =>
  Object.entries(config)
    .filter(([, c]) => c.reports.includes(report) && !!c.adminOnly === adminOnly)
    .map(([value, { label }]) => ({ value, label }));

export const DIMENSIONS = Object.fromEntries(
  REPORT_TYPE_VALUES.map(r => [r, toOptions(DIMENSION_CONFIG, r, false)])
);

export const ADMIN_ONLY_DIMENSIONS = Object.fromEntries(
  REPORT_TYPE_VALUES.map(r => [r, toOptions(DIMENSION_CONFIG, r, true)])
);

// Deduplicate and sort ALL_DIMENSIONS by label ascending
export const ALL_DIMENSIONS = (() => {
  const allDimensionsMap = new Map();
  [...DIMENSIONS.prebid, ...DIMENSIONS.adx,].forEach(dim => {
    if (!allDimensionsMap.has(dim.value)) {
      allDimensionsMap.set(dim.value, dim);
    }
  });
  return Array.from(allDimensionsMap.values()).sort((a, b) =>
    a.label.localeCompare(b.label)
  );
})();

export const FILTER_OPERATOR = {
  isAnyOf: { value: "isAnyOf", label: "is any of" },
  isNoneOf: { value: "isNoneOf", label: "is none of" },

  contains: { value: "contains", label: "contains" },
  doesNotContains: { value: "doesNotContains", label: "does not contains" },

  between: { value: "between", label: "between (inclusive)" },
};

export const FILTERS = [
  { dimensionValue: "adUnit", dimensionLabel: "Ad unit", operators: [FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
  { dimensionValue: "bidderCode", dimensionLabel: "Bidder", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf, FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
  // { dimensionValue: "browserCategory", dimensionLabel: "Browser category", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
  { dimensionValue: "country", dimensionLabel: "Country", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
  // { dimensionValue: "deviceCategory", dimensionLabel: "Device category", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
  { dimensionValue: "domain", dimensionLabel: "Domain", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
  { dimensionValue: "mediaType", dimensionLabel: "Media type", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
  // { dimensionValue: "operatingSystem", dimensionLabel: "Operating system", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
  { dimensionValue: "size", dimensionLabel: "Rendered size", operators: [FILTER_OPERATOR.contains] },
  // { dimensionValue: "refreshCount", dimensionLabel: "Ad refresh count", operators: [FILTER_OPERATOR.between] },


];

export const PREBID_INSIGHTS_FILTERS = {
  dailyPerformance: {
    title: 'Request & Response Trend',
    dimensions: [
      { dimensionValue: "domain", dimensionLabel: "Domain", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
      { dimensionValue: "adUnit", dimensionLabel: "Ad unit", operators: [FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
      { dimensionValue: "country", dimensionLabel: "Country", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
    ]
  },
  bidderPerformance: {
    title: 'Bidder insights & Bidder responses',
    dimensions: [
      { dimensionValue: "domain", dimensionLabel: "Domain", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
      { dimensionValue: "bidderCode", dimensionLabel: "Bidder", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf, FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
      { dimensionValue: "mediaType", dimensionLabel: "Media type", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
      { dimensionValue: "adUnit", dimensionLabel: "Ad unit", operators: [FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
      { dimensionValue: "country", dimensionLabel: "Country", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
    ]
  },
  timeToRespond: {
    title: 'Time to respond',
    dimensions: [
      { dimensionValue: "domain", dimensionLabel: "Domain", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
      { dimensionValue: "bidderCode", dimensionLabel: "Bidder", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf, FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
      { dimensionValue: "mediaType", dimensionLabel: "Media type", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
      { dimensionValue: "adUnit", dimensionLabel: "Ad unit", operators: [FILTER_OPERATOR.contains, FILTER_OPERATOR.doesNotContains] },
      { dimensionValue: "country", dimensionLabel: "Country", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
    ]
  },
  userIds: {
    title: 'User ID module performance',
    dimensions: [
      { dimensionValue: "domain", dimensionLabel: "Domain", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] },
      { dimensionValue: "country", dimensionLabel: "Country", operators: [FILTER_OPERATOR.isAnyOf, FILTER_OPERATOR.isNoneOf] }
    ]
  }
};

export const METRICS = Object.fromEntries(
  REPORT_TYPE_VALUES.map(r => [r, toOptions(METRIC_CONFIG, r, false)])
);

export const ADMIN_ONLY_METRICS = Object.fromEntries(
  REPORT_TYPE_VALUES.map(r => [r, toOptions(METRIC_CONFIG, r, true)])
);

export const getAllDimensions = (isAdmin = false, isPublisherMode = false) => {
  const allDims = { ...DIMENSIONS };

  if (isAdmin && !isPublisherMode) {
    allDims.prebid = [...DIMENSIONS.prebid, ...ADMIN_ONLY_DIMENSIONS.prebid];
    allDims.adx = [...DIMENSIONS.adx, ...ADMIN_ONLY_DIMENSIONS.adx];
    allDims.aps = [...DIMENSIONS.aps, ...ADMIN_ONLY_DIMENSIONS.aps];
    allDims.open_bidding = [...DIMENSIONS.open_bidding, ...ADMIN_ONLY_DIMENSIONS.open_bidding];
  }

  const allDimsMap = new Map();
  [...allDims.prebid, ...allDims.adx].forEach(dim => {
    if (!allDimsMap.has(dim.value)) {
      allDimsMap.set(dim.value, dim);
    }
  });
  return Array.from(allDimsMap.values()).sort((a, b) =>
    a.label.localeCompare(b.label)
  );
};

export const getAllMetrics = (isAdmin = false, isPublisherMode = false) => {
  const allMetrics = { ...METRICS };

  if (isAdmin && !isPublisherMode) {
    allMetrics.prebid = [...METRICS.prebid, ...ADMIN_ONLY_METRICS.prebid];
    allMetrics.adx = [...METRICS.adx, ...ADMIN_ONLY_METRICS.adx];
    allMetrics.aps = [...METRICS.aps, ...ADMIN_ONLY_METRICS.aps];
    allMetrics.open_bidding = [...METRICS.open_bidding, ...ADMIN_ONLY_METRICS.open_bidding];
  }

  const allMetricsMap = new Map();
  [...allMetrics.prebid, ...allMetrics.adx, ...allMetrics.aps].forEach(metric => {
    if (!allMetricsMap.has(metric.value)) {
      allMetricsMap.set(metric.value, metric);
    }
  });
  return Array.from(allMetricsMap.values());
};
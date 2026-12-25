// ─── Bidder-code sets ─────────────────────────────────────────────────────────

export const ADX_CODES          = new Set(['adx']);
export const AMAZON_CODES       = new Set(['amazon', 'aps']);
export const OPEN_BIDDING_CODES = new Set(['open bidding', 'open_bidding', 'openbidding']);

// ─── Report-type ordering & colours ──────────────────────────────────────────

export const REPORT_TYPE_ORDER = ['Prebid', 'Adx', 'Others'];

export const REPORT_TYPE_COLORS = {
  Adx:            '#2563EB',
  Others:         '#06B6D4',
  Prebid:         '#1E3A8A',
};

// ─── Metric routing ───────────────────────────────────────────────────────────

/** Metric keys served by the OVERALL_PERFORMANCE storage type (need page/session context). */
export const OVERALL_METRIC_KEYS = new Set(['pageViews', 'sessions', 'netRpm', 'netRps', 'rpm', 'rps']);

// ─── Comparison date-range mapping ───────────────────────────────────────────

export const COMPARISON_DATE_RANGE_MAP = {
  YESTERDAY:     'SAME_DAY_LAST_WEEK',
  LAST_7_DAYS:   'LAST_TO_LAST_7_DAYS',
  LAST_30_DAYS:  'LAST_TO_LAST_30_DAYS',
  MONTH_TO_DATE: 'PREVIOUS_MONTH_TO_DATE',
  LAST_MONTH:    'PREVIOUS_LAST_MONTH',
};

export const COMPARISON_LABELS = {
  SAME_DAY_LAST_WEEK:     'Same day last week',
  LAST_TO_LAST_7_DAYS:    'Previous 7 days',
  LAST_TO_LAST_30_DAYS:   'Previous 30 days',
  PREVIOUS_MONTH_TO_DATE: 'Previous month to date',
  PREVIOUS_LAST_MONTH:    'Previous last month',
};

// ─── Metric tab config ────────────────────────────────────────────────────────

export const METRIC_CONFIG = [
  { key: 'impressions',  label: 'Impressions',   grossKey: null,      suffix: ''  },
  { key: 'pageViews',    label: 'Page Views',    grossKey: null,      suffix: ''  },
  { key: 'sessions',     label: 'Sessions',      grossKey: null,      suffix: ''  },
  { key: 'netRevenue',   label: 'Net Revenue',   grossKey: 'revenue', grossLabel: 'Revenue', prefix: '$', suffix: '' },
  { key: 'netCpm',       label: 'Net CPM',       grossKey: 'cpm',     grossLabel: 'CPM',     prefix: '$', suffix: '' },
  { key: 'netRpm',       label: 'Net RPM',       grossKey: 'rpm',     grossLabel: 'RPM',     prefix: '$', suffix: '' },
  { key: 'netRps',       label: 'Net RPS',       grossKey: 'rps',     grossLabel: 'RPS',     prefix: '$', suffix: '' },
  { key: 'pageDensity',  label: 'Page Density',  grossKey: null,      suffix: ''  },
  { key: 'fillRate',     label: 'Fill Rate',     grossKey: null,      suffix: '%', adminOnly: true },
];

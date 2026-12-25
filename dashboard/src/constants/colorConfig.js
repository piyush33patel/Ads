const STORAGE_KEY = 'prebid_insights_color_config';

const DEFAULT_COLOR_CONFIG = {
  prebidDensity: [
    { min: 0, max: 1, color: '#ff4d4f' },
    { min: 1.01, max: 4, color: '#faad14' },
    { min: 4.01, max: 100, color: '#52c41a' },
  ],
  requestShare: [],
  responseShare: [],
  impressionShare: [],
  bidRate: [
    { min: 0, max: 4, color: '#ff4d4f' },
    { min: 4.01, max: 30, color: '#faad14' },
    { min: 30.01, max: 100, color: '#52c41a' },
  ],
  winRate: [
    { min: 0, max: 4, color: '#ff4d4f' },
    { min: 4.01, max: 30, color: '#faad14' },
    { min: 30.01, max: 100, color: '#52c41a' },
  ],
  avgTimeToRespond: [
    { min: 0, max: 1700, color: '#52c41a' },
    { min: 1701, max: 2000, color: '#faad14' },
    { min: 2001, max: 10000, color: '#ff4d4f' },
  ],
  coverage: [
    { min: 0, max: 20, color: '#ff4d4f' },
    { min: 20, max: 50, color: '#faad14' },
    { min: 50, max: 100, color: '#52c41a' },
  ],
};

const METRIC_GROUPS = [
  {
    label: 'Request & Response Trend',
    metrics: [
      { key: 'prebidDensity', label: 'Prebid Density' },
    ],
  },
  {
    label: 'Bidder Insights',
    metrics: [
      { key: 'requestShare', label: 'Request Share (%)' },
      { key: 'responseShare', label: 'Response Share (%)' },
      { key: 'impressionShare', label: 'Impression Share (%)' },
      { key: 'bidRate', label: 'Bid Rate (%)' },
      { key: 'winRate', label: 'Win Rate (%)' },
    ],
  },
  {
    label: 'Time to Respond',
    metrics: [
      { key: 'avgTimeToRespond', label: 'Avg Time to Respond (ms)' },
    ],
  },
  {
    label: 'User ID Module',
    metrics: [
      { key: 'coverage', label: 'Coverage (%)' },
    ],
  },
];

function getColorForValue(value, ranges) {
  if (!ranges || ranges.length === 0) return undefined;
  for (const range of ranges) {
    if (value >= range.min && value <= range.max) {
      return range.color;
    }
  }
  return undefined;
}

function loadColorConfig() {
  try {
    const stored = localStorage.getItem(STORAGE_KEY);
    if (stored) {
      return { ...DEFAULT_COLOR_CONFIG, ...JSON.parse(stored) };
    }
  } catch (_) {
    // ignore corrupt data
  }
  return { ...DEFAULT_COLOR_CONFIG };
}

function saveColorConfig(config) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(config));
}

export {
  DEFAULT_COLOR_CONFIG,
  METRIC_GROUPS,
  STORAGE_KEY,
  getColorForValue,
  loadColorConfig,
  saveColorConfig,
};

/**
 * Declarative compatibility catalog for the Reports form.
 *
 * Everything the disabled-fields logic needs is declared here as data:
 *  - DIMENSION_CONFIG: for each dimension, which report types it supports.
 *  - METRIC_CONFIG: for each metric, which report types AND which dimensions
 *    it supports.
 *
 * Conventions:
 *  - `adminOnly: true` — only offered to admins outside publisher mode
 *    (replaces the old ADMIN_ONLY_DIMENSIONS / ADMIN_ONLY_METRICS maps).
 *  - Metric `dimensions` omitted — the metric is compatible with EVERY
 *    dimension. When declared, it is a whitelist: the metric is disabled as
 *    soon as any selected dimension is not in the list. New dimensions are
 *    therefore incompatible with restricted metrics until explicitly added.
 *
 * The legacy per-report exports (DIMENSIONS, METRICS, ADMIN_ONLY_*) in
 * `./reports.js` are derived from these configs — this file is the single
 * source of truth and must stay aligned with the backend Athena queries.
 */

export const REPORT_TYPE_VALUES = ['prebid', 'adx', 'aps', 'open_bidding', 'prebid_insights'];

const ALL_REPORTS = ['prebid', 'adx', 'aps', 'open_bidding', 'prebid_insights'];
const MAIN_REPORTS = ['prebid', 'adx', 'aps', 'open_bidding'];

export const DIMENSION_CONFIG = {
  adUnit:          { label: 'Ad unit',          reports: ALL_REPORTS },
  bidderCode:      { label: 'Bidder',           reports: ALL_REPORTS },
  country:         { label: 'Country',          reports: ALL_REPORTS },
  date:            { label: 'Date',             reports: ALL_REPORTS },
  demandOwnership: { label: 'Demand ownership', reports: MAIN_REPORTS },
  deviceCategory:  { label: 'Device Category',  reports: ['prebid', 'adx', 'prebid_insights'] },
  operatingSystem: { label: 'Operating system', reports: ['prebid', 'adx', 'prebid_insights'] },
  browserCategory: { label: 'Browser Category', reports: ['prebid', 'adx', 'prebid_insights'] },
  hour:            { label: 'Hour',             reports: ['prebid', 'prebid_insights'] },
  domain:          { label: 'Domain',           reports: ALL_REPORTS },
  mediaType:       { label: 'Media type',       reports: ['prebid', 'prebid_insights'] },
  month:           { label: 'Month',            reports: ALL_REPORTS },
  refreshCount:    { label: 'Ad refresh',       reports: ['prebid', 'prebid_insights'] },
  size:            { label: 'Rendered size',    reports: ['prebid', 'prebid_insights'] },
  userId:          { label: 'User ID',          reports: ['prebid_insights'] },
  client:          { label: 'Client',           reports: MAIN_REPORTS, adminOnly: true },
  accountManager:  { label: 'Account manager',  reports: MAIN_REPORTS, adminOnly: true },
};

// ── Shared metric→dimension compatibility lists ────────────────────────────
// Page-view based metrics only exist at these granularities.
const PAGE_VIEW_DIMS = ['domain', 'client', 'country', 'date', 'hour', 'month', 'deviceCategory', 'operatingSystem', 'browserCategory'];
// Ad-request based metrics (requests happen before bidding, so no
// bidder/demand-ownership breakdowns; no mediaType/size/refresh either).
const AD_REQUEST_DIMS = ['adUnit', 'browserCategory', 'country', 'client', 'domain', 'date', 'deviceCategory', 'hour', 'month', 'operatingSystem'];
// Extrapolated ad requests support every dimension except the bidding ones.
const EXTRAPOLATED_AD_REQUEST_DIMS = Object.keys(DIMENSION_CONFIG).filter(
  d => !['bidderCode', 'demandOwnership'].includes(d)
);

export const METRIC_CONFIG = {
  // ── base metrics ──
  pageViews:    { label: 'Page views',   reports: MAIN_REPORTS, dimensions: [...PAGE_VIEW_DIMS, 'accountManager'] },
  // Sessions support account manager but are not available at hour granularity.
  sessions:     { label: 'Sessions',     reports: MAIN_REPORTS, dimensions: [...PAGE_VIEW_DIMS, 'accountManager'].filter(d => d !== 'hour') },
  impressions:  { label: 'Impressions',  reports: MAIN_REPORTS },
  pageDensity:  { label: 'Page density', reports: MAIN_REPORTS, dimensions: PAGE_VIEW_DIMS },
  netCpm:       { label: 'Net CPM',      reports: MAIN_REPORTS },
  netPageRpm:   { label: 'Net Page RPM', reports: MAIN_REPORTS, dimensions: PAGE_VIEW_DIMS },
  netRps:       { label: 'Net RPS',      reports: MAIN_REPORTS, dimensions: PAGE_VIEW_DIMS },
  netRevenue:   { label: 'Net Revenue',  reports: MAIN_REPORTS },
  viewability:  { label: 'Viewability',  reports: ['adx'] },

  // ── admin-only ──
  cpm:           { label: 'CPM',             reports: MAIN_REPORTS, adminOnly: true },
  pageRpm:       { label: 'Page RPM',        reports: MAIN_REPORTS, adminOnly: true, dimensions: PAGE_VIEW_DIMS },
  rps:           { label: 'RPS',             reports: MAIN_REPORTS, adminOnly: true, dimensions: PAGE_VIEW_DIMS },
  revenue:       { label: 'Revenue',         reports: MAIN_REPORTS, adminOnly: true },
  timeToRespond: { label: 'Time to respond', reports: ['prebid'],   adminOnly: true },
  extrapolatedAdRequests: { label: 'Ad requests*', reports: MAIN_REPORTS, adminOnly: true, dimensions: EXTRAPOLATED_AD_REQUEST_DIMS },
  fillRate:      { label: 'Fill rate',       reports: MAIN_REPORTS, adminOnly: true, dimensions: AD_REQUEST_DIMS },
  refreshRate:   { label: 'Refresh rate',    reports: ['prebid'],   adminOnly: true, dimensions: AD_REQUEST_DIMS },

  // ── prebid_insights ──
  adRequests:        { label: 'Ad requests',         reports: ['prebid_insights'], dimensions: AD_REQUEST_DIMS },
  bidDensity:        { label: 'Bid density',         reports: ['prebid_insights'] },
  bidRate:           { label: 'Bid rate',            reports: ['prebid_insights'] },
  bidRequests:       { label: 'Bid requests',        reports: ['prebid_insights'] },
  bidResponses:      { label: 'Bid responses',       reports: ['prebid_insights'] },
  userIdSent:        { label: 'User ID sent',        reports: ['prebid_insights'] },
  p90TimeToRespond:  { label: 'P90 time to respond', reports: ['prebid_insights'] },
  p95TimeToRespond:  { label: 'P95 time to respond', reports: ['prebid_insights'] },
  p99TimeToRespond:  { label: 'P99 time to respond', reports: ['prebid_insights'] },
  avgTimeToRespond:  { label: 'Avg time to respond', reports: ['prebid_insights'] },
  winRate:           { label: 'Win rate',            reports: ['prebid_insights'] },
};

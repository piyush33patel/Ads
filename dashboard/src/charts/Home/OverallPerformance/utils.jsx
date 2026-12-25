import {
  ADX_CODES,
  AMAZON_CODES,
  OPEN_BIDDING_CODES,
  REPORT_TYPE_ORDER,
  REPORT_TYPE_COLORS,
} from './constants';

// ─── Math helpers ─────────────────────────────────────────────────────────────

export const r2 = (n) => parseFloat(Number(n).toFixed(2));
// export const r2 = (n) => Number(Number(n).toFixed(2));

/**
 * Adds derived rate metrics (CPM, RPM, RPS, pageDensity, fillRate) to an
 * aggregated row that already contains impressions, pageViews, sessions,
 * netRevenue, revenue, and _adRequests (back-calculated total ad requests).
 */
export const deriveRates = (row) => ({
  ...row,
  netRevenue: r2(row.netRevenue),
  revenue:    r2(row.revenue),
  netCpm:       row.impressions   > 0 ? r2((row.netRevenue / row.impressions) * 1000) : 0,
  cpm:          row.impressions   > 0 ? r2((row.revenue    / row.impressions) * 1000) : 0,
  netRpm:       row.pageViews     > 0 ? r2((row.netRevenue / row.pageViews)  * 1000) : 0,
  rpm:          row.pageViews     > 0 ? r2((row.revenue    / row.pageViews)  * 1000) : 0,
  netRps:       row.sessions      > 0 ? r2((row.netRevenue / row.sessions)   * 1000) : 0,
  rps:          row.sessions      > 0 ? r2((row.revenue    / row.sessions)   * 1000) : 0,
  pageDensity:  row.pageViews     > 0 ? r2(row.impressions / row.pageViews)          : 0,
  fillRate:     (row._adRequests ?? 0) > 0 ? r2((row.impressions / row._adRequests) * 100) : 0,
});

// ─── Bidder grouping ──────────────────────────────────────────────────────────

export function getBidderReportType(bidderCode) {
  if (!bidderCode) return 'Prebid';
  const code = String(bidderCode).toLowerCase();
  if (ADX_CODES.has(code))          return 'Adx';
  if (AMAZON_CODES.has(code) || OPEN_BIDDING_CODES.has(code)) return 'Others';
  return 'Prebid';
}

// ─── Formatting ───────────────────────────────────────────────────────────────

export function formatMetricValue(key, value) {
  if (value == null || isNaN(value)) return '—';
  if (key === 'impressions' || key === 'pageViews' || key === 'sessions') {
    if (value >= 1e6) return `${(value / 1e6).toFixed(1)}M`;
    if (value >= 1e3) return `${(value / 1e3).toFixed(1)}k`;
    return String(Math.round(value));
  }
  if (value >= 1e6) return `${(value / 1e6).toFixed(2)}M`;
  if (value >= 1e3) return `${(value / 1e3).toFixed(2)}k`;
  return value.toFixed(2);
}

/**
 * Convert input to a string with exactly 2 decimals using string truncation
 * (no rounding). Examples: 12 -> "12.00", 12.3 -> "12.30", 12.345 -> "12.34".
 */
export function toTwoDecimalString(value) {
  if (value == null || value === '' || Number.isNaN(Number(value))) return '0.00';

  const raw = String(value);
  const [intPart, decimalPart = ''] = raw.split('.');

  if (decimalPart.length === 0) return `${intPart}.00`;
  if (decimalPart.length === 1) return `${intPart}.${decimalPart}0`;
  return `${intPart}.${decimalPart.slice(0, 2)}`;
}

const REVENUE_METRICS = new Set(['netRevenue', 'revenue', 'netCpm', 'cpm', 'netRpm', 'rpm', 'netRps', 'rps']);
const COUNT_METRICS = new Set(['impressions', 'pageViews', 'sessions']);
const PERCENT_METRICS = new Set(['fillRate']);

function addCommas(str) {
  const [intPart, decPart] = str.split('.');
  const withCommas = intPart.replace(/\B(?=(\d{3})+(?!\d))/g, ',');
  return decPart != null ? `${withCommas}.${decPart}` : withCommas;
}

function formatTooltipValueByMetric(metricKey, value) {
  if (COUNT_METRICS.has(metricKey)) {
    const num = Number(value);
    if (Number.isNaN(num)) return '0';
    return addCommas(String(Math.trunc(num)));
  }
  const formatted = addCommas(toTwoDecimalString(value));
  if (REVENUE_METRICS.has(metricKey)) return `$${formatted}`;
  if (PERCENT_METRICS.has(metricKey)) return `${formatted}%`;
  return formatted;
}

// ─── Chart config builder ─────────────────────────────────────────────────────

const BASE_STYLE = { radiusTopLeft: 3, radiusTopRight: 3, maxWidth: 22 };
const BASE_AXIS  = { x: { tickCount: 6 }, y: false };
const COMPARISON_LINE_STYLE = { lineDash: [6, 4], stroke: '#F5A623', lineWidth: 1.5 };

const getLabel = (activeYField) => {
  if (activeYField === 'netRevenue') return 'Net Revenue';
  if (activeYField === 'revenue') return 'Revenue';
  if (activeYField === 'netCpm') return 'Net CPM';
  if (activeYField === 'cpm') return 'CPM';
  if (activeYField === 'netRpm') return 'Net RPM';
  if (activeYField === 'rpm') return 'RPM';
  if (activeYField === 'netRps') return 'Net RPS';
  if (activeYField === 'rps') return 'RPS';
  if (activeYField === 'impressions') return 'Impressions';
  if (activeYField === 'pageViews') return 'Page Views';
  if (activeYField === 'sessions') return 'Sessions';
  if (activeYField === 'pageDensity') return 'Page Density';
  if (activeYField === 'fillRate') return 'Fill Rate';
  return activeYField;
};

function buildComparisonAnnotations(comparisonData, activeYField) {
  if (!comparisonData?.length) return {};
  return {
    annotations: [
      {
        type: 'line',
        data: comparisonData,
        xField: 'date',
        yField: activeYField,
        style: { ...COMPARISON_LINE_STYLE },
        axis: false,
      },
    ],
  };
}

function buildComparisonLookup(comparisonData) {
  if (!comparisonData?.length) return {};
  return Object.fromEntries(comparisonData.map((d) => [d.date, d]));
}

function formatComparisonDate(dateStr) {
  if (!dateStr) return '';
  return dateStr;
}

function renderComparisonRow(comparisonValue, activeYField, comparisonDate) {
  if (comparisonValue == null) return '';
  const formatted = formatTooltipValueByMetric(activeYField, comparisonValue);
  const dateLabel = comparisonDate ? formatComparisonDate(comparisonDate) : 'Prev. period';
  return `<div style="display:flex;justify-content:space-between;align-items:center;gap:24px;padding:4px 0;border-top:1px dashed #F5A623;margin-top:4px;padding-top:8px">
    <span style="display:flex;align-items:center;gap:6px">
      <span style="display:inline-block;width:14px;border-top:2px dashed #F5A623"></span>
      <span style="color:#F5A623">${dateLabel}</span>
    </span>
    <span style="font-weight:500;color:#F5A623">${formatted}</span>
  </div>`;
}

/**
 * Builds the @ant-design/plots Column config object.
 * All tabs render a simple date-wise column chart.
 * @param {object[]} chartData       - date-aggregated rows from OVERALL_PERFORMANCE
 * @param {string}   activeYField    - field name to plot on the y-axis
 * @param {object[]} comparisonData  - optional positionally-aligned comparison rows
 */
export function buildChartConfig(chartData, activeYField, comparisonData) {
  const compLookup = buildComparisonLookup(comparisonData);
  const label = getLabel(activeYField);

  return {
    data:    chartData,
    xField:  'date',
    yField:  activeYField,
    height:  440,
    autoFit: true,
    legend:  false,
    style:   { ...BASE_STYLE, fill: '#3D5AFE' },
    axis:    BASE_AXIS,
    tooltip: {
      title: (d) => d.date,
      items: [
        {
          channel: 'y',
          name: label,
          valueFormatter: (v) => formatTooltipValueByMetric(activeYField, v),
        },
      ],
    },
    interaction: {
      tooltip: {
        render: (_, { title, items }) => {
          const primaryValue = items?.[0]?.value ?? '';
          const compEntry = compLookup[title];
          const compRow = compEntry
            ? renderComparisonRow(compEntry[activeYField], activeYField, compEntry.comparisonDate)
            : '';

          return `<div style="padding:8px 12px;font-size:13px">
            <div style="margin-bottom:6px;color:#666">${title}</div>
            <div style="display:flex;justify-content:space-between;align-items:center;gap:24px;padding:4px 0">
              <span style="display:flex;align-items:center;gap:6px">
                <span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:#3D5AFE"></span>
                <span>${label}</span>
              </span>
              <span style="font-weight:500">${primaryValue}</span>
            </div>
            ${compRow}
          </div>`;
        },
      },
    },
    ...buildComparisonAnnotations(comparisonData, activeYField),
  };
}

export const STACKED_METRIC_KEYS = new Set(['impressions', 'netRevenue', 'revenue']);

export function buildStackedChartConfig(chartData, activeYField, comparisonData) {
  const colorRange = REPORT_TYPE_ORDER.map((key) => REPORT_TYPE_COLORS[key]);
  const tooltipOrder = { Others: 0, Adx: 1, Prebid: 2 };
  const compLookup = buildComparisonLookup(comparisonData);

  return {
    data:    chartData,
    xField: 'date',
    yField: activeYField,
    colorField: 'bidderCode',
    scale: {
      color: {
        domain: REPORT_TYPE_ORDER,
        range: colorRange,
      },
    },
    stack: true,

    height:  440,
    autoFit: true,
    legend:  false,
    style:   { ...BASE_STYLE },
    axis:    BASE_AXIS,
    tooltip: {
      title: (d) => d.date,
      items: [
        (datum) => ({
          name: datum.bidderCode,
          value: formatTooltipValueByMetric(activeYField, datum[activeYField]),
          color: REPORT_TYPE_COLORS[datum.bidderCode] ?? '#999',
        }),
      ],
    },
    interaction: {
      tooltip: {
        render: (_, { title, items }) => {
          const sorted = [...items].sort(
            (a, b) => (tooltipOrder[a?.name] ?? 99) - (tooltipOrder[b?.name] ?? 99),
          );
          const totalRaw = sorted.reduce((sum, item) => {
            const cleaned = String(item.value).replace(/[$,]/g, '');
            return sum + (Number(cleaned) || 0);
          }, 0);
          const totalFormatted = formatTooltipValueByMetric(activeYField, totalRaw);

          const rows = sorted
            .map(
              (item) =>
                `<div style="display:flex;justify-content:space-between;align-items:center;gap:24px;padding:4px 0">
                  <span style="display:flex;align-items:center;gap:6px">
                    <span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:${item.color || '#999'}"></span>
                    <span>${item.name}</span>
                  </span>
                  <span style="font-weight:500">${item.value}</span>
                </div>`,
            )
            .join('');

          const totalRow = `<div style="display:flex;justify-content:space-between;align-items:center;gap:24px;padding:4px 0;border-top:1px solid #e5e5e5;margin-top:4px;padding-top:8px">
              <span style="display:flex;align-items:center;gap:6px">
                <span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:#333"></span>
                <span style="font-weight:600">Total</span>
              </span>
              <span style="font-weight:600">${totalFormatted}</span>
            </div>`;

          const compEntry = compLookup[title];
          const compRow = compEntry
            ? renderComparisonRow(compEntry[activeYField], activeYField, compEntry.comparisonDate)
            : '';

          return `<div style="padding:8px 12px;font-size:13px">
              <div style="margin-bottom:6px;color:#666">${title}</div>
              ${rows}
              ${totalRow}
              ${compRow}
            </div>`;
        },
      },
    },
    ...buildComparisonAnnotations(comparisonData, activeYField),
  };
}

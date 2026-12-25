import {
  GlobalOutlined,
  AppstoreOutlined,
  LaptopOutlined,
  EnvironmentOutlined,
  DesktopOutlined,
  AndroidOutlined,
  TeamOutlined,
  SyncOutlined,
} from '@ant-design/icons';
import { STORAGE_TYPES } from '../../../store/analyticsApi';

// ─── Dimension tabs ───────────────────────────────────────────────────────────

// Icon components are stored as references (not JSX) so this file stays
// import-free from React and renders them in the DimensionTabs component.
export const DIMENSION_TABS = [
  { key: 'bidder',  label: 'Bidder',   Icon: TeamOutlined,        storageType: STORAGE_TYPES.BIDDER_BREAKDOWN,  categoryField: 'bidderCode'      },
  { key: 'adUnit',  label: 'Ad unit',  Icon: AppstoreOutlined,    storageType: STORAGE_TYPES.AD_UNIT_BREAKDOWN, categoryField: 'adUnit'          },
  { key: 'sites',   label: 'Sites',    Icon: GlobalOutlined,      storageType: STORAGE_TYPES.DOMAIN_BREAKDOWN,  categoryField: 'domain'          },
  { key: 'country', label: 'Country',  Icon: EnvironmentOutlined, storageType: STORAGE_TYPES.COUNTRY_BREAKDOWN, categoryField: 'country'         },
  { key: 'device',  label: 'Device',   Icon: LaptopOutlined,      storageType: STORAGE_TYPES.DEVICE_BREAKDOWN,  categoryField: 'deviceCategory'  },
  { key: 'browser', label: 'Browser',  Icon: DesktopOutlined,     storageType: STORAGE_TYPES.BROWSER_BREAKDOWN, categoryField: 'browserCategory' },
  { key: 'os',      label: 'OS',       Icon: AndroidOutlined,     storageType: STORAGE_TYPES.OS_BREAKDOWN,      categoryField: 'operatingSystem' },
  { key: 'refresh', label: 'Refresh',  Icon: SyncOutlined,        storageType: STORAGE_TYPES.REFRESH_BREAKDOWN, categoryField: 'refreshCount'    },
];

// ─── Available metrics ────────────────────────────────────────────────────────

export const METRICS = [
  { key: 'cpm',             grossLabel: 'CPM',              netLabel: 'Net CPM',            hasGross: true, tooltip: 'Cost per thousand impressions'         },
  { key: 'revenue',         grossLabel: 'Revenue',          netLabel: 'Net Revenue',        hasGross: true, tooltip: 'Total revenue',               width: 140          },
  { key: 'impressions',     grossLabel: 'Impressions',      netLabel: 'Impressions',                       tooltip: 'Total ad impressions'                  },
  { key: 'impressionShare', grossLabel: 'Impression Share',  netLabel: 'Impression Share',                  tooltip: 'Share of total impressions', width: 160, onlyForDimensions: ['bidder', 'refresh'] },
  { key: 'revenueShare',    grossLabel: 'Revenue Share',    netLabel: 'Net Revenue Share',  hasGross: true, tooltip: 'Share of total revenue',    width: 160, onlyForDimensions: ['bidder', 'refresh'] },
  { key: 'sessions',                grossLabel: 'Sessions',         netLabel: 'Sessions',                          tooltip: 'Number of sessions'                                                    },
  { key: 'pageViews',               grossLabel: 'Page views',       netLabel: 'Page views',                        tooltip: 'Total page views'                                                      },
  { key: 'pageRpm',                   grossLabel: 'Page RPM',        netLabel: 'Net Page RPM',       hasGross: true, tooltip: 'Revenue per 1000 page views', width: 140, onlyForDimensions: ['sites', 'country', 'device', 'browser', 'os'] },
  { key: 'rps',                       grossLabel: 'RPS',             netLabel: 'Net RPS',            hasGross: true, tooltip: 'Revenue per 1000 sessions',   width: 120, onlyForDimensions: ['sites', 'country', 'device', 'browser', 'os'] },
  { key: 'pageDensity',               grossLabel: 'Page Density',    netLabel: 'Page Density',                      tooltip: 'Impressions per page view',   width: 140, onlyForDimensions: ['sites', 'country', 'device', 'browser', 'os'] },
  { key: 'extrapolatedAdRequests',     grossLabel: 'Ad Requests*',   netLabel: 'Ad Requests*',                      tooltip: 'Extrapolated ad requests',    width: 150, onlyForDimensions: ['adUnit'], adminOnly: true },
  { key: 'fillRate',                   grossLabel: 'Fill Rate',      netLabel: 'Fill Rate',                         tooltip: 'Fill rate',                   width: 120, onlyForDimensions: ['adUnit'], adminOnly: true },
];

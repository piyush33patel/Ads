import {
  DollarOutlined,
  GlobalOutlined,
  EnvironmentOutlined,
  LaptopOutlined,
  AppstoreOutlined,
  DesktopOutlined,
  AndroidOutlined,
  SyncOutlined,
} from '@ant-design/icons';
import { STORAGE_TYPES } from '../../../store/analyticsApi';

export const CHART_COLOR = '#3D5AFE';

/** Number of top items shown per chart — the rest are collapsed into "Others". */
export const TOP_N = 10;

// Icon components stored as references (not JSX) so this file needs no React import.
export const DIMENSIONS = [
  { key: 'bidder',  label: 'Revenue per bidders',   Icon: DollarOutlined,      storageType: STORAGE_TYPES.BIDDER_BREAKDOWN,  categoryField: 'bidderCode'      },
  { key: 'adUnit',  label: 'Revenue per ad units',   Icon: AppstoreOutlined,    storageType: STORAGE_TYPES.AD_UNIT_BREAKDOWN, categoryField: 'adUnit'          },
  { key: 'sites',   label: 'Revenue per sites',      Icon: GlobalOutlined,      storageType: STORAGE_TYPES.DOMAIN_BREAKDOWN,  categoryField: 'domain'          },
  { key: 'country', label: 'Revenue per countries',  Icon: EnvironmentOutlined, storageType: STORAGE_TYPES.COUNTRY_BREAKDOWN, categoryField: 'country'         },
  { key: 'device',  label: 'Revenue per devices',    Icon: LaptopOutlined,      storageType: STORAGE_TYPES.DEVICE_BREAKDOWN,  categoryField: 'deviceCategory'  },
  { key: 'browser', label: 'Revenue per browsers',   Icon: DesktopOutlined,     storageType: STORAGE_TYPES.BROWSER_BREAKDOWN, categoryField: 'browserCategory' },
  { key: 'os',      label: 'Revenue per OS',         Icon: AndroidOutlined,     storageType: STORAGE_TYPES.OS_BREAKDOWN,      categoryField: 'operatingSystem' },
  { key: 'refresh', label: 'Revenue per ad refresh', Icon: SyncOutlined,        storageType: STORAGE_TYPES.REFRESH_BREAKDOWN, categoryField: 'refreshCount'    },
];

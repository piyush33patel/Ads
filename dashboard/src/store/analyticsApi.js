import { api } from './api';
import { transformResponseForUser, transformRequestForUser } from '../utils/transformUtils';

export const STORAGE_TYPES = {
  OVERALL_PERFORMANCE:     'OVERALL_PERFORMANCE',
  BIDDER_BREAKDOWN:        'BIDDER_BREAKDOWN',
  DATE_BIDDER_BREAKDOWN:   'DATE_BIDDER_BREAKDOWN',
  AD_UNIT_BREAKDOWN:       'AD_UNIT_BREAKDOWN',
  DOMAIN_BREAKDOWN:        'DOMAIN_BREAKDOWN',
  DOMAIN_BIDDER_BREAKDOWN: 'DOMAIN_BIDDER_BREAKDOWN',
  COUNTRY_BREAKDOWN:       'COUNTRY_BREAKDOWN',
  COUNTRY_BIDDER_BREAKDOWN:'COUNTRY_BIDDER_BREAKDOWN',
  DEVICE_BREAKDOWN:        'DEVICE_BREAKDOWN',
  DEVICE_BIDDER_BREAKDOWN: 'DEVICE_BIDDER_BREAKDOWN',
  BROWSER_BREAKDOWN:       'BROWSER_BREAKDOWN',
  BROWSER_BIDDER_BREAKDOWN:'BROWSER_BIDDER_BREAKDOWN',
  OS_BREAKDOWN:            'OS_BREAKDOWN',
  OS_BIDDER_BREAKDOWN:     'OS_BIDDER_BREAKDOWN',
  REFRESH_BREAKDOWN:        'REFRESH_BREAKDOWN',
};

// Builds the analytics request. `versionPrefix`: 'v1/' = legacy, 'v2/' = serverless.
const analyticsQuery = (versionPrefix) => (params) => {
  const {
    reports,
    dateFrom,
    dateTo,
    dimensions = [],
    metrics = [],
    filters = [],
    timeZone = '+0000',
    email,
  } = params;

  const queryParams = new URLSearchParams();
  if (reports.length) queryParams.set('reports', reports);
  if (dateFrom) queryParams.set('dateFrom', dateFrom);
  if (dateTo) queryParams.set('dateTo', dateTo);
  if (dimensions.length) queryParams.set('dimensions', dimensions.join(','));
  if (metrics.length) queryParams.set('metrics', metrics.join(','));
  // Reverse the demo masking so the backend receives real publisher
  // identifiers the user may have selected in filters (e.g. domain).
  queryParams.set('filters', JSON.stringify(transformRequestForUser(filters, email)));
  queryParams.set('timeZone', timeZone);
  queryParams.set('query', 'GenericQuery');
  return {
    url: `${versionPrefix}analytics/${email}/?${queryParams.toString()}`,
    method: 'GET',
  };
};

const analyticsTransforms = {
  keepUnusedDataFor: 0,
  transformResponse: (data, meta, arg) => transformResponseForUser(data, arg.email),
  transformErrorResponse: (response) => response.data || response,
};

export const analyticsApi = api.injectEndpoints({
  endpoints: (builder) => ({
    // Reports page → serverless (v2) path.
    getAnalyticsV2: builder.query({
      query: analyticsQuery('v2/'),
      ...analyticsTransforms,
    }),
    // Prebid Insights page → legacy (v1) path; the serverless path rejects PREBID_INSIGHTS reports.
    getAnalyticsV1: builder.query({
      query: analyticsQuery('v1/'),
      ...analyticsTransforms,
    }),
    // Full-CSV download for a serverless (v2) report: returns a short-lived presigned S3 URL. The
    // on-screen table is only a preview; this fetches the complete result straight from S3.
    getAnalyticsDownloadUrl: builder.query({
      query: ({ email, correlationId }) => ({
        url: `v2/analytics/${email}/download/${correlationId}`,
        method: 'GET',
      }),
      keepUnusedDataFor: 0,
      transformErrorResponse: (response) => response.data || response,
    }),
    getPayments: builder.query({
      query: ({ email, dateFrom, dateTo }) => {
        const queryParams = new URLSearchParams();
        if (dateFrom) queryParams.set('dateFrom', dateFrom);
        if (dateTo) queryParams.set('dateTo', dateTo);
        const target = email || 'admin';
        const queryString = queryParams.toString();
        return {
          url: `payments/${target}/?${queryString}`,
          method: 'GET',
        };
      },
      keepUnusedDataFor: 0,
      transformResponse: (data, meta, arg) => {
        return transformResponseForUser(data, arg.email);
      }
    }),
    getHomeStorage: builder.query({
      query: (params) => {
        const { email, dateRange, storageType } = params;
        return {
          url: `home-storage/${email}/${dateRange}/${storageType}`,
          method: 'GET',
        };
      },
      keepUnusedDataFor: 30,
      transformResponse: (data, meta, arg) => {
        return transformResponseForUser(data, arg.email);
      }
    }),
    getAnalyticsHistoryList: builder.query({
      query: () => ({
        url: `v1/analytics/history`,
        method: 'GET',
      }),
      keepUnusedDataFor: 0,
      transformResponse: (data, meta, arg) => {
        return transformResponseForUser(data, arg);
      }
    }),
    getAnalyticsHistoryDetail: builder.query({
      query: ({ correlationId }) => ({
        url: `v1/analytics/history/${correlationId}`,
        method: 'GET',
      }),
      keepUnusedDataFor: 0,
      transformResponse: (data, meta, arg) => {
        return transformResponseForUser(data, arg.email);
      }
    }),
  }),
});

export const {
  useGetAnalyticsV2Query,
  useLazyGetAnalyticsV2Query,
  useGetAnalyticsV1Query,
  useLazyGetAnalyticsV1Query,
  useLazyGetAnalyticsDownloadUrlQuery,
  useGetHomeStorageQuery,
  useLazyGetHomeStorageQuery,
  useGetPaymentsQuery,
  useLazyGetPaymentsQuery,
  useGetAnalyticsHistoryListQuery,
  useGetAnalyticsHistoryDetailQuery,
  useLazyGetAnalyticsHistoryDetailQuery,
} = analyticsApi; 
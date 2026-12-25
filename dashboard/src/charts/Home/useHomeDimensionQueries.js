import { useRef } from 'react';
import { useSelector } from 'react-redux';
import { useGetHomeStorageQuery, STORAGE_TYPES } from '../../store/analyticsApi';
import { useAuth } from '../../hooks/useAuth';

/**
 * Fires all seven dimension-breakdown queries in parallel and returns a
 * keyed map of { raw, loading } pairs.
 *
 * Shared by PerformanceMetricsBreakdown and RevenueImpressionBreakdown.
 * RTK Query deduplicates in-flight requests and serves from cache when both
 * charts are mounted simultaneously.
 *
 * @returns {{
 *   dimensionDataMap: Record<string, { raw: object, loading: boolean }>,
 *   canToggleGross:   boolean,
 * }}
 */
export function useHomeDimensionQueries() {
  const { userEmail } = useAuth();
  const { isAdmin, isPublisherMode, selectedPublisherEmail } = useSelector((s) => s.auth);
  const selectedDateRange = useSelector((s) => s.dateRange.selectedDateRange);

  const canToggleGross = isAdmin && !isPublisherMode;
  const emailForQuery  = isPublisherMode ? selectedPublisherEmail : (isAdmin ? 'admin' : userEmail);
  const skipQuery      = isAdmin === null || (isPublisherMode && !selectedPublisherEmail);

  const queryArgs = { email: emailForQuery, dateRange: selectedDateRange.toUpperCase() };
  const queryOpts = { skip: skipQuery };

  // Hooks must be unconditional — RTK Query serves from cache when already fetched
  const { data: bidderRaw,  isLoading: bidderLoading,  isFetching: bidderFetching  } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.BIDDER_BREAKDOWN  }, queryOpts);
  const { data: adUnitRaw,  isLoading: adUnitLoading,  isFetching: adUnitFetching  } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.AD_UNIT_BREAKDOWN  }, queryOpts);
  const { data: domainRaw,  isLoading: domainLoading,  isFetching: domainFetching  } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.DOMAIN_BREAKDOWN   }, queryOpts);
  const { data: countryRaw, isLoading: countryLoading, isFetching: countryFetching } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.COUNTRY_BREAKDOWN  }, queryOpts);
  const { data: deviceRaw,  isLoading: deviceLoading,  isFetching: deviceFetching  } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.DEVICE_BREAKDOWN   }, queryOpts);
  const { data: browserRaw, isLoading: browserLoading, isFetching: browserFetching } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.BROWSER_BREAKDOWN  }, queryOpts);
  const { data: osRaw,      isLoading: osLoading,      isFetching: osFetching      } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.OS_BREAKDOWN       }, queryOpts);
  const { data: refreshRaw, isLoading: refreshLoading, isFetching: refreshFetching } = useGetHomeStorageQuery({ ...queryArgs, storageType: STORAGE_TYPES.REFRESH_BREAKDOWN  }, queryOpts);

  const rawRefMap = useRef({
    bidder: undefined,
    adUnit: undefined,
    sites: undefined,
    country: undefined,
    device: undefined,
    browser: undefined,
    os: undefined,
    refresh: undefined,
  });

  if (bidderRaw) rawRefMap.current.bidder = bidderRaw;
  if (adUnitRaw) rawRefMap.current.adUnit = adUnitRaw;
  if (domainRaw) rawRefMap.current.sites = domainRaw;
  if (countryRaw) rawRefMap.current.country = countryRaw;
  if (deviceRaw) rawRefMap.current.device = deviceRaw;
  if (browserRaw) rawRefMap.current.browser = browserRaw;
  if (osRaw) rawRefMap.current.os = osRaw;
  if (refreshRaw) rawRefMap.current.refresh = refreshRaw;

  const dimensionDataMap = {
    bidder:  {
      raw: bidderRaw,
      displayRaw: bidderRaw ?? rawRefMap.current.bidder,
      isInitialLoading: bidderLoading,
      isFetching: bidderFetching,
      isBusy: bidderLoading || bidderFetching,
    },
    adUnit:  {
      raw: adUnitRaw,
      displayRaw: adUnitRaw ?? rawRefMap.current.adUnit,
      isInitialLoading: adUnitLoading,
      isFetching: adUnitFetching,
      isBusy: adUnitLoading || adUnitFetching,
    },
    sites:   {
      raw: domainRaw,
      displayRaw: domainRaw ?? rawRefMap.current.sites,
      isInitialLoading: domainLoading,
      isFetching: domainFetching,
      isBusy: domainLoading || domainFetching,
    },
    country: {
      raw: countryRaw,
      displayRaw: countryRaw ?? rawRefMap.current.country,
      isInitialLoading: countryLoading,
      isFetching: countryFetching,
      isBusy: countryLoading || countryFetching,
    },
    device:  {
      raw: deviceRaw,
      displayRaw: deviceRaw ?? rawRefMap.current.device,
      isInitialLoading: deviceLoading,
      isFetching: deviceFetching,
      isBusy: deviceLoading || deviceFetching,
    },
    browser: {
      raw: browserRaw,
      displayRaw: browserRaw ?? rawRefMap.current.browser,
      isInitialLoading: browserLoading,
      isFetching: browserFetching,
      isBusy: browserLoading || browserFetching,
    },
    os:      {
      raw: osRaw,
      displayRaw: osRaw ?? rawRefMap.current.os,
      isInitialLoading: osLoading,
      isFetching: osFetching,
      isBusy: osLoading || osFetching,
    },
    refresh: {
      raw: refreshRaw,
      displayRaw: refreshRaw ?? rawRefMap.current.refresh,
      isInitialLoading: refreshLoading,
      isFetching: refreshFetching,
      isBusy: refreshLoading || refreshFetching,
    },
  };

  const allDimensions = Object.values(dimensionDataMap);
  const isInitialLoading = allDimensions.some((dim) => dim.isInitialLoading);
  const isFetching = allDimensions.some((dim) => dim.isFetching);

  return { dimensionDataMap, canToggleGross, isInitialLoading, isFetching, isBusy: isInitialLoading || isFetching };
}

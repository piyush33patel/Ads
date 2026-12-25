import { createApi, fetchBaseQuery } from '@reduxjs/toolkit/query/react';
import { BASE_URL_BACKEND } from '../constants';

export const api = createApi({
  reducerPath: 'api',
  baseQuery: fetchBaseQuery({
    baseUrl: BASE_URL_BACKEND + 'api/',
    prepareHeaders: (headers, { getState }) => {
      const token = getState().auth.token;
      const idToken = getState().auth.idToken;
      if (token) {
        headers.set('Authorization', `Bearer ${token}`);
      }
      if (idToken) {
        headers.set('X-ID-Token', idToken);
      }
      return headers;
    },
  }),
  tagTypes: ['RevenueShare', 'BidderRevenueShare', 'Resolution', 'BidderOwnership', 'Wrapper', 'User', 'AdsTxt', 'GamConnection', 'BiddersList', 'ReportConfigurations', 'ReportSchedules', 'SheetsCredential'],
  endpoints: () => ({}),
});
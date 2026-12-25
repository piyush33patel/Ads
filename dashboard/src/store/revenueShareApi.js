import { api } from './api';

export const revenueShareApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getDomainRevenueShareByEmail: builder.query({
      query: (email) => `revenue-share/email/${email}`,
      providesTags: (result = [], error, email) => [
        ...result.map(({ domain }) => ({ type: 'RevenueShare', id: domain })),
        { type: 'RevenueShare', id: `EMAIL-${email}` },
      ],
    }),
    getDomainRevenueShareByDomain: builder.query({
      query: (domain) => `revenue-share/domain/${domain}`,
      providesTags: (result, error, domain) => [{ type: 'RevenueShare', id: domain }],
    }),
    getBiddersRevenueShareByDomain: builder.query({
      query: (domain) => `revenue-share/domain/${domain}/bidders`,
      providesTags: (result = [], error, domain) => [
        ...result.map(({ bidderCode }) => ({ type: 'BidderRevenueShare', id: `${domain}-${bidderCode}` })),
        { type: 'BidderRevenueShare', id: `LIST-${domain}` }
      ]
    }),
    saveOrUpdateDomainRevenueShare: builder.mutation({
      query: (revenueShares) => ({
        url: 'revenue-share/domain',
        method: 'POST',
        body: revenueShares,
      }),
      invalidatesTags: (result = []) => [
        ...result.map(({ domain }) => ({ type: 'RevenueShare', id: domain })),
        ...result.map(({ domain }) => ({ type: 'Resolution', id: domain })),
      ],
    }),
    saveOrUpdateBidderRevenueShare: builder.mutation({
      query: ({ domain, bidderRevenueShares }) => ({
        url: `revenue-share/domain/${domain}/bidders`,
        method: 'POST',
        body: bidderRevenueShares,
      }),
      invalidatesTags: (result, error, { domain }) => [
        { type: 'BidderRevenueShare', id: `LIST-${domain}` },
        { type: 'Resolution', id: domain },
      ],
    }),
    deleteBiddersRevenueShareForDomain: builder.mutation({
      query: ({ domain, bidderRevenueShares }) => ({
        url: `revenue-share/domain/${domain}/bidders`,
        method: 'DELETE',
        body: bidderRevenueShares,
      }),
      invalidatesTags: (result, error, { domain }) => [
        { type: 'BidderRevenueShare', id: `LIST-${domain}` },
        { type: 'Resolution', id: domain },
      ],
    }),
    getResolutionByDomain: builder.query({
      query: (domain) => `revenue-share/resolution/domain/${domain}`,
      providesTags: (result, error, domain) => [{ type: 'Resolution', id: domain }],
      keepUnusedDataFor: 0,
    }),
    getBidderOwnershipByDomain: builder.query({
      query: (domain) => `wrapper-bidder-ownerships/display-name/${domain}`,
      providesTags: (result, error, domain) => [{ type: 'BidderOwnership', id: domain }],
      keepUnusedDataFor: 0,
    }),
    replaceBidderOwnershipsByDomain: builder.mutation({
      query: ({ domain, ownerships }) => ({
        url: `wrapper-bidder-ownerships/display-name/${domain}`,
        method: 'PUT',
        body: ownerships,
      }),
      invalidatesTags: (result, error, { domain }) => [{ type: 'BidderOwnership', id: domain }],
    }),
  }),
});

export const {
  useGetDomainRevenueShareByEmailQuery,
  useGetDomainRevenueShareByDomainQuery,
  useGetBiddersRevenueShareByDomainQuery,
  useSaveOrUpdateDomainRevenueShareMutation,
  useSaveOrUpdateBidderRevenueShareMutation,
  useDeleteBiddersRevenueShareForDomainMutation,
  useGetResolutionByDomainQuery,
  useGetBidderOwnershipByDomainQuery,
  useReplaceBidderOwnershipsByDomainMutation,
} = revenueShareApi;
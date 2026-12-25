import { api } from './api';

export const biddersApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getBiddersList: builder.query({
      query: () => 'bidders-list',
      providesTags: [{ type: 'BiddersList', id: 'LIST' }],
    }),
    getBiddersVersion: builder.query({
      query: (versionId) => ({
        url: 'bidders-list/version',
        params: { versionId },
      }),
    }),
    updateBidders: builder.mutation({
      query: (bidders) => ({
        url: 'bidders-list',
        method: 'PUT',
        body: bidders,
      }),
      invalidatesTags: [{ type: 'BiddersList', id: 'LIST' }],
    }),
  }),
});

export const {
  useGetBiddersListQuery,
  useLazyGetBiddersVersionQuery,
  useUpdateBiddersMutation,
} = biddersApi;

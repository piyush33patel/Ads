import { api } from './api';

export const adsTxtApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getAdsTxtStorage: builder.query({
      query: () => ({
        url: 'ads-txt/storage',
        responseHandler: 'text',
      }),
      providesTags: [{ type: 'AdsTxt', id: 'GLOBAL' }],
    }),
    updateAdsTxtStorage: builder.mutation({
      query: ({ content }) => ({
        url: 'ads-txt/storage',
        method: 'PUT',
        body: { content },
      }),
      invalidatesTags: [{ type: 'AdsTxt', id: 'GLOBAL' }],
    }),
    fetchSiteAdsTxt: builder.query({
      query: (siteUrl) => ({
        url: 'ads-txt',
        params: { url: siteUrl },
      }),
    }),
    getManagedAdsTxt: builder.query({
      query: (domainDisplayName) => ({
        url: `ads-txt/managed/${domainDisplayName}`,
        responseHandler: 'text',
      }),
      providesTags: (result, error, domainDisplayName) => [
        { type: 'AdsTxt', id: domainDisplayName },
      ],
    }),
    updateManagedAdsTxt: builder.mutation({
      query: ({ domainDisplayName, content }) => ({
        url: `ads-txt/managed/${domainDisplayName}`,
        method: 'PUT',
        body: { content },
      }),
      invalidatesTags: (result, error, { domainDisplayName }) => [
        { type: 'AdsTxt', id: domainDisplayName },
      ],
    }),
  }),
});

export const {
  useGetAdsTxtStorageQuery,
  useLazyGetAdsTxtStorageQuery,
  useUpdateAdsTxtStorageMutation,
  useLazyFetchSiteAdsTxtQuery,
  useGetManagedAdsTxtQuery,
  useLazyGetManagedAdsTxtQuery,
  useUpdateManagedAdsTxtMutation,
} = adsTxtApi;
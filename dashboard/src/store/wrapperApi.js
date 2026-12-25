import { api } from './api';

export const wrapperApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getWrappers: builder.query({
      query: () => 'wrappers',
      providesTags: (result = []) => [
        ...result.map(({ wrapperId }) => ({ type: 'Wrapper', id: wrapperId })),
        { type: 'Wrapper', id: 'LIST' },
      ],
    }),
    getWrapper: builder.query({
      query: (wrapperId) => `wrappers/${wrapperId}`,
      providesTags: (result, error, wrapperId) => [{ type: 'Wrapper', id: wrapperId }],
    }),
    getUrlsByDisplayName: builder.query({
      query: (displayName) => `wrappers/displayName/${displayName}/urls`,
    }),
    createWrapper: builder.mutation({
      query: (wrapperDto) => ({
        url: 'wrappers',
        method: 'POST',
        body: wrapperDto,
      }),
      invalidatesTags: [{ type: 'Wrapper', id: 'LIST' }],
    }),
    updateWrapper: builder.mutation({
      query: ({ wrapperId, wrapperDto }) => ({
        url: `wrappers/${wrapperId}`,
        method: 'PUT',
        body: wrapperDto,
      }),
      invalidatesTags: (result, error, { wrapperId }) => [{ type: 'Wrapper', id: wrapperId }, { type: 'Wrapper', id: 'LIST' }],
    }),
    deleteWrapper: builder.mutation({
      query: (wrapperId) => ({
        url: `wrappers/${wrapperId}`,
        method: 'DELETE',
      }),
      invalidatesTags: (result, error, wrapperId) => [{ type: 'Wrapper', id: wrapperId }, { type: 'Wrapper', id: 'LIST' }],
    }),
  }),
});

export const {
  useGetWrappersQuery,
  useLazyGetWrappersQuery,
  useGetWrapperQuery,
  useLazyGetWrapperQuery,
  useGetUrlsByDisplayNameQuery,
  useLazyGetUrlsByDisplayNameQuery,
  useCreateWrapperMutation,
  useUpdateWrapperMutation,
  useDeleteWrapperMutation,
} = wrapperApi;

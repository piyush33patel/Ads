import { api } from './api';

export const gamApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getGamAuthUrl: builder.query({
      query: () => 'gam/auth-url',
    }),
    gamCallback: builder.mutation({
      query: ({ code, networkCode }) => ({
        url: 'gam/callback',
        method: 'POST',
        body: { code, networkCode },
      }),
      invalidatesTags: [
        { type: 'GamConnection', id: 'STATUS' },
        { type: 'GamConnection', id: 'CREDENTIALS' },
      ],
    }),
    disconnectGam: builder.mutation({
      query: (networkCode) => ({
        url: 'gam/disconnect',
        method: 'POST',
        body: { networkCode },
      }),
      invalidatesTags: [
        { type: 'GamConnection', id: 'STATUS' },
        { type: 'GamConnection', id: 'CREDENTIALS' },
      ],
    }),
    getCredentialsWithWrappers: builder.query({
      query: () => 'gam/credentials-with-wrappers',
      providesTags: [{ type: 'GamConnection', id: 'CREDENTIALS' }],
    }),
  }),
});

export const {
  useLazyGetGamAuthUrlQuery,
  useGamCallbackMutation,
  useDisconnectGamMutation,
  useGetCredentialsWithWrappersQuery,
} = gamApi;
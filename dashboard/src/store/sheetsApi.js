import { api } from './api';

export const sheetsApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getSheetsAuthUrl: builder.query({
      query: (state) => `sheets/auth-url?state=${encodeURIComponent(state)}`,
    }),
    sheetsCallback: builder.mutation({
      query: ({ code }) => ({
        url: 'sheets/callback',
        method: 'POST',
        body: { code },
      }),
      invalidatesTags: [{ type: 'SheetsCredential', id: 'STATUS' }],
    }),
    getSheetsStatus: builder.query({
      query: () => 'sheets/status',
      providesTags: [{ type: 'SheetsCredential', id: 'STATUS' }],
    }),
    disconnectSheets: builder.mutation({
      query: () => ({
        url: 'sheets/disconnect',
        method: 'POST',
      }),
      invalidatesTags: [{ type: 'SheetsCredential', id: 'STATUS' }],
    }),
    exportToSheets: builder.mutation({
      query: ({ correlationId, columns }) => ({
        url: 'sheets/export',
        method: 'POST',
        body: { correlationId, columns },
      }),
    }),
    exportValuesToSheets: builder.mutation({
      query: ({ title, metadata, headers, rows }) => ({
        url: 'sheets/export-values',
        method: 'POST',
        body: { title, metadata, headers, rows },
      }),
    }),
  }),
});

export const {
  useLazyGetSheetsAuthUrlQuery,
  useSheetsCallbackMutation,
  useGetSheetsStatusQuery,
  useLazyGetSheetsStatusQuery,
  useDisconnectSheetsMutation,
  useExportToSheetsMutation,
  useExportValuesToSheetsMutation,
} = sheetsApi;

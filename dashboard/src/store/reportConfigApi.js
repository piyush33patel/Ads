import { api } from './api';
import { transformResponseForUser, transformRequestForUser } from '../utils/transformUtils';

// Reverse the demo masking on the query params blob (which carries the
// publisher-identifying filter values) before it is persisted on the backend.
const maskRequestBody = ({ email, ...body }) =>
  body.queryParamsJson
    ? { ...body, queryParamsJson: transformRequestForUser(body.queryParamsJson, email) }
    : body;

export const reportConfigApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getReportConfigurations: builder.query({
      query: () => ({
        url: 'report-configurations',
        method: 'GET',
      }),
      providesTags: ['ReportConfigurations'],
      transformResponse: (data, meta, arg) => transformResponseForUser(data, arg),
    }),
    createReportConfiguration: builder.mutation({
      query: ({ email, ...body }) => ({
        url: 'report-configurations',
        method: 'POST',
        body: maskRequestBody({ email, ...body }),
      }),
      invalidatesTags: ['ReportConfigurations'],
    }),
    updateReportConfiguration: builder.mutation({
      query: ({ id, email, ...body }) => ({
        url: `report-configurations/${id}`,
        method: 'PUT',
        body: maskRequestBody({ email, ...body }),
      }),
      invalidatesTags: ['ReportConfigurations'],
    }),
    deleteReportConfiguration: builder.mutation({
      query: (id) => ({
        url: `report-configurations/${id}`,
        method: 'DELETE',
      }),
      invalidatesTags: ['ReportConfigurations'],
    }),
  }),
});

export const {
  useGetReportConfigurationsQuery,
  useCreateReportConfigurationMutation,
  useUpdateReportConfigurationMutation,
  useDeleteReportConfigurationMutation,
} = reportConfigApi;

import { api } from './api';
import { transformResponseForUser, transformRequestForUser } from '../utils/transformUtils';

// Reverse the demo masking on the query params blob (which carries the
// publisher-identifying filter values) before it is persisted on the backend.
const maskRequestBody = ({ email, ...body }) =>
  body.queryParamsJson
    ? { ...body, queryParamsJson: transformRequestForUser(body.queryParamsJson, email) }
    : body;

export const reportScheduleApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getReportSchedules: builder.query({
      query: () => ({
        url: 'report-schedules',
        method: 'GET',
      }),
      providesTags: ['ReportSchedules'],
      transformResponse: (data, meta, arg) => transformResponseForUser(data, arg),
    }),
    createReportSchedule: builder.mutation({
      query: ({ email, ...body }) => ({
        url: 'report-schedules',
        method: 'POST',
        body: maskRequestBody({ email, ...body }),
      }),
      invalidatesTags: ['ReportSchedules'],
    }),
    updateReportScheduleRecipients: builder.mutation({
      query: ({ id, emails }) => ({
        url: `report-schedules/${id}/recipients`,
        method: 'PUT',
        body: emails,
      }),
      invalidatesTags: ['ReportSchedules'],
    }),
    deleteReportSchedule: builder.mutation({
      query: (id) => ({
        url: `report-schedules/${id}`,
        method: 'DELETE',
      }),
      invalidatesTags: ['ReportSchedules'],
    }),
  }),
});

export const {
  useGetReportSchedulesQuery,
  useCreateReportScheduleMutation,
  useUpdateReportScheduleRecipientsMutation,
  useDeleteReportScheduleMutation,
} = reportScheduleApi;

import { api } from './api';
import { DEMO_DOMAIN, DEMO_EMAIL_ID } from '../constants';
import { transformResponseForUser } from '../utils/transformUtils';

export const adminApi = api.injectEndpoints({
  endpoints: (builder) => ({
    getUsers: builder.query({
      query: () => 'users',
      providesTags: (result = []) => [
        ...result.map(({ email }) => ({ type: 'User', id: email })),
        { type: 'User', id: 'LIST' },
      ],
    }),
    getProfile: builder.query({
      query: () => 'users/profile',
      transformResponse: (data) => {
        if (data.emailDomainMapping && data.emailDomainMapping[DEMO_EMAIL_ID]) {
          data.emailDomainMapping[DEMO_EMAIL_ID] = DEMO_DOMAIN;
        }
        if(data.email === DEMO_EMAIL_ID) {
          return transformResponseForUser(data, DEMO_EMAIL_ID);
        }
        return data;
      },
    }),
    addWrapperMapping: builder.mutation({
      query: (mappingDto) => ({
        url: 'users/wrapper-mapping',
        method: 'POST',
        body: mappingDto,
      }),
      invalidatesTags: (result, error, { email }) => [
        { type: 'User', id: 'LIST' },
        { type: 'RevenueShare', id: `EMAIL-${email}` },
      ],
    }),
    createCognitoUser: builder.mutation({
      query: (userPayload) => ({
        url: 'cognito/users',
        method: 'POST',
        body: userPayload,
      }),
      invalidatesTags: [{ type: 'User', id: 'LIST' }],
    }),
    deleteCognitoUser: builder.mutation({
      query: (email) => ({
        url: `cognito/users/${encodeURIComponent(email)}`,
        method: 'DELETE',
      }),
      invalidatesTags: [{ type: 'User', id: 'LIST' }],
    }),
    getDomainMappings: builder.query({
      query: () => 'users/domain-mappings',
      providesTags: ['DomainMappings'],
    }),
    deleteWrapperMapping: builder.mutation({
      query: (mappingDto) => ({
        url: 'users/wrapper-mapping',
        method: 'DELETE',
        body: mappingDto,
      }),
      invalidatesTags: (result, error, { email }) => [
        'DomainMappings',
        { type: 'User', id: 'LIST' },
        { type: 'RevenueShare', id: `EMAIL-${email}` },
      ],
    }),
    addAccountManagerMapping: builder.mutation({
      query: (mappingDto) => ({
        url: 'users/account-manager-wrapper-mapping',
        method: 'POST',
        body: mappingDto,
      }),
      invalidatesTags: [{ type: 'User', id: 'LIST' }],
    }),
    deleteAccountManagerMapping: builder.mutation({
      query: (mappingDto) => ({
        url: 'users/account-manager-wrapper-mapping',
        method: 'DELETE',
        body: mappingDto,
      }),
      invalidatesTags: ['DomainMappings'],
    }),
  }),
});

export const {
  useGetUsersQuery,
  useLazyGetUsersQuery,
  useGetProfileQuery,
  useAddWrapperMappingMutation,
  useCreateCognitoUserMutation,
  useDeleteCognitoUserMutation,
  useGetDomainMappingsQuery,
  useLazyGetDomainMappingsQuery,
  useDeleteWrapperMappingMutation,
  useAddAccountManagerMappingMutation,
  useDeleteAccountManagerMappingMutation,
} = adminApi;

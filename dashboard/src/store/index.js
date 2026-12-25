import { configureStore } from '@reduxjs/toolkit';
import { api } from './api';
import domainReducer from './domainSlice';
import authReducer from './authSlice';
import dateRangeReducer from './dateRangeSlice';

export const store = configureStore({
  reducer: {
    [api.reducerPath]: api.reducer,
    domain: domainReducer,
    auth: authReducer,
    dateRange: dateRangeReducer,
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware().concat(api.middleware),
}); 
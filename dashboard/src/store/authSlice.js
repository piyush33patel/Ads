import { createSlice } from '@reduxjs/toolkit';

const authSlice = createSlice({
  name: 'auth',
  initialState: {
    token: null,
    idToken: null,
    isPublisherMode: localStorage.getItem('isPublisherMode') === 'on',
    isAdmin: null,
    selectedPublisherEmail: null,
    emailDomainMapping: {},
    reportFilterOptions: {},
  },
  reducers: {
    setToken: (state, action) => {
      state.token = action.payload;
    },
    setIdToken: (state, action) => {
      state.idToken = action.payload;
    },
    setIsAdmin: (state, action) => {
      state.isAdmin = action.payload;
    },
    setSelectedPublisherEmail: (state, action) => {
      state.selectedPublisherEmail = action.payload;
    },
    setEmailDomainMapping: (state, action) => {
      state.emailDomainMapping = action.payload;
    },
    setReportFilterOptions: (state, action) => {
      state.reportFilterOptions = action.payload;
    },
    clearToken: (state) => {
      state.token = null;
      state.idToken = null;
      state.isAdmin = null;
      state.selectedPublisherEmail = null;
      state.emailDomainMapping = {};
      state.reportFilterOptions = {};
    },
  },
});

export const { setToken, setIdToken, setIsAdmin, setSelectedPublisherEmail, setEmailDomainMapping, setReportFilterOptions, clearToken } = authSlice.actions;
export default authSlice.reducer;
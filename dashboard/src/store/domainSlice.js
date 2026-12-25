import { createSlice } from '@reduxjs/toolkit';

const domainSlice = createSlice({
  name: 'domain',
  initialState: {
    selectedDomain: [],
    availableDomains: [],
    originalDomains: [],
  },
  reducers: {
    setSelectedDomain: (state, action) => {
      state.selectedDomain = action.payload;
    },
    setAvailableDomains: (state, action) => {
      state.availableDomains = action.payload;
    },
    setOriginalDomains: (state, action) => {
      state.originalDomains = action.payload;
    },
  },
});

export const { setSelectedDomain, setAvailableDomains, setOriginalDomains } = domainSlice.actions;
export default domainSlice.reducer;
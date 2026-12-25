import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  selectedDateRange: 'last_7_days',
};

export const dateRangeSlice = createSlice({
  name: 'dateRange',
  initialState,
  reducers: {
    setDateRange: (state, action) => {
      state.selectedDateRange = action.payload;
    },
  },
});

export const { setDateRange } = dateRangeSlice.actions;

export default dateRangeSlice.reducer;

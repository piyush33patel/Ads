import { useSelector, useDispatch } from 'react-redux';
import { setDateRange } from '../store/dateRangeSlice';

export const useDateRange = () => {
  const dispatch = useDispatch();
  const selectedDateRange = useSelector((state) => state.dateRange.selectedDateRange);

  const updateSelectedDateRange = (newDateRange) => {
    dispatch(setDateRange(newDateRange));
  };

  return {
    selectedDateRange,
    updateSelectedDateRange,
  };
};

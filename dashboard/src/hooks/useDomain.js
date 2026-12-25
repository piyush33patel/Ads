import { useSelector, useDispatch } from 'react-redux';
import { useCallback } from 'react';
import { setSelectedDomain, setAvailableDomains } from '../store/domainSlice';

export const useDomain = () => {
  const dispatch = useDispatch();
  const { selectedDomain, availableDomains } = useSelector((state) => state.domain);

  const updateSelectedDomain = useCallback((domain) => {
    dispatch(setSelectedDomain(domain));
  }, [dispatch]);

  const updateAvailableDomains = useCallback((domains) => {
    dispatch(setAvailableDomains(domains));
  }, [dispatch]);

  return {
    selectedDomain,
    availableDomains,
    updateSelectedDomain,
    updateAvailableDomains,
  };
};

import { useSelector } from 'react-redux';
import { useAuth } from './useAuth';

/**
 * Resolves the email identity used for backend API calls, matching the
 * resolution used across Reports/Home:
 *   selectedPublisherEmail || (isAdmin ? 'admin' : userEmail)
 *
 * This is also the value the demo-account transforms
 * (transformResponseForUser / transformRequestForUser) key off of.
 */
export const useApiEmail = () => {
  const { userEmail } = useAuth();
  const { selectedPublisherEmail, isAdmin } = useSelector((state) => state.auth);
  return selectedPublisherEmail || (isAdmin ? 'admin' : userEmail);
};

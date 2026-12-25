import { useAuth as useOidcAuth } from "react-oidc-context";
import { IS_PROD } from "../constants";

export const useAuth = () => {
  const auth = useOidcAuth();
  
  return {
    // Authentication state
    isAuthenticated: IS_PROD ? auth.isAuthenticated : true,
    isLoading: auth.isLoading,
    error: auth.error,
    
    // User information
    user: auth.user,
    userEmail: auth.user?.profile?.email,
    userName: auth.user?.profile?.email?.split('@')[0] || 'User',
    
    // Authentication methods
    signIn: () => auth.signinRedirect(),
    signOut: () => auth.removeUser(),
    
    // Token access for API calls
    accessToken: auth.user?.access_token,
    idToken: auth.user?.id_token,    
    // Raw auth object for advanced usage
    auth
  };
}; 
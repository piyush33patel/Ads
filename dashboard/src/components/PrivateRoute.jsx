import { useEffect } from "react";
import { useAuth } from "../hooks/useAuth";

function PrivateRoute({ children }) {
  const auth = useAuth();

  useEffect(() => {
    if (!auth.isLoading && !auth.isAuthenticated) {
      auth.signIn();
    }
  }, [auth.isLoading, auth.isAuthenticated, auth]);

  if (auth.isLoading || !auth.isAuthenticated) {
    return <div>Redirecting to Cognito...</div>;
  }

  return children;
}

export default PrivateRoute;
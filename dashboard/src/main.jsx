import { WebStorageStateStore } from 'oidc-client-ts'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { AuthProvider } from "react-oidc-context"
import { Provider } from 'react-redux'
import App from './App.jsx'
import { BASE_URL_FRONTEND, COGNITO_CLIENT_ID } from './constants/index.js'
import './styles/index.css'
import { store } from './store/index.js'


const cognitoAuthConfig = {
  authority: "https://cognito-idp.us-east-1.amazonaws.com/us-east-1_X3HKnaNO4",
  client_id: COGNITO_CLIENT_ID,
  redirect_uri: BASE_URL_FRONTEND + "home",
  response_type: "code",
  scope: "email openid phone",
  userStore: new WebStorageStateStore({ store: window.localStorage }),
  // The Google Sheets consent flow also returns ?code&state (to /sheets-callback);
  // without this, oidc-client tries to process it as a Cognito login callback,
  // fails the state lookup and bounces the user to Cognito, losing the Google code.
  skipSigninCallback: window.location.pathname === '/sheets-callback',
  // Strip ?code&state from the URL once the Cognito code exchange is done —
  // they are single-use and a reload with the stale code errors the auth state.
  onSigninCallback: () => {
    window.history.replaceState({}, document.title, window.location.pathname);
  },
};


createRoot(document.getElementById('root')).render(
  <StrictMode>
    <AuthProvider {...cognitoAuthConfig}>
      <Provider store={store}>
        <App />
      </Provider>
    </AuthProvider>
  </StrictMode>
)
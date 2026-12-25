export const IS_PROD = true;

export const BASE_URL_BACKEND = IS_PROD ? "https://backend.example.com/" : "http://localhost:8080/";
export const BASE_URL_FRONTEND = IS_PROD ? "https://dashboard.example.com/" : "http://localhost:5173/";


// Cognito Constants
export const COGNITO_CLIENT_ID = "2gfkr1j11t0cfdigvu2oklk2rj";
const CONGNITO_LOGOUT_URI = BASE_URL_FRONTEND + "home";
const COGNITO_LOGOUT_DOMAIN = "https://auth.example.com";
export const LOGOUT_URL = `${COGNITO_LOGOUT_DOMAIN}/logout?client_id=${COGNITO_CLIENT_ID}&logout_uri=${encodeURIComponent(CONGNITO_LOGOUT_URI)}`;

export const DEMO_EMAIL_ID = "demo@example.com";
export const DEMO_DOMAIN = "demo.com";

export const SHOW_PREBID_INSIGHTS_PERCENTILE_METRICS = false;
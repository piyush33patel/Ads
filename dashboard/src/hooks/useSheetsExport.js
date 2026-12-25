import React, { useState, useCallback, useEffect } from 'react';
import { message, notification, Button } from 'antd';
import {
  useLazyGetSheetsStatusQuery,
  useLazyGetSheetsAuthUrlQuery,
  useExportToSheetsMutation,
  useExportValuesToSheetsMutation,
} from '../store/sheetsApi';

const STASH_KEY = 'sheetsExportStash';
const RESULT_KEY = 'sheetsExportResult';

// Backend error codes (ApiErrorResponse.message) that mean "run the connect flow"
const CONNECT_ERRORS = ['SHEETS_NOT_CONNECTED', 'SHEETS_RECONNECT_REQUIRED'];

const generateStateNonce = () =>
  window.crypto?.randomUUID?.() ||
  `${Math.random().toString(36).slice(2)}${Date.now().toString(36)}`;

export const readSheetsStash = () => {
  try {
    const raw = sessionStorage.getItem(STASH_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
};

export const clearSheetsStash = () => sessionStorage.removeItem(STASH_KEY);

export const storeSheetsResult = (url) =>
  sessionStorage.setItem(RESULT_KEY, JSON.stringify({ url }));

/**
 * Shared "Open Sheet" success notification, used for BOTH export paths:
 *  - connected path (export fired directly from the click), and
 *  - connect-first path (resumed after the Google redirect, via storeSheetsResult).
 * We never auto-open the sheet in a new tab — the user opens it from this
 * button, which is always a fresh user gesture and so is never popup-blocked.
 */
const showSheetNotification = (url) => {
  notification.success({
    key: 'sheets-export-ready',
    message: 'Exported to Google Sheets',
    description: 'Your Google Sheet is ready.',
    duration: 0,
    btn: React.createElement(
      Button,
      {
        type: 'primary',
        size: 'small',
        onClick: () => {
          notification.destroy('sheets-export-ready');
          window.open(url, '_blank', 'noopener,noreferrer');
        },
      },
      'Open Sheet'
    ),
  });
};

/**
 * Shared connect-then-export orchestration for both /reports and
 * /prebid-insights.
 *
 * exportOrConnect({ type, origin, payload }):
 *  - type: 'report'  -> POST /sheets/export        (payload: { correlationId, columns })
 *  - type: 'values'  -> POST /sheets/export-values (payload: { title, metadata, headers, rows })
 * If the user is not connected (or the refresh token died), the payload is
 * stashed in sessionStorage together with a state nonce and the browser is
 * redirected to Google consent; /sheets-callback resumes the export.
 *
 * `isExporting` is true for the whole round trip (status check + export call);
 * callers use it to disable RUN / EXPORT / etc. while the request is in flight.
 */
export const useSheetsExport = () => {
  const [getStatus] = useLazyGetSheetsStatusQuery();
  const [getAuthUrl] = useLazyGetSheetsAuthUrlQuery();
  const [exportReport] = useExportToSheetsMutation();
  const [exportValues] = useExportValuesToSheetsMutation();
  const [isExporting, setIsExporting] = useState(false);

  const redirectToConnect = useCallback(async ({ type, origin, payload }) => {
    const state = generateStateNonce();
    sessionStorage.setItem(STASH_KEY, JSON.stringify({ type, origin, payload, state }));
    const { url } = await getAuthUrl(state).unwrap();
    window.location.href = url;
  }, [getAuthUrl]);

  const exportOrConnect = useCallback(async ({ type, origin, payload }) => {
    setIsExporting(true);
    try {
      const status = await getStatus().unwrap();
      if (!status?.connected) {
        await redirectToConnect({ type, origin, payload });
        return;
      }

      const result = type === 'values'
        ? await exportValues(payload).unwrap()
        : await exportReport(payload).unwrap();
      if (result?.url) {
        showSheetNotification(result.url);
      }
    } catch (err) {
      if (CONNECT_ERRORS.includes(err?.data?.message)) {
        try {
          await redirectToConnect({ type, origin, payload });
          return;
        } catch (redirectErr) {
          console.error('Google Sheets connect redirect failed:', redirectErr);
        }
      }
      console.error('Google Sheets export failed:', err);
      const errorMsg = err?.data?.message;
      message.error(
        errorMsg && !CONNECT_ERRORS.includes(errorMsg)
          ? errorMsg
          : 'Failed to export to Google Sheets',
        7
      );
    } finally {
      setIsExporting(false);
    }
  }, [getStatus, redirectToConnect, exportReport, exportValues]);

  return { exportOrConnect, isExporting };
};

/**
 * Surfaces the "Open Sheet" success notification on the origin page after the
 * connect-first flow. The sheet URL is handed over via a one-shot
 * sessionStorage key because /sheets-callback cannot window.open it — after
 * the Google redirect there is no user gesture, so the popup would be blocked.
 * The notification button click IS a fresh gesture, so it's not. Call this hook
 * once on each page that starts exports; it renders nothing.
 */
export const useSheetsExportResult = () => {
  useEffect(() => {
    const raw = sessionStorage.getItem(RESULT_KEY);
    if (!raw) return;
    sessionStorage.removeItem(RESULT_KEY);
    try {
      const { url } = JSON.parse(raw);
      if (url) {
        showSheetNotification(url);
      }
    } catch {
      // malformed handoff — nothing to show
    }
  }, []);
};

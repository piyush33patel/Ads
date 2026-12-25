import { useEffect, useRef } from 'react';
import { Spin, Typography, message } from 'antd';
import { useNavigate, useSearchParams } from 'react-router-dom';
import {
  useSheetsCallbackMutation,
  useExportToSheetsMutation,
  useExportValuesToSheetsMutation,
} from '../store/sheetsApi';
import {
  readSheetsStash,
  clearSheetsStash,
  storeSheetsResult,
} from '../hooks/useSheetsExport';

const { Text } = Typography;

/**
 * Google OAuth redirect target for the Sheets connect flow.
 * Exchanges the auth code, resumes the stashed export and navigates back to
 * the page the export started from. The sheet URL is passed back via a
 * one-shot sessionStorage key (see useSheetsExportResult) — it must NOT be
 * window.open'd here: after a full-page redirect there is no user gesture,
 * so the browser would block the popup.
 */
const SheetsCallback = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [sheetsCallback] = useSheetsCallbackMutation();
  const [exportReport] = useExportToSheetsMutation();
  const [exportValues] = useExportValuesToSheetsMutation();
  // Guard against double-processing (React StrictMode / remounts) — the
  // Google auth code is one-time use.
  const processedRef = useRef(false);

  useEffect(() => {
    if (processedRef.current) return;
    processedRef.current = true;

    const run = async () => {
      const stash = readSheetsStash();
      const origin = stash?.origin || '/reports';
      const error = searchParams.get('error');
      const code = searchParams.get('code');
      const state = searchParams.get('state');

      clearSheetsStash();

      // User hit Cancel on the consent screen — not a failure.
      if (error) {
        message.info('Google connection was cancelled');
        navigate(origin, { replace: true });
        return;
      }

      // CSRF guard: only accept a code that carries the nonce we generated.
      if (!code || !stash?.state || state !== stash.state) {
        message.error('Google connection failed — please try the export again');
        navigate(origin, { replace: true });
        return;
      }

      try {
        await sheetsCallback({ code }).unwrap();
      } catch (err) {
        // Auth codes are one-time and short-lived (e.g. a Cognito re-auth
        // bounce ate the first load) — don't retry automatically.
        console.error('Google Sheets callback failed:', err);
        message.error(
          err?.data?.message === 'SHEETS_SCOPE_NOT_GRANTED'
            ? 'Google Sheets access was not granted — please try the export again and tick the '
              + '"Google Drive files" checkbox on the Google consent screen.'
            : 'Google connection was interrupted — please try the export again.',
          7
        );
        navigate(origin, { replace: true });
        return;
      }

      try {
        const result = stash.type === 'values'
          ? await exportValues(stash.payload).unwrap()
          : await exportReport(stash.payload).unwrap();
        if (result?.url) {
          storeSheetsResult(result.url);
        }
      } catch (err) {
        console.error('Google Sheets export after connect failed:', err);
        message.error(
          err?.data?.message || 'Connected to Google, but the export failed — please try again.',
          7
        );
      }
      navigate(origin, { replace: true });
    };

    run();
  }, [searchParams, navigate, sheetsCallback, exportReport, exportValues]);

  return (
    <div
      style={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 16,
        height: '100%',
      }}
    >
      <Spin size="large" />
      <Text type="secondary">Connecting your Google account…</Text>
    </div>
  );
};

export default SheetsCallback;

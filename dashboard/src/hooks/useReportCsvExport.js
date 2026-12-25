import { useCallback, useRef } from 'react';
import { message } from 'antd';
import { useApiEmail } from './useApiEmail';
import { useAuth } from './useAuth';
import { DEMO_EMAIL_ID } from '../constants';
import { exportCsv as exportCsvClientSide } from '../utils/functions';
import { useLazyGetAnalyticsDownloadUrlQuery } from '../store/analyticsApi';

/**
 * useReportCsvExport – shared "Export → CSV" for reports, used by both the Reports page and the
 * Report History page.
 *
 * Behaviour:
 *  - Real accounts download the FULL result straight from S3 via a short-lived presigned URL
 *    (serverless v2 download). The URL is cached per correlationId and reused until the
 *    backend-provided `expiryDate` passes — purely client-side, no server state.
 *  - The demo account keeps the client-side masked export of the on-screen rows, since a raw S3 CSV
 *    would bypass demo masking. This path needs `data` (the preview rows) to be passed in.
 *  - Legacy (non-serverless) reports have no downloadable CSV (`downloadable === false`); the user
 *    is told to re-run rather than firing a request that can only 400.
 *
 * `downloadReportCsv({ correlationId, downloadable, data, columnOrder })`
 */
export const useReportCsvExport = () => {
  const apiEmail = useApiEmail();
  const { userEmail } = useAuth();
  const isDemo = userEmail === DEMO_EMAIL_ID;
  // correlationId -> { url, expiryDate }. See note above.
  const downloadUrlCacheRef = useRef({});
  const [getDownloadUrl, { isFetching: isExportingCsv }] = useLazyGetAnalyticsDownloadUrlQuery();

  const downloadReportCsv = useCallback(async ({
    correlationId,
    downloadable = true,
    data,
    columnOrder = [],
  } = {}) => {
    if (isDemo) {
      if (!data || data.length === 0) {
        message.error('There is no data to export');
        return;
      }
      exportCsvClientSide(data, columnOrder);
      return;
    }
    if (downloadable === false) {
      message.info('This report was run on the older engine — re-run it to export the full CSV.');
      return;
    }
    if (!correlationId) {
      message.error('This report can no longer be exported — please re-run it');
      return;
    }

    // Reuse this report's presigned URL until the backend-provided expiryDate passes.
    const cached = downloadUrlCacheRef.current[correlationId];
    if (cached && Date.now() < new Date(cached.expiryDate).getTime()) {
      window.location.href = cached.url;
      return;
    }

    try {
      const { url, expiryDate } = await getDownloadUrl({ email: apiEmail, correlationId }).unwrap();
      if (url) {
        downloadUrlCacheRef.current[correlationId] = { url, expiryDate };
        window.location.href = url;
      } else {
        message.error('Could not prepare the CSV download');
      }
    } catch (err) {
      console.error('CSV download error:', err);
      message.error(err?.message || err?.data?.message || 'Failed to prepare the CSV download');
    }
  }, [isDemo, apiEmail, getDownloadUrl]);

  return { downloadReportCsv, isExportingCsv };
};

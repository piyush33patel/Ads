import { useEffect, useState, useMemo } from 'react';
import { Card, Typography, Button, Modal, Input, Space, Spin, message, List } from 'antd';
import { EditOutlined, SaveOutlined, DiffOutlined, DownloadOutlined, CopyOutlined } from '@ant-design/icons';
import { useLazyGetAdsTxtStorageQuery, useUpdateAdsTxtStorageMutation, useLazyFetchSiteAdsTxtQuery, useLazyGetManagedAdsTxtQuery, useUpdateManagedAdsTxtMutation } from '../store/adsTxtApi';
import { useGetWrappersQuery } from '../store/wrapperApi';
import * as Diff from 'diff';

const { TextArea } = Input;

const AdsTxt = () => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isEditing, setIsEditing] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [content, setContent] = useState('');
  const [draftContent, setDraftContent] = useState('');

  const [isCheckModalOpen, setIsCheckModalOpen] = useState(false);
  const [checkModalTitle, setCheckModalTitle] = useState('');
  const [checkModalContent, setCheckModalContent] = useState([]);
  const [showDiff, setShowDiff] = useState(false);

  // State for Manage modal
  const [isManageModalOpen, setIsManageModalOpen] = useState(false);
  const [manageModalTitle, setManageModalTitle] = useState('');
  const [managedContent, setManagedContent] = useState('');
  const [managedDraftContent, setManagedDraftContent] = useState('');
  const [isManaging, setIsManaging] = useState(false);
  const [isManagedEditing, setIsManagedEditing] = useState(false);
  const [isManagedSaving, setIsManagedSaving] = useState(false);
  const [currentHost, setCurrentHost] = useState('');

  // RTK hooks for global Ads.txt
  const [fetchGlobalAdsTxt, { data, isFetching, isError, error, isSuccess }] = useLazyGetAdsTxtStorageQuery();
  const [updateAdsTxtStorage] = useUpdateAdsTxtStorageMutation();

  // RTK hook for wrapper sites
  const { data: wrappers = [], isLoading: isWrappersLoading, isError: isWrappersError } = useGetWrappersQuery();
  
  // RTK hook for fetching site ads.txt lines
  const [fetchSiteAdsTxt, { isFetching: isSiteAdsTxtFetching, isError: isSiteAdsTxtError }] = useLazyFetchSiteAdsTxtQuery();

  // RTK hooks for managed Ads.txt
  const [fetchManagedAdsTxt, { data: managedData, isFetching: isManagedFetching, isError: isManagedError, error: managedError, isSuccess: isManagedSuccess }] = useLazyGetManagedAdsTxtQuery();
  const [updateManagedAdsTxt] = useUpdateManagedAdsTxtMutation();

  useEffect(() => {
    if (isSuccess) {
      const nextContent = data || '';
      setContent(nextContent);
      setDraftContent(nextContent);
      setIsEditing(false);
    }
  }, [data, isSuccess]);

  
  useEffect(() => {
    if (!isError || !error) {
      return;
    }

    if (error?.status === 404) {
      setContent('');
      setDraftContent('');
      setIsEditing(false);
      message.info('No stored ads.txt found yet.');
    } else {
      console.error('Unable to load ads.txt', error);
      message.error('Unable to load global ads.txt. Please try again.');
    }
  }, [isError, error]);

  useEffect(() => {
    if (isSiteAdsTxtError) {
      message.error('Failed to fetch ads.txt for the site.');
    }
  }, [isSiteAdsTxtError]);

  useEffect(() => {
    if (isManagedSuccess) {
      const nextContent = managedData || '';
      setManagedContent(nextContent);
      setManagedDraftContent(nextContent);
      setIsManagedEditing(false);
      setIsManaging(true); // Content exists, so it's being managed
    }
  }, [managedData, isManagedSuccess]);

  useEffect(() => {
    if (!isManagedError || !managedError) {
      return;
    }

    if (managedError?.status === 404) {
      setManagedContent('');
      setManagedDraftContent('');
      setIsManagedEditing(false);
      setIsManaging(false); // Not managed yet
    } else {
      console.error('Unable to load managed ads.txt', managedError);
      message.error('Unable to load managed ads.txt. Please try again.');
    }
  }, [isManagedError, managedError]);

  const handleOpenModal = () => {
    setIsModalOpen(true);
    fetchGlobalAdsTxt();
  };

  const handleCloseModal = () => {
    if (isSaving) {
      return;
    }
    setIsModalOpen(false);
    setIsEditing(false);
    setDraftContent(content);
  };

  const handleOpenCheckModal = async (urlObj) => {
    const url = `https://${urlObj.host}/ads.txt`;
    setCheckModalTitle(`Hosted Ads.txt for ${urlObj.host}`);
    // Clearing previous content to show loading state if needed
    setCheckModalContent([]);
    setIsCheckModalOpen(true);
    
    try {
      const result = await fetchSiteAdsTxt(url).unwrap();
      const lines = Array.isArray(result) ? result : [];
      setCheckModalContent(lines);
    } catch {
      // Error handling is done via useEffect on isSiteAdsTxtError
    }
  };

  const handleCloseCheckModal = () => {
    setIsCheckModalOpen(false);
    setCheckModalContent([]);
    setShowDiff(false);
  };

  const handleCompareWithGlobal = () => {
    if (!content && !isSuccess) {
      fetchGlobalAdsTxt();
    }
    setShowDiff(true);
  };

  const handleOpenManageModal = async (urlObj) => {
    setCurrentHost(urlObj.host);
    setManageModalTitle(`Manage ads.txt for ${urlObj.host}`);
    setIsManageModalOpen(true);
    
    try {
      await fetchManagedAdsTxt(urlObj.host).unwrap();
    } catch {
      // Error handling is done via useEffect on isManagedError
    }
  };

  const handleCloseManageModal = () => {
    if (isManagedSaving) {
      return;
    }
    setIsManageModalOpen(false);
    setIsManagedEditing(false);
    setManagedDraftContent(managedContent);
  };

  const handleStartManaging = () => {
    setIsManagedEditing(true);
    setManagedDraftContent('');
  };

  const handleManagedSave = async () => {
    setIsManagedSaving(true);
    try {
      await updateManagedAdsTxt({ 
        domainDisplayName: currentHost, 
        content: managedDraftContent || '' 
      }).unwrap();
      setManagedContent(managedDraftContent || '');
      setIsManaging(true);
      setIsManagedEditing(false);
      message.success('Managed ads.txt updated successfully.');
    } catch (err) {
      console.error('Failed to update managed ads.txt', err);
      message.error('Failed to save managed ads.txt. Please try again.');
    } finally {
      setIsManagedSaving(false);
    }
  };

  const diffResult = useMemo(() => {
    if (!showDiff || !checkModalContent) return null;
    
    const siteText = checkModalContent.join('\n');
    const globalText = content || (data || '');

    // Compute line-by-line diff
    const diff = Diff.diffLines(siteText, globalText);
    
    return diff.map((part, index) => {
      const color = part.added ? '#e6ffed' : part.removed ? '#ffeef0' : 'transparent';
      const textColor = part.added ? '#22863a' : part.removed ? '#b31d28' : 'inherit';
      
      return (
        <span key={index} style={{ backgroundColor: color, color: textColor, display: 'block', width: '100%' }}>
          {part.value}
        </span>
      );
    });
  }, [showDiff, checkModalContent, content, data]);

  const downloadLines = (type) => {
    if (!checkModalContent || !showDiff) return;

    const siteText = checkModalContent.join('\n');
    const globalText = content || (data || '');
    const diff = Diff.diffLines(siteText, globalText);

    let linesToDownload = [];
    if (type === 'removed') {
      // Removed = lines in the global file that are missing from the site file (red in the diff).
      // Added = lines in the site file that are missing from the global file (green in the diff).
      linesToDownload = diff
        .filter(part => part.removed)
        .map(part => part.value);
    } else {
      // Added = Green lines
      linesToDownload = diff
        .filter(part => part.added)
        .map(part => part.value);
    }

    if (linesToDownload.length === 0) {
      message.info(`No lines found to be ${type}.`);
      return;
    }

    const blob = new Blob([linesToDownload.join('')], { type: 'text/plain' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `ads_txt_${type}_lines.txt`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
  };

  const handleSave = async () => {
    setIsSaving(true);
    try {
      await updateAdsTxtStorage({ content: draftContent || '' }).unwrap();
      setContent(draftContent || '');
      setIsEditing(false);
      message.success('ads.txt updated successfully.');
    } catch (err) {
      console.error('Failed to update ads.txt', err);
      message.error('Failed to save ads.txt. Please try again.');
    } finally {
      setIsSaving(false);
    }
  };

  const renderModalBody = () => {
    if (isFetching) {
      return (
        <div style={{ display: 'flex', justifyContent: 'center', padding: '2rem 0' }}>
          <Spin size="large" />
        </div>
      );
    }

    if (isEditing) {
      return (
        <TextArea
          rows={14}
          value={draftContent}
          onChange={(e) => setDraftContent(e.target.value)}
          placeholder="Add your global ads.txt content here..."
          style={{ fontFamily: 'monospace', color: '#000', padding: '1rem' }}
        />
      );
    }

    if (!content) {
      return <Typography.Text type="secondary">No ads.txt content available yet.</Typography.Text>;
    }

    return (
      <pre
        style={{
          background: '#f5f5f5',
          padding: '1rem',
          borderRadius: 8,
          whiteSpace: 'pre-wrap',
          maxHeight: 320,
          overflowY: 'auto',
        }}
      >
        {content}
      </pre>
    );
  };

  const renderManageModalBody = () => {
    if (isManagedFetching) {
      return (
        <div style={{ display: 'flex', justifyContent: 'center', padding: '2rem 0' }}>
          <Spin size="large" />
        </div>
      );
    }

    if (isManagedEditing) {
      return (
        <TextArea
          rows={14}
          value={managedDraftContent}
          onChange={(e) => setManagedDraftContent(e.target.value)}
          placeholder="Add your managed ads.txt content here..."
          style={{ fontFamily: 'monospace', color: '#000', padding: '1rem' }}
        />
      );
    }

    if (!isManaging) {
      return (
        <div>
          <Typography.Text type="secondary">
            This ads.txt is not yet managed.
          </Typography.Text>
        </div>
      );
    }

    if (!managedContent) {
      return <Typography.Text type="secondary">No managed ads.txt content available yet.</Typography.Text>;
    }

    const managedAdsTxtUrl = `https://ads-txt.example.com/${currentHost}/ads.txt`;

    const handleCopyUrl = () => {
      navigator.clipboard.writeText(managedAdsTxtUrl);
      message.success('URL copied to clipboard!');
    };

    return (
      <>
        <div style={{ marginBottom: '16px', padding: '12px', background: '#f0f2f5', borderRadius: '8px' }}>
          <Typography.Text strong style={{ display: 'block', marginBottom: '8px', fontSize: '12px' }}>
            Hosted URL:
          </Typography.Text>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <Typography.Link 
              href={managedAdsTxtUrl} 
              target="_blank" 
              style={{ flex: 1, wordBreak: 'break-all', fontSize: '13px' }}
            >
              {managedAdsTxtUrl}
            </Typography.Link>
            <Button 
              icon={<CopyOutlined />} 
              size="small" 
              onClick={handleCopyUrl}
              title="Copy URL"
            >
              Copy
            </Button>
          </div>
        </div>
        <pre
          style={{
            background: '#f5f5f5',
            padding: '1rem',
            borderRadius: 8,
            whiteSpace: 'pre-wrap',
            maxHeight: 320,
            overflowY: 'auto',
          }}
        >
          {managedContent}
        </pre>
      </>
    );
  };

  const renderWrappersList = () => {
    if (isWrappersLoading) {
      return <Spin style={{ display: 'block', margin: '2rem auto' }} />;
    }

    if (isWrappersError) {
      return <Typography.Text type="danger">Failed to load sites.</Typography.Text>;
    }

    if (!wrappers || wrappers.length === 0) {
      return <Typography.Text>No sites available.</Typography.Text>;
    }

    return (
      <List
        grid={{ gutter: 16, column: 1 }}
        dataSource={wrappers}
        renderItem={(item) => (
          <List.Item>
            <Card size="small" title={item.displayName}>
              {item.urls && item.urls.length > 0 ? (
                item.urls.map((urlObj, idx) => (
                  <div key={idx} style={{ display: 'flex', alignItems: 'center', marginBottom: idx === item.urls.length - 1 ? 0 : 8 }}>
                    <Typography.Text style={{ marginRight: 'auto' }}>
                      {urlObj.host}
                    </Typography.Text>
                    <Button
                      size="small"
                      type="primary"
                      style={{ fontSize: '10px', marginRight: '8px' }}
                      onClick={() => handleOpenManageModal(urlObj)}
                    >
                      Manage
                    </Button>
                    <Button
                      size="small"
                      type="primary"
                      ghost
                      style={{ fontSize: '10px' }}
                      onClick={() => handleOpenCheckModal(urlObj)}
                    >
                      Check Hosted Ads.txt
                    </Button>
                  </div>
                ))
              ) : (
                <Typography.Text type="secondary">No URLs found</Typography.Text>
              )}
            </Card>
          </List.Item>
        )}
      />
    );
  };

  return (
    <div style={{ padding: 32 }}>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 16 }}>
        <Button type="primary" onClick={handleOpenModal}>
          Global ads.txt
        </Button>
      </div>

      {renderWrappersList()}

      <Modal
        title="Global ads.txt"
        open={isModalOpen}
        onCancel={handleCloseModal}
        footer={null}
        destroyOnHidden
        width={720}
      >
        {renderModalBody()}

        <Space style={{ width: '100%', justifyContent: 'flex-end', marginTop: 16 }}>
          {isEditing ? (
            <>
              <Button onClick={() => { setIsEditing(false); setDraftContent(content); }} disabled={isSaving}>
                Cancel
              </Button>
              <Button
                type="primary"
                icon={<SaveOutlined />}
                onClick={handleSave}
                loading={isSaving}
              >
                Save
              </Button>
            </>
          ) : (
            <Button
              icon={<EditOutlined />}
              type="primary"
              onClick={() => {
                setIsEditing(true);
                setDraftContent(content);
              }}
              disabled={isFetching}
            >
              Edit
            </Button>
          )}
        </Space>
      </Modal>

      <Modal
        title={
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginRight: 24 }}>
            <span>{checkModalTitle}</span>
            {!showDiff && (
              <Button 
                icon={<DiffOutlined />} 
                onClick={handleCompareWithGlobal}
                size="small"
              >
                Compare with Global
              </Button>
            )}
            {showDiff && (
              <Button 
                onClick={() => setShowDiff(false)}
                size="small"
              >
                Show Raw
              </Button>
            )}
          </div>
        }
        open={isCheckModalOpen}
        onCancel={handleCloseCheckModal}
        footer={null}
        destroyOnHidden
        width={900}
      >
        {isSiteAdsTxtFetching ? (
          <div style={{ display: 'flex', justifyContent: 'center', padding: '2rem 0' }}>
            <Spin size="large" />
          </div>
        ) : (
          <>
            <pre
              style={{
                background: '#f5f5f5',
                padding: '1rem',
                borderRadius: 8,
                whiteSpace: 'pre-wrap',
                maxHeight: 600,
                overflowY: 'auto',
                fontFamily: 'monospace',
                fontSize: '12px',
                marginBottom: showDiff ? 16 : 0
              }}
            >
              {showDiff ? (
                diffResult || 'No differences found.'
              ) : (
                checkModalContent && checkModalContent.length > 0 
                  ? checkModalContent.join('\n') 
                  : 'No ads.txt content found.'
              )}
            </pre>

            {showDiff && (
              <Space style={{ width: '100%', justifyContent: 'flex-end' }}>
                <Button icon={<DownloadOutlined />} onClick={() => downloadLines('removed')} danger>
                  Download Removed Lines
                </Button>
                <Button icon={<DownloadOutlined />} onClick={() => downloadLines('added')} type="primary" ghost>
                  Download Added Lines
                </Button>
              </Space>
            )}
          </>
        )}
      </Modal>

      <Modal
        title={manageModalTitle}
        open={isManageModalOpen}
        onCancel={handleCloseManageModal}
        footer={null}
        destroyOnHidden
        width={720}
      >
        {renderManageModalBody()}

        <Space style={{ width: '100%', justifyContent: 'flex-end', marginTop: 16 }}>
          {isManagedEditing ? (
            <>
              <Button onClick={() => { setIsManagedEditing(false); setManagedDraftContent(managedContent); }} disabled={isManagedSaving}>
                Cancel
              </Button>
              <Button
                type="primary"
                icon={<SaveOutlined />}
                onClick={handleManagedSave}
                loading={isManagedSaving}
              >
                Save
              </Button>
            </>
          ) : isManaging ? (
            <Button
              icon={<EditOutlined />}
              type="primary"
              onClick={() => {
                setIsManagedEditing(true);
                setManagedDraftContent(managedContent);
              }}
              disabled={isManagedFetching}
            >
              Edit
            </Button>
          ) : (
            <Button
              type="primary"
              onClick={handleStartManaging}
              disabled={isManagedFetching}
            >
              Manage
            </Button>
          )}
        </Space>
      </Modal>
    </div>
  );
};

export default AdsTxt;
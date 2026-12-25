import { useEffect, useMemo, useState } from 'react';
import { Spin, Alert, Descriptions, Select } from 'antd';
import { useGetResolutionByDomainQuery } from '../../store/revenueShareApi';

const { Option } = Select;

const Resolution = ({ domains = [], searchTerm }) => {
  const [selectedDomain, setSelectedDomain] = useState(domains[0] || null);

  useEffect(() => {
    if (!domains.length) {
      if (selectedDomain !== null) {
        setSelectedDomain(null);
      }
      return;
    }

    if (!selectedDomain || !domains.includes(selectedDomain)) {
      setSelectedDomain(domains[0]);
    }
  }, [domains, selectedDomain]);

  const { data: resolutionData, isLoading, isError, error } = useGetResolutionByDomainQuery(selectedDomain, {
    skip: !selectedDomain,
  });

  const filteredData = useMemo(() => {
    if (!resolutionData) {
      return [];
    }

    return Object.entries(resolutionData).filter(([bidder]) =>
      bidder.toLowerCase().includes((searchTerm || '').toLowerCase())
    );
  }, [resolutionData, searchTerm]);

  const renderContent = () => {
    if (!domains.length) {
      return <Alert message="No domains available." type="info" />;
    }

    if (!selectedDomain) {
      return <Alert message="Select a domain to see resolution." type="info" />;
    }

    if (isLoading) {
      return <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '200px' }}><Spin size="large" /></div>;
    }

    if (isError) {
      return <Alert message="Error" description={error.toString()} type="error" showIcon />;
    }

    if (!filteredData.length) {
      return <Alert message="No resolution data available for this domain." type="info" />;
    }

    return (
      <Descriptions
        bordered
        column={1}
        size="small"
        labelStyle={{ width: '65%' }}
        contentStyle={{ width: '35%' }}
      >
        {filteredData
          .sort(([bidderA], [bidderB]) => bidderA.localeCompare(bidderB))
          .map(([bidder, value]) => (
            <Descriptions.Item label={bidder} key={bidder}>
              {Number(value).toFixed(2)} %
            </Descriptions.Item>
          ))}
      </Descriptions>
    );
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
      <Select
        style={{ width: 240 }}
        placeholder="Select a domain"
        onChange={(value) => setSelectedDomain(value)}
        value={selectedDomain || undefined}
        showSearch
        optionFilterProp="children"
        disabled={!domains.length}
      >
        {domains.map((domain) => (
          <Option key={domain} value={domain}>
            {domain}
          </Option>
        ))}
      </Select>

      {renderContent()}
    </div>
  );
};

export default Resolution;
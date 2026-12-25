import { InputNumber, Button } from 'antd';

const DomainRevenueShare = ({
  domains,
  editMode,
  tempRevenueShares,
  revenueShares,
  tempSaasFees = {},
  saasFees = {},
  handleRevenueShareChange,
  handleSaasFeesChange,
  handleCancelClick,
  handleSaveClick,
  isUpdating,
  handleEditClick,
}) => {
  return (
    <>
      {/* Header */}
      <div style={{ display: 'flex', marginBottom: '15px', fontWeight: 'bold' }}>
        <div style={{ minWidth: '250px', marginRight: '40px' }}>Domain</div>
        <div style={{ minWidth: '200px', marginRight: '80px', textAlign: 'center' }}>Revenue Share (%)</div>
        <div style={{ minWidth: '200px', textAlign: 'center' }}>SAAS Fees (per 1000 impressions)</div>
      </div>

      {/* Domain rows */}
      {domains.map((domain) => (
        <div key={domain} style={{ marginBottom: '12px', display: 'flex', alignItems: 'center' }}>
          <span style={{ minWidth: '250px', marginRight: '40px', fontWeight: '500' }}>{domain}</span>
          
          <div style={{ minWidth: '200px', marginRight: '80px', textAlign: 'center' }}>
            <InputNumber
              min={0}
              max={100}
              formatter={(value) => `${value} %`}
              parser={(value) => value.replace(' %', '')}
              placeholder="Revenue Share"
              value={editMode ? tempRevenueShares[domain] : revenueShares[domain]}
              onChange={(value) => handleRevenueShareChange(domain, value)}
              style={{ width: '140px', color: editMode ? 'rgba(0, 0, 0, 0.88)' : undefined }}
              disabled={!editMode}
            />
          </div>

          <div style={{ minWidth: '200px', textAlign: 'center' }}>
            <InputNumber
              min={0}
              step={0.00001}
              precision={5}
              formatter={(value) => `$${value}`}
              parser={(value) => value.replace('$', '')}
              placeholder="SAAS Fees"
              value={editMode ? (tempSaasFees?.[domain] || 0) : (saasFees?.[domain] || 0)}
              onChange={(value) => handleSaasFeesChange && handleSaasFeesChange(domain, value)}
              style={{ width: '140px', color: editMode ? 'rgba(0, 0, 0, 0.88)' : undefined }}
              disabled={!editMode}
            />
          </div>
        </div>
      ))}

      {/* Action buttons */}
      <div style={{ textAlign: 'right', marginTop: '30px' }}>
        {editMode ? (
          <>
            <Button onClick={handleCancelClick} style={{ marginRight: '10px' }} disabled={isUpdating}>
              Cancel
            </Button>
            <Button type="primary" onClick={handleSaveClick} loading={isUpdating}>
              Save
            </Button>
          </>
        ) : (
          <Button type="primary" onClick={handleEditClick}>
            Edit
          </Button>
        )}
      </div>
    </>
  );
};

export default DomainRevenueShare;
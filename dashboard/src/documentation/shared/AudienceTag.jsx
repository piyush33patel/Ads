import { Tag } from 'antd';

const config = {
  admin: { color: 'red', label: 'Admin only' },
  shared: { color: 'blue', label: 'Publishers + Admin' },
  planned: { color: 'default', label: 'Planned' },
  available: { color: 'green', label: 'Available now' },
};

const AudienceTag = ({ audience, label }) => {
  const tag = config[audience] || { color: 'default', label: label || audience };
  return <Tag color={tag.color}>{label || tag.label}</Tag>;
};

export default AudienceTag;
